//! Java `DataInput`/`DataOutput` compatible readers and writers, modified UTF-8,
//! and the plaintext outgoing frame queue.
//!
//! Frame layout (`Session_ME.writeMessage`, `MessageCollector.run`):
//! `cmd (1 byte) + length (2 bytes big-endian) + payload`.

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct Eof;
pub type R<T> = Result<T, Eof>;

/// Cursor over a received payload with `DataInputStream` semantics.
pub struct Rd<'a> {
    pub b: &'a [u8],
    pub p: usize,
}

impl<'a> Rd<'a> {
    pub fn new(b: &'a [u8]) -> Self {
        Rd { b, p: 0 }
    }
    pub fn left(&self) -> usize {
        self.b.len() - self.p
    }
    #[inline]
    fn take(&mut self, n: usize) -> R<&'a [u8]> {
        if self.left() < n {
            return Err(Eof);
        }
        let s = &self.b[self.p..self.p + n];
        self.p += n;
        Ok(s)
    }
    pub fn skip(&mut self, n: usize) -> R<()> {
        self.take(n).map(|_| ())
    }
    pub fn i8(&mut self) -> R<i8> {
        Ok(self.take(1)?[0] as i8)
    }
    pub fn u8(&mut self) -> R<u8> {
        Ok(self.take(1)?[0])
    }
    pub fn bool(&mut self) -> R<bool> {
        Ok(self.take(1)?[0] != 0)
    }
    pub fn i16(&mut self) -> R<i16> {
        let s = self.take(2)?;
        Ok(i16::from_be_bytes([s[0], s[1]]))
    }
    pub fn u16(&mut self) -> R<u16> {
        let s = self.take(2)?;
        Ok(u16::from_be_bytes([s[0], s[1]]))
    }
    pub fn i32(&mut self) -> R<i32> {
        let s = self.take(4)?;
        Ok(i32::from_be_bytes([s[0], s[1], s[2], s[3]]))
    }
    pub fn i64(&mut self) -> R<i64> {
        let s = self.take(8)?;
        let mut a = [0u8; 8];
        a.copy_from_slice(s);
        Ok(i64::from_be_bytes(a))
    }
    /// `readUTF`: 2-byte length followed by modified UTF-8.
    pub fn utf(&mut self) -> R<String> {
        let n = self.u16()? as usize;
        Ok(decode_mutf8(self.take(n)?))
    }
    /// `readUTF` whose value the logic never reads: no allocation.
    pub fn skip_utf(&mut self) -> R<()> {
        let n = self.u16()? as usize;
        self.skip(n)
    }
    /// Raw bytes of the next `readUTF` value (for prefix checks without allocating).
    pub fn utf_raw(&mut self) -> R<&'a [u8]> {
        let n = self.u16()? as usize;
        self.take(n)
    }
    /// `NinjaUtil.gameAA(DataInputStream)`: int length + bytes, skipped.
    pub fn skip_blob(&mut self) -> R<()> {
        let n = self.i32()?;
        if n < 0 {
            return Err(Eof);
        }
        self.skip(n as usize)
    }
}

/// Decode Java modified UTF-8 (NUL as C0 80, supplementary chars as surrogate pairs).
pub fn decode_mutf8(b: &[u8]) -> String {
    let mut units: Vec<u16> = Vec::with_capacity(b.len());
    let mut i = 0;
    while i < b.len() {
        let c = b[i];
        if c < 0x80 {
            units.push(c as u16);
            i += 1;
        } else if c & 0xE0 == 0xC0 && i + 1 < b.len() {
            units.push(((c as u16 & 0x1F) << 6) | (b[i + 1] as u16 & 0x3F));
            i += 2;
        } else if c & 0xF0 == 0xE0 && i + 2 < b.len() {
            units.push(((c as u16 & 0x0F) << 12) | ((b[i + 1] as u16 & 0x3F) << 6) | (b[i + 2] as u16 & 0x3F));
            i += 3;
        } else {
            units.push(0xFFFD);
            i += 1;
        }
    }
    String::from_utf16_lossy(&units)
}

/// Encode as Java modified UTF-8 (without the length prefix).
pub fn encode_mutf8(s: &str, out: &mut Vec<u8>) {
    for u in s.encode_utf16() {
        if (0x0001..=0x007F).contains(&u) {
            out.push(u as u8);
        } else if u <= 0x07FF {
            out.push(0xC0 | (u >> 6) as u8);
            out.push(0x80 | (u & 0x3F) as u8);
        } else {
            out.push(0xE0 | (u >> 12) as u8);
            out.push(0x80 | ((u >> 6) & 0x3F) as u8);
            out.push(0x80 | (u & 0x3F) as u8);
        }
    }
}

/// Queue of plaintext outgoing frames, in send order. `Conn::flush` encrypts and writes it.
#[derive(Default)]
pub struct Out {
    pub b: Vec<u8>,
    start: usize,
    /// Frames queued since creation (statistics / tests).
    pub frames: u64,
}

