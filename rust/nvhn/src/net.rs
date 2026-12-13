//! TCP connection, XOR stream cipher with independent read/write cursors, and a
//! cancel-safe frame reader that skips payloads the logic does not use.
//!
//! Source: `Session_ME.java` (writeMessage, gameAA(byte)), `MessageCollector.java`.

use std::io;
use std::net::SocketAddr;
use tokio::io::{AsyncReadExt, AsyncWriteExt};
use tokio::net::TcpStream;
use tokio::time::Instant;

use crate::proto::Out;

/// Where the TCP stream comes from: straight to the game server, or through the
/// SOCKS5 proxy this account's worker was given (`proxy.rs`).
#[derive(Clone, Debug)]
pub struct Endpoint {
    pub addr: SocketAddr,
    /// Host and port as written in `server.conf`; a proxy is asked for this name.
    pub host: String,
    pub port: u16,
    pub proxy: Option<crate::proxy::Proxy>,
}

/// `Connector.openSocket`: with a proxy assigned the connection only ever goes
/// through it (`NSO_PROXY_REQUIRED=1`), never around it.
pub async fn open_stream(ep: &Endpoint) -> io::Result<TcpStream> {
    if let Some(p) = &ep.proxy {
        return crate::proxy::socks5_connect(p, &ep.host, ep.port).await;
    }
    let s = TcpStream::connect(ep.addr).await?;
    s.set_nodelay(true)?;
    Ok(s)
}

/// Derive the real key from the server handshake payload: `n + n bytes`, then
/// `key[i+1] ^= key[i]` (`MessageCollector.gameAA(Message)`).
pub fn derive_key(payload: &[u8]) -> Option<Vec<u8>> {
    let n = *payload.first()? as i8;
    if n <= 0 || payload.len() < 1 + n as usize {
        return None;
    }
    let mut key = payload[1..1 + n as usize].to_vec();
    for i in 0..key.len() - 1 {
        key[i + 1] ^= key[i];
    }
    Some(key)
}

enum St {
    Hdr,
    Body { cmd: i8, len: usize },
    Skip { rem: usize },
}

const RBUF: usize = 4096;
/// Largest payload buffer kept between frames; bigger ones are released after use.
const KEEP_PAYLOAD: usize = 8192;

/// Frame decoder state, separate from the socket so it can be unit-tested.
pub struct Codec {
    key: Vec<u8>,
    cr: usize,
    cw: usize,
    buf: Box<[u8; RBUF]>,
    start: usize,
    end: usize,
    st: St,
    /// Decrypted payload of the frame last returned by `parse`.
    pub payload: Vec<u8>,
    pub frames_in: u64,
    pub frames_skipped: u64,
    pub bytes_in: u64,
    pub bytes_out: u64,
}

impl Codec {
    pub fn new() -> Self {
        Codec {
            key: Vec::new(),
            cr: 0,
            cw: 0,
            buf: Box::new([0u8; RBUF]),
            start: 0,
            end: 0,
            st: St::Hdr,
            payload: Vec::new(),
            frames_in: 0,
            frames_skipped: 0,
            bytes_in: 0,
            bytes_out: 0,
        }
    }

    pub fn install_key(&mut self, key: Vec<u8>) {
        self.key = key;
        self.cr = 0;
        self.cw = 0;
    }

    /// Free space to read into; compacts the buffer first.
    pub(crate) fn space(&mut self) -> &mut [u8] {
        if self.start == self.end {
            self.start = 0;
            self.end = 0;
        } else if self.end == RBUF && self.start > 0 {
            self.buf.copy_within(self.start..self.end, 0);
            self.end -= self.start;
            self.start = 0;
        }
        &mut self.buf[self.end..]
    }

    pub(crate) fn filled(&mut self, n: usize) {
        self.end += n;
        self.bytes_in += n as u64;
    }

    #[cfg(test)]
    pub fn feed(&mut self, mut data: &[u8]) -> Vec<(i8, Vec<u8>)> {
        let mut got = Vec::new();
        loop {
            while let Some(cmd) = self.parse(&|_, _| true) {
                got.push((cmd, self.payload.clone()));
            }
            if data.is_empty() {
                break;
            }
            let sp = self.space();
            let n = sp.len().min(data.len());
            sp[..n].copy_from_slice(&data[..n]);
            data = &data[n..];
            self.filled(n);
        }
        got
    }

