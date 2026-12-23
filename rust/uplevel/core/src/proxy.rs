//! SOCKS5 proxies, ported from the Java worker's runtime.
//!
//! Sources: `optimized-runtime/src/javax/microedition/io/Connector.java`
//! (`openSocks5Socket`: the bytes on the wire) and
//! `optimized-runtime/scripts/proxy_support.py` (file format, probing, how workers
//! are shared out between proxies and the machine's own network) plus
//! `optimized-runtime/scripts/build-workers.sh` (how accounts are split into workers).

use std::io;
use std::time::Duration;
use tokio::io::{AsyncReadExt, AsyncWriteExt};
use tokio::net::TcpStream;

/// One line of `proxy-tk.txt`: `host:port:user:password`.
#[derive(Clone, PartialEq, Eq)]
pub struct Proxy {
    pub host: String,
    pub port: u16,
    pub user: String,
    pub pass: String,
}

// The password never reaches a log line, not even through `{:?}`.
impl std::fmt::Debug for Proxy {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        f.write_str(&self.masked())
    }
}

impl Proxy {
    /// `proxy_support.masked`.
    pub fn masked(&self) -> String {
        format!("{}:{}:{}:***", self.host, self.port, self.user)
    }
    pub fn endpoint(&self) -> String {
        format!("{}:{}", self.host.to_lowercase(), self.port)
    }
}

/// `proxy_support.parse_proxy`.
pub fn parse_line(raw: &str, line_number: usize) -> Result<Proxy, String> {
    let parts: Vec<&str> = raw.trim().splitn(4, ':').collect();
    if parts.len() != 4 || parts.iter().any(|p| p.is_empty()) {
        return Err(format!("dòng {} không đúng host:port:user:password", line_number));
    }
    let port: u32 = parts[1].parse().map_err(|_| format!("dòng {} có port không hợp lệ", line_number))?;
    if !(1..=65535).contains(&port) {
        return Err(format!("dòng {} có port ngoài phạm vi", line_number));
    }
    if parts[2].len() > 255 || parts[3].len() > 255 {
        return Err(format!("dòng {} có username/password SOCKS5 quá dài", line_number));
    }
    Ok(Proxy { host: parts[0].to_string(), port: port as u16, user: parts[2].to_string(), pass: parts[3].to_string() })
}

/// `proxy_support.load_proxies`: blank lines and `#` comments are skipped, a repeated
/// `host:port` is an error.
pub fn parse_file(content: &str) -> Result<Vec<Proxy>, String> {
    let content = content.strip_prefix('\u{feff}').unwrap_or(content);
    let mut out: Vec<Proxy> = Vec::new();
    for (i, raw) in content.lines().enumerate() {
        if raw.trim().is_empty() || raw.trim_start().starts_with('#') {
            continue;
        }
        let p = parse_line(raw, i + 1)?;
        if out.iter().any(|o| o.endpoint() == p.endpoint()) {
            return Err(format!("proxy trùng endpoint {}", p.endpoint()));
        }
        out.push(p);
    }
    Ok(out)
}

fn bad(msg: &str) -> io::Error {
    io::Error::new(io::ErrorKind::Other, msg.to_string())
}

/// `Connector.openSocks5Socket`: username/password auth, CONNECT by host name.
/// Byte for byte what the Java worker sends; 10 s to reach the proxy, 15 s for the
/// handshake.
pub async fn socks5_connect(p: &Proxy, target_host: &str, target_port: u16) -> io::Result<TcpStream> {
    let user = p.user.as_bytes();
    let pass = p.pass.as_bytes();
    let target = target_host.as_bytes();
    if user.len() > 255 || pass.len() > 255 || target.len() > 255 || target.is_empty() {
        return Err(bad("Invalid SOCKS5 proxy field length"));
    }
    let mut s = tokio::time::timeout(Duration::from_secs(10), TcpStream::connect((p.host.as_str(), p.port)))
        .await
        .map_err(|_| bad("SOCKS5 proxy không phản hồi trong 10 giây"))??;
    s.set_nodelay(true)?;
    let hs = async {
        s.write_all(&[5, 2, 0, 2]).await?;
        let mut method = [0u8; 2];
        s.read_exact(&mut method).await?;
        if method != [5, 2] {
            return Err(bad("SOCKS5 username/password method rejected"));
        }
        let mut auth = Vec::with_capacity(3 + user.len() + pass.len());
        auth.push(1);
        auth.push(user.len() as u8);
        auth.extend_from_slice(user);
        auth.push(pass.len() as u8);
        auth.extend_from_slice(pass);
        s.write_all(&auth).await?;
        let mut resp = [0u8; 2];
        s.read_exact(&mut resp).await?;
        if resp != [1, 0] {
            return Err(bad("SOCKS5 authentication failed"));
        }
        let mut req = Vec::with_capacity(7 + target.len());
        req.extend_from_slice(&[5, 1, 0, 3, target.len() as u8]);
        req.extend_from_slice(target);
        req.extend_from_slice(&target_port.to_be_bytes());
        s.write_all(&req).await?;
        let mut head = [0u8; 4];
        s.read_exact(&mut head).await?;
        if head[0] != 5 || head[1] != 0 {
            return Err(bad(&format!("SOCKS5 CONNECT failed: {}", head[1])));
        }
        let rest = match head[3] {
            1 => 6,
            3 => {
                let mut n = [0u8; 1];
                s.read_exact(&mut n).await?;
                n[0] as usize + 2
            }
            4 => 18,
            _ => return Err(bad("Invalid SOCKS5 response address")),
        };
        let mut skip = [0u8; 257];
        s.read_exact(&mut skip[..rest]).await?;
        Ok(())
    };
    tokio::time::timeout(Duration::from_secs(15), hs).await.map_err(|_| bad("SOCKS5 proxy không trả lời trong 15 giây"))??;
    Ok(s)
}