impl Out {
    pub fn begin(&mut self, cmd: i8) -> &mut Self {
        self.start = self.b.len();
        self.b.push(cmd as u8);
        self.b.push(0);
        self.b.push(0);
        self
    }
    /// `messageNotLogin` (-29), `messageNotMap` (-28), `messageSubCommand` (-30).
    pub fn sub(&mut self, cmd: i8, sub: i8) -> &mut Self {
        self.begin(cmd);
        self.i8(sub)
    }
    pub fn i8(&mut self, v: i8) -> &mut Self {
        self.b.push(v as u8);
        self
    }
    /// `writeByte(int)` keeps the low 8 bits.
    pub fn byte(&mut self, v: i32) -> &mut Self {
        self.b.push(v as u8);
        self
    }
    pub fn bool(&mut self, v: bool) -> &mut Self {
        self.b.push(v as u8);
        self
    }
    /// `writeShort(int)` keeps the low 16 bits.
    pub fn short(&mut self, v: i32) -> &mut Self {
        self.b.extend_from_slice(&(v as u16).to_be_bytes());
        self
    }
    pub fn int(&mut self, v: i32) -> &mut Self {
        self.b.extend_from_slice(&v.to_be_bytes());
        self
    }
    pub fn utf(&mut self, s: &str) -> &mut Self {
        let at = self.b.len();
        self.b.push(0);
        self.b.push(0);
        encode_mutf8(s, &mut self.b);
        let n = (self.b.len() - at - 2) as u16;
        self.b[at..at + 2].copy_from_slice(&n.to_be_bytes());
        self
    }
    pub fn end(&mut self) {
        let n = (self.b.len() - self.start - 3) as u16;
        let s = self.start;
        self.b[s + 1..s + 3].copy_from_slice(&n.to_be_bytes());
        self.frames += 1;
    }
    pub fn is_empty(&self) -> bool {
        self.b.is_empty()
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn mutf8_roundtrip_vietnamese() {
        let s = "Hôm nay con đã làm hết nhiệm vụ ta giao";
        let mut v = Vec::new();
        encode_mutf8(s, &mut v);
        assert_eq!(decode_mutf8(&v), s);
        // BMP only → identical to standard UTF-8.
        assert_eq!(v, s.as_bytes());
    }

    #[test]
    fn mutf8_nul_and_supplementary() {
        let mut v = Vec::new();
        encode_mutf8("a\u{0}b", &mut v);
        assert_eq!(v, [b'a', 0xC0, 0x80, b'b']);
        assert_eq!(decode_mutf8(&v), "a\u{0}b");
        let mut v = Vec::new();
        encode_mutf8("😀", &mut v);
        // Surrogate pair → two 3-byte sequences (CESU-8 style), not 4-byte UTF-8.
        assert_eq!(v.len(), 6);
        assert_eq!(decode_mutf8(&v), "😀");
    }

    #[test]
    fn reader_types_and_eof() {
        let b = [0xFF, 0x01, 0x80, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x02, b'h', b'i'];
        let mut r = Rd::new(&b);
        assert_eq!(r.i8().unwrap(), -1);
        assert!(r.bool().unwrap());
        assert_eq!(r.i16().unwrap(), -32768);
        assert_eq!(r.i32().unwrap(), 256);
        assert_eq!(r.utf().unwrap(), "hi");
        assert_eq!(r.left(), 0);
        assert_eq!(r.u8(), Err(Eof));
    }

    #[test]
    fn out_frames_match_java_capture() {
        // Bytes captured from the Java client (OptimizedMain) against a local fake server.
        let mut o = Out::default();
        o.sub(-29, -125).byte(1).byte(1).bool(true).int(240).int(320).bool(false).bool(false);
        o.utf("NSOUltraOptimized").byte(0).int(0).byte(0).int(0).utf("0").end();
        let hex: String = o.b[3..].iter().map(|x| format!("{:02x}", x)).collect();
        assert_eq!(hex, "83010101000000f000000140000000114e534f556c7472614f7074696d697a656400000000000000000000000130");
        assert_eq!(o.b[0] as i8, -29);
        assert_eq!(u16::from_be_bytes([o.b[1], o.b[2]]), 46);

        let mut o = Out::default();
        o.sub(-29, -127).utf("capuser").utf("cappass").utf("2.1.7").utf("").utf("").utf("113174251444");
        o.byte(0).utf("VALID_CLIENT_KEY").end();
        let hex: String = o.b[3..].iter().map(|x| format!("{:02x}", x)).collect();
        assert_eq!(hex, "810007636170757365720007636170706173730005322e312e3700000000000c31313331373432353134343400001056414c49445f434c49454e545f4b4559");
        assert_eq!(u16::from_be_bytes([o.b[1], o.b[2]]), 63);
    }
}
