//! Real server data on disk, for the tests and the scripted local server.

/// The four data blobs as the server sent them: a Rust bot's cache, else the Java RMS cache.
pub fn load_blobs(root: &std::path::Path) -> Option<[Vec<u8>; 4]> {
    let find = |kind: &str| -> Option<Vec<u8>> {
        let dirs = ["rust/uplevel/run/uplevel/cache", "rust/uplevel/run/1to35/cache", "rust/nvhn/run/cache"].map(|d| std::fs::read_dir(root.join(d)));
        for e in dirs.into_iter().flatten().flatten().flatten() {
            let n = e.file_name().to_string_lossy().to_string();
            if n.starts_with(&format!("{}-v", kind)) && n.ends_with(".bin") {
                return std::fs::read(e.path()).ok();
            }
        }
        None
    };
    if let (Some(a), Some(b), Some(c), Some(d)) = (find("data"), find("map"), find("skill"), find("item")) {
        return Some([a, b, c, d]);
    }
    let j = root.join("optimized-runtime/workers/worker-01/home/.nso-headless-rms");
    let rd = |n: &str| std::fs::read(j.join(n)).ok();
    Some([rd("vjdata.rs")?, rd("vjmap.rs")?, rd("vjskillnhanban.rs")?, rd("vjitem.rs")?])
}