    /// Try to complete one wanted frame from buffered bytes. Unwanted frames are
    /// consumed without copying: only the read cursor of the cipher advances.
    pub fn parse(&mut self, wanted: &dyn Fn(i8, Option<i8>) -> bool) -> Option<i8> {
        loop {
            let avail = self.end - self.start;
            match self.st {
                St::Skip { rem } => {
                    let n = rem.min(avail);
                    self.start += n;
                    if !self.key.is_empty() {
                        self.cr = (self.cr + n) % self.key.len();
                    }
                    if n < rem {
                        self.st = St::Skip { rem: rem - n };
                        return None;
                    }
                    self.st = St::Hdr;
                }
                St::Body { cmd, len } => {
                    let need = len - self.payload.len();
                    let n = need.min(avail);
                    let src = &self.buf[self.start..self.start + n];
                    if self.key.is_empty() {
                        self.payload.extend_from_slice(src);
                    } else {
                        let kl = self.key.len();
                        let mut c = self.cr;
                        for &b in src {
                            self.payload.push(b ^ self.key[c]);
                            c += 1;
                            if c == kl {
                                c = 0;
                            }
                        }
                        self.cr = c;
                    }
                    self.start += n;
                    if n < need {
                        return None;
                    }
                    self.st = St::Hdr;
                    self.frames_in += 1;
                    return Some(cmd);
                }
                St::Hdr => {
                    if avail < 1 {
                        return None;
                    }
                    let keyed = !self.key.is_empty();
                    let k = |i: usize| -> u8 {
                        let b = self.buf[self.start + i];
                        if keyed {
                            b ^ self.key[(self.cr + i) % self.key.len()]
                        } else {
                            b
                        }
                    };
                    let c0 = k(0) as i8;
                    let (cmd, hlen, len) = if keyed && c0 == -32 {
                        // Big message: real cmd + 4-byte length.
                        if avail < 6 {
                            return None;
                        }
                        let len = u32::from_be_bytes([k(2), k(3), k(4), k(5)]) as usize;
                        (k(1) as i8, 6usize, len)
                    } else {
                        if avail < 3 {
                            return None;
                        }
                        (c0, 3usize, u16::from_be_bytes([k(1), k(2)]) as usize)
                    };
                    let mut sub = None;
                    if matches!(cmd, -28 | -29 | -30) && len >= 1 {
                        if avail < hlen + 1 {
                            return None;
                        }
                        sub = Some(k(hlen) as i8);
                    }
                    self.start += hlen;
                    if keyed {
                        self.cr = (self.cr + hlen) % self.key.len();
                    }
                    if wanted(cmd, sub) {
                        if self.payload.capacity() > KEEP_PAYLOAD && len <= KEEP_PAYLOAD {
                            self.payload = Vec::new();
                        }
                        self.payload.clear();
                        self.payload.reserve(len);
                        self.st = St::Body { cmd, len };
                    } else {
                        self.frames_skipped += 1;
                        self.st = St::Skip { rem: len };
                    }
                }
            }
        }
    }

    /// Encrypt queued plaintext frames in place (cmd, length and payload all go
    /// through the write cursor once a key is installed).
    pub fn seal(&mut self, out: &mut [u8]) {
        if self.key.is_empty() {
            return;
        }
        let kl = self.key.len();
        let mut c = self.cw;
        for b in out.iter_mut() {
            *b ^= self.key[c];
            c += 1;
            if c == kl {
                c = 0;
            }
        }
        self.cw = c;
    }
}

pub struct Conn {
    stream: TcpStream,
    pub codec: Codec,
}

impl Conn {
    pub fn new(stream: TcpStream) -> Self {
        Conn { stream, codec: Codec::new() }
    }

    /// One `read` call: cancel-safe, so it can sit under a timeout.
    async fn fill(&mut self) -> io::Result<()> {
        let n = self.stream.read(self.codec.space()).await?;
        if n == 0 {
            return Err(io::Error::new(io::ErrorKind::UnexpectedEof, "EOFException"));
        }
        self.codec.filled(n);
        Ok(())
    }

    /// Next wanted frame, or `None` when `deadline` passes first.
    pub async fn next(
        &mut self,
        deadline: Instant,
        wanted: &dyn Fn(i8, Option<i8>) -> bool,
    ) -> io::Result<Option<i8>> {
        loop {
            if let Some(cmd) = self.codec.parse(wanted) {
                return Ok(Some(cmd));
            }
            match tokio::time::timeout_at(deadline, self.fill()).await {
                Err(_) => return Ok(None),
                Ok(r) => r?,
            }
        }
    }

    pub async fn flush(&mut self, out: &mut Out) -> io::Result<()> {
        if out.b.is_empty() {
            return Ok(());
        }
        self.codec.seal(&mut out.b);
        self.codec.bytes_out += out.b.len() as u64;
        let r = self.stream.write_all(&out.b).await;
        out.b.clear();
        if out.b.capacity() > KEEP_PAYLOAD {
            out.b.shrink_to(1024);
        }
        r
    }