/// `proxy_support.probe`: can this proxy reach the game server? 8 s like the script.
pub async fn probe(p: &Proxy, target_host: &str, target_port: u16) -> Result<(), String> {
    match tokio::time::timeout(Duration::from_secs(8), socks5_connect(p, target_host, target_port)).await {
        Ok(Ok(_)) => Ok(()),
        Ok(Err(e)) => Err(e.to_string()),
        Err(_) => Err("quá 8 giây".to_string()),
    }
}

/// Split `total` things into `parts` consecutive blocks; the first `total % parts`
/// blocks get one more. Returns the size of each block. This is both
/// `build-workers.sh` (accounts → workers) and `proxy_support.even_plan`
/// (workers → proxies).
pub fn even_sizes(total: usize, parts: usize) -> Vec<usize> {
    if parts == 0 {
        return Vec::new();
    }
    let (base, extra) = (total / parts, total % parts);
    (0..parts).map(|i| base + usize::from(i < extra)).collect()
}

/// Accounts of each worker ("luồng"), in file order: worker 1 gets the first block.
/// `workers == 0` or more workers than accounts → one account per worker.
pub fn lanes(total: usize, workers: usize) -> Vec<Vec<usize>> {
    let w = if workers == 0 || workers > total { total } else { workers };
    let mut out = Vec::with_capacity(w);
    let mut at = 0;
    for size in even_sizes(total, w) {
        out.push((at..at + size).collect());
        at += size;
    }
    out
}

