//! Text matching: the server's wording may lack marks or differ in case.

/// Lower-case, Vietnamese marks removed, `đ` → `d` (like `normalize_text` of the Python tools).
pub fn fold(s: &str) -> String {
    const GROUPS: [(&str, char); 12] = [
        ("àáảãạăằắẳẵặâầấẩẫậ", 'a'),
        ("èéẻẽẹêềếểễệ", 'e'),
        ("ìíỉĩị", 'i'),
        ("òóỏõọôồốổỗộơờớởỡợ", 'o'),
        ("ùúủũụưừứửữự", 'u'),
        ("ỳýỷỹỵ", 'y'),
        ("đ", 'd'),
        ("\u{300}", '\0'),
        ("\u{301}", '\0'),
        ("\u{303}", '\0'),
        ("\u{309}", '\0'),
        ("\u{323}", '\0'),
    ];
    let mut out = String::with_capacity(s.len());
    for c in s.chars().flat_map(|c| c.to_lowercase()) {
        match GROUPS.iter().find(|(set, _)| set.contains(c)) {
            Some((_, '\0')) => {}
            Some((_, b)) => out.push(*b),
            None => out.push(c),
        }
    }
    out.split_whitespace().collect::<Vec<_>>().join(" ")
}

/// `s` contains `part`, both folded.
pub fn has(s: &str, part: &str) -> bool {
    fold(s).contains(&fold(part))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn folding() {
        assert_eq!(fold("  Ninja  PHI Tiêu "), "ninja phi tieu");
        assert_eq!(fold("Đao"), "dao");
        assert!(has("Con đã TẮT chức năng", "tắt chức năng"));
    }
}