    /// Test hook: drop the socket to simulate a network cut.
    pub async fn shutdown(&mut self) {
        let _ = self.stream.shutdown().await;
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn enc(key: &[u8], cur: &mut usize, data: &[u8]) -> Vec<u8> {
        data.iter()
            .map(|b| {
                let v = b ^ key[*cur];
                *cur = (*cur + 1) % key.len();
                v
            })
            .collect()
    }

    #[test]
    fn key_derivation_matches_java() {
        // Same handshake the fake capture server used: n=7, bytes 10..70.
        let key = derive_key(&[7, 10, 20, 30, 40, 50, 60, 70]).unwrap();
        let mut exp = vec![10u8, 20, 30, 40, 50, 60, 70];
        for i in 0..6 {
            exp[i + 1] ^= exp[i];
        }
        assert_eq!(key, exp);
        assert_eq!(key[1], 10 ^ 20);
        assert!(derive_key(&[5, 1, 2]).is_none());
    }

    #[test]
    fn plain_then_keyed_frames_split_arbitrarily() {
        let mut c = Codec::new();
        // Handshake reply is not encrypted.
        let hs = [(-27i8) as u8, 0, 4, 3, 9, 8, 7];
        let got = c.feed(&hs);
        assert_eq!(got, vec![(-27, vec![3, 9, 8, 7])]);
        let key = derive_key(&got[0].1).unwrap();
        c.install_key(key.clone());

        let mut cur = 0;
        let mut wire = Vec::new();
        // Normal frame.
        wire.extend(enc(&key, &mut cur, &[38, 0, 3, 1, 2, 3]));
        // Sub-command frame.
        wire.extend(enc(&key, &mut cur, &[(-30i8) as u8, 0, 2, (-122i8) as u8, 5]));
        // Big frame: -32, real cmd, 4-byte length.
        let mut big = vec![(-32i8) as u8, (-28i8) as u8, 0, 0, 1, 44];
        big.extend(std::iter::repeat(0xAB).take(300));
        wire.extend(enc(&key, &mut cur, &big));
        // Zero-length frame.
        wire.extend(enc(&key, &mut cur, &[(-16i8) as u8, 0, 0]));

        // Feed one byte at a time: worst-case fragmentation.
        let mut all = Vec::new();
        for b in &wire {
            all.extend(c.feed(std::slice::from_ref(b)));
        }
        assert_eq!(all.len(), 4);
        assert_eq!(all[0], (38, vec![1, 2, 3]));
        assert_eq!(all[1], (-30, vec![(-122i8) as u8, 5]));
        assert_eq!(all[2].0, -28);
        assert_eq!(all[2].1.len(), 300);
        assert!(all[2].1.iter().all(|&b| b == 0xAB));
        assert_eq!(all[3], (-16, vec![]));
    }

    #[test]
    fn skipped_frames_keep_cipher_in_sync() {
        let key = vec![1u8, 2, 3, 4, 5];
        let mut c = Codec::new();
        c.install_key(key.clone());
        let mut cur = 0;
        let mut wire = Vec::new();
        let mut junk = vec![99u8, 0x27, 0x10];
        junk.extend(std::iter::repeat(7).take(10000)); // larger than the read buffer
        wire.extend(enc(&key, &mut cur, &junk));
        wire.extend(enc(&key, &mut cur, &[(-28i8) as u8, 0, 3, (-108i8) as u8, 1, 1])); // unwanted sub
        wire.extend(enc(&key, &mut cur, &[5, 0, 8, 0, 0, 0, 0, 0, 0, 0, 9]));
        let wanted = |cmd: i8, sub: Option<i8>| cmd == 5 || (cmd == -28 && sub == Some(-126));
        let mut out = Vec::new();
        let mut data = &wire[..];
        loop {
            while let Some(cmd) = c.parse(&wanted) {
                out.push((cmd, c.payload.clone()));
            }
            if data.is_empty() {
                break;
            }
            let sp = c.space();
            let n = sp.len().min(data.len()).min(1500);
            sp[..n].copy_from_slice(&data[..n]);
            data = &data[n..];
            c.filled(n);
        }
        assert_eq!(out, vec![(5, vec![0, 0, 0, 0, 0, 0, 0, 9])]);
        assert_eq!(c.frames_skipped, 2);
    }

    #[test]
    fn seal_uses_independent_write_cursor() {
        let key = vec![0x10u8, 0x20, 0x30];
        let mut c = Codec::new();
        // Before the key: plaintext (handshake request).
        let mut hs = vec![(-27i8) as u8, 0, 0];
        c.seal(&mut hs);
        assert_eq!(hs, [(-27i8) as u8, 0, 0]);
        c.install_key(key.clone());
        let mut a = vec![1u8, 0, 1, 9];
        c.seal(&mut a);
        assert_eq!(a, [1 ^ 0x10, 0x20, 1 ^ 0x30, 9 ^ 0x10]);
        let mut b = vec![2u8];
        c.seal(&mut b);
        assert_eq!(b, [2 ^ 0x20]); // cursor carried over
    }
}