/// Which proxy each worker uses: `Some(i)` = `proxies[i]`, `None` = the machine's own
/// network. With `use_local` the machine counts as one more share, the last block
/// (`NSO_PROXY_USE_LOCAL`, on by default in the Java scripts).
pub fn plan(workers: usize, proxies: usize, use_local: bool) -> Vec<Option<usize>> {
    if proxies == 0 {
        return vec![None; workers];
    }
    let slots = proxies + usize::from(use_local);
    let mut out = Vec::with_capacity(workers);
    for (slot, size) in even_sizes(workers, slots).into_iter().enumerate() {
        for _ in 0..size {
            out.push(if slot < proxies { Some(slot) } else { None });
        }
    }
    out
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn proxy_file_rules() {
        let f = "\u{feff}# ghi chú\n\n1.2.3.4:1080:u1:p:with:colons\nHost.example:9000:u2:p2\n";
        let v = parse_file(f).unwrap();
        assert_eq!(v.len(), 2);
        assert_eq!((v[0].host.as_str(), v[0].port, v[0].user.as_str(), v[0].pass.as_str()), ("1.2.3.4", 1080, "u1", "p:with:colons"));
        assert_eq!(v[1].endpoint(), "host.example:9000");
        // The password is never printed.
        assert_eq!(format!("{:?}", v[0]), "1.2.3.4:1080:u1:***");
        assert_eq!(parse_file("1.2.3.4:1080:u:p\n1.2.3.4:1080:x:y").unwrap_err(), "proxy trùng endpoint 1.2.3.4:1080");
        assert_eq!(parse_file("a:b:c").unwrap_err(), "dòng 1 không đúng host:port:user:password");
        assert_eq!(parse_file("\na:x:c:d").unwrap_err(), "dòng 2 có port không hợp lệ");
        assert_eq!(parse_file("a:70000:c:d").unwrap_err(), "dòng 1 có port ngoài phạm vi");
        assert!(parse_file("").unwrap().is_empty());
    }

    #[test]
    fn accounts_split_like_build_workers() {
        // 1000 accounts / 250 workers = 4 each, consecutive.
        let l = lanes(1000, 250);
        assert_eq!(l.len(), 250);
        assert_eq!(l[0], vec![0, 1, 2, 3]);
        assert_eq!(l[249], vec![996, 997, 998, 999]);
        // 11 accounts / 3 workers = 4 + 4 + 3.
        assert_eq!(lanes(11, 3), vec![vec![0, 1, 2, 3], vec![4, 5, 6, 7], vec![8, 9, 10]]);
        // 0 = everything at once; more workers than accounts likewise.
        assert_eq!(lanes(3, 0), vec![vec![0], vec![1], vec![2]]);
        assert_eq!(lanes(2, 9), vec![vec![0], vec![1]]);
        assert!(lanes(0, 4).is_empty());
    }

    #[test]
    fn workers_shared_out_like_proxy_support() {
        // The example in proxy_support.py: 50 workers / 2 proxies + local = 17 + 17 + 16.
        let p = plan(50, 2, true);
        assert_eq!(p.iter().filter(|x| **x == Some(0)).count(), 17);
        assert_eq!(p.iter().filter(|x| **x == Some(1)).count(), 17);
        assert_eq!(p.iter().filter(|x| x.is_none()).count(), 16);
        assert_eq!((p[0], p[16], p[17], p[33], p[34], p[49]), (Some(0), Some(0), Some(1), Some(1), None, None));
        // The README example: 10 workers / 4 proxies = 2+2+2+2 + 2 on the machine.
        assert_eq!(
            plan(10, 4, true),
            vec![Some(0), Some(0), Some(1), Some(1), Some(2), Some(2), Some(3), Some(3), None, None]
        );
        // NSO_PROXY_USE_LOCAL=0.
        assert_eq!(plan(5, 2, false), vec![Some(0), Some(0), Some(0), Some(1), Some(1)]);
        // Fewer workers than shares: the last shares stay unused.
        assert_eq!(plan(2, 4, true), vec![Some(0), Some(1)]);
        assert_eq!(plan(3, 0, true), vec![None, None, None]);
    }

    /// A SOCKS5 server that checks every byte the client sends, then relays.
    #[test]
    fn socks5_handshake_bytes_and_relay() {
        use tokio::net::TcpListener;
        let rt = tokio::runtime::Builder::new_current_thread().enable_io().enable_time().build().unwrap();
        rt.block_on(async {
            let target = TcpListener::bind("127.0.0.1:0").await.unwrap();
            let tport = target.local_addr().unwrap().port();
            let proxy_l = TcpListener::bind("127.0.0.1:0").await.unwrap();
            let pport = proxy_l.local_addr().unwrap().port();

            let echo = tokio::spawn(async move {
                let (mut s, _) = target.accept().await.unwrap();
                let mut b = [0u8; 5];
                s.read_exact(&mut b).await.unwrap();
                s.write_all(&b).await.unwrap();
            });
            let srv = tokio::spawn(async move {
                let mut seen = Vec::new();
                for _ in 0..2 {
                    let (mut s, _) = proxy_l.accept().await.unwrap();
                    let mut g = [0u8; 4];
                    s.read_exact(&mut g).await.unwrap();
                    assert_eq!(g, [5, 2, 0, 2]);
                    s.write_all(&[5, 2]).await.unwrap();
                    let mut h = [0u8; 2];
                    s.read_exact(&mut h).await.unwrap();
                    assert_eq!(h[0], 1);
                    let mut u = vec![0u8; h[1] as usize];
                    s.read_exact(&mut u).await.unwrap();
                    let mut n = [0u8; 1];
                    s.read_exact(&mut n).await.unwrap();
                    let mut pw = vec![0u8; n[0] as usize];
                    s.read_exact(&mut pw).await.unwrap();
                    if pw != b"good" {
                        s.write_all(&[1, 1]).await.unwrap();
                        seen.push((u, pw, Vec::new()));
                        continue;
                    }
                    s.write_all(&[1, 0]).await.unwrap();
                    let mut q = [0u8; 5];
                    s.read_exact(&mut q).await.unwrap();
                    assert_eq!(&q[..4], &[5, 1, 0, 3]);
                    let mut host = vec![0u8; q[4] as usize + 2];
                    s.read_exact(&mut host).await.unwrap();
                    let port = u16::from_be_bytes([host[host.len() - 2], host[host.len() - 1]]);
                    host.truncate(host.len() - 2);
                    let mut up = TcpStream::connect(("127.0.0.1", port)).await.unwrap();
                    // Reply with a domain-typed bound address to exercise that branch.
                    s.write_all(&[5, 0, 0, 3, 2, b'o', b'k', 0, 80]).await.unwrap();
                    seen.push((u, pw, host));
                    let _ = tokio::io::copy_bidirectional(&mut s, &mut up).await;
                }
                seen
            });

            let p = Proxy { host: "127.0.0.1".into(), port: pport, user: "bob".into(), pass: "bad".into() };
            let e = socks5_connect(&p, "127.0.0.1", tport).await.unwrap_err();
            assert_eq!(e.to_string(), "SOCKS5 authentication failed");

            let p = Proxy { pass: "good".into(), ..p };
            let mut s = socks5_connect(&p, "127.0.0.1", tport).await.unwrap();
            s.write_all(b"hello").await.unwrap();
            let mut b = [0u8; 5];
            s.read_exact(&mut b).await.unwrap();
            assert_eq!(&b, b"hello");
            drop(s);
            echo.await.unwrap();
            let seen = srv.await.unwrap();
            assert_eq!(seen[0].0, b"bob");
            assert_eq!(seen[1], (b"bob".to_vec(), b"good".to_vec(), b"127.0.0.1".to_vec()));
        });
    }
}
