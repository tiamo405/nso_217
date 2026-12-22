//! "Không nhận kinh nghiệm" (no experience gain), not in the NVHN Java bot.
//!
//! Logic of `uplevelvdmq/src/VdmqFarm.java` (`ensureNoExp`, `onServerText`) and
//! `nhanexp_and_doiyenquaxu.py` (`ensure_no_exp_state`): Tajima (NPC 12, Làng Tone),
//! static menu entry 6, is a toggle. The server says nothing when the NPC is merely
//! opened and only answers a press, with a -26 dialog "Đã bật / Đã tắt không nhận kinh
//! nghiệm". So: press once to learn the state, press a second time when it is the
//! wrong one.
//!
//! Not every server has the feature: the client's own template for NPC 12 lists entry 6
//! as "Cài đặt mời" (checked on the nsm1 data), the server overrides it. A server that
//! never answers the press with that dialog is taken as one without the feature (`na`
//! on the web, its own colour), and the character carries on without it.
//!
//! Packet: `Service.menu(0, 12, 6, 0)` (Service.java:483) after walking to the NPC, as
//! `GameScr.fieldAB(TAJIMA_NPC, NO_EXP_MENU, 0)` does in VdmqFarm.

use crate::auto::{Client, Res};
use crate::config::StopAfter;
use crate::extras::fold;
use crate::hub;
use crate::lg;
use crate::svc;

pub const TONE_MAP: i32 = 22;
pub const TAJIMA: i32 = 12;
const NO_EXP_MENU: i32 = 6;
/// Presses at most (the same bound as VdmqFarm: read, then fix once; plus one more
/// when the first press went unanswered).
const MAX_PRESSES: u32 = 3;

/// The server's -26 answer to the Tajima toggle: `Some(true)` = now on.
pub fn classify(text: &str) -> Option<bool> {
    let f = fold(text);
    if !f.contains("khong nhan kinh nghiem") {
        return None;
    }
    if f.contains("da bat") {
        Some(true)
    } else if f.contains("da tat") {
        Some(false)
    } else {
        None
    }
}

/// What the saved state says about pressing again today.
pub fn needs_check(saved: &str, saved_at: i64, want: bool, today: i64) -> bool {
    let fresh = hub::game_day_of(saved_at) == today && saved_at > 0;
    match saved {
        // The server has no such feature: nothing to press (checked again tomorrow).
        "na" => !fresh,
        "on" => !(want && fresh),
        "off" => !(!want && fresh),
        _ => true,
    }
}

impl Client {
    /// Saved `(state, at)` of the character being played.
    pub(crate) fn noexp_saved(&self) -> (String, i64) {
        let st = self.stat.lock().unwrap();
        st.chars.iter().find(|c| c.name == self.g.name).map(|c| (c.noexp.clone(), c.noexp_at)).unwrap_or_default()
    }

    fn noexp_save(&mut self, state: &str) {
        let dir = self.log.dir.clone();
        let name = self.g.name.clone();
        let state = state.to_string();
        self.stat_edit(|st| {
            if let Some(c) = st.chars.iter_mut().find(|c| c.name == name) {
                c.noexp = state;
                c.noexp_at = hub::epoch();
                hub::save_chars(&dir, &st.chars);
            }
        });
    }

    /// NVHN, before the tasks: every character gets "Không nhận kinh nghiệm" on when the
    /// option is set, whatever its level. Once a day per character (saved state).
    pub(crate) async fn noexp_before_tasks(&mut self) -> Res<()> {
        if !self.sh.opts.no_exp || !matches!(self.sh.opts.stop_after, StopAfter::Never | StopAfter::Extras) {
            return Ok(());
        }
        let (saved, at) = self.noexp_saved();
        if !needs_check(&saved, at, true, hub::game_day()) {
            lg!(
                self.log,
                "RUST NOEXP: {} hôm nay đã {}, bỏ qua",
                self.g.name,
                if saved == "na" { "biết server không có Không nhận kinh nghiệm" } else { "bật Không nhận kinh nghiệm" }
            );
            return Ok(());
        }
        self.ensure_noexp(true).await.map(|_| ())
    }

    /// Go to Tajima and make the server's toggle match `want`. Returns the state the
    /// server reported last (`None`: no answer, or Tajima not reached).
    pub(crate) async fn ensure_noexp(&mut self, want: bool) -> Res<Option<bool>> {
        if self.g.hp <= 0 {
            lg!(self.log, "RUST NOEXP: nhân vật đang chết ở map {}, về làng trước", self.g.map_id);
            self.revive().await?;
        }
        let mut tries = 0;
        let was_active = self.g.auto_active;
        while self.g.map_id != TONE_MAP && tries < 40 {
            tries += 1;
            if self.g.hp <= 0 {
                // Leaving map 139 is an on-purpose death (`Client::go`): back to town first.
                self.revive().await?;
                continue;
            }
            self.g.auto_active = true;
            self.go(TONE_MAP).await?;
            self.sleep(100).await?;
        }
        self.g.auto_active = was_active;
        if self.g.map_id != TONE_MAP {
            lg!(self.log, "RUST NOEXP: không về được Làng Tone (đang ở map {}), thử lại lần sau", self.g.map_id);
            self.noexp_save("err");
            return Ok(None);
        }
        if self.g.npc_nearest(TAJIMA).is_none() {
            lg!(self.log, "RUST NOEXP: không thấy Tajima (npc {}) ở Làng Tone, thử lại lần sau", TAJIMA);
            self.noexp_save("err");
            return Ok(None);
        }
        let capture = self.g.capture;
        self.g.capture = true;
        let r = self.press_tajima(want).await;
        self.g.capture = capture;
        self.g.infos.clear();
        self.g.raw.clear();
        let (state, other) = r?;
        let name = self.g.name.clone();
        let lv = self.g.level;
        match state {
            Some(on) => {
                self.noexp_save(if on { "on" } else { "off" });
                if on == want {
                    lg!(self.log, "RUST NOEXP: {} level={} -> Không nhận kinh nghiệm {}", name, lv, if on { "BẬT" } else { "TẮT" });
                } else {
                    lg!(
                        self.log,
                        "RUST NOEXP lỗi: {} level={} muốn {}, server báo đang {} -> thử lại lần sau",
                        name,
                        lv,
                        if want { "bật" } else { "tắt" },
                        if on { "bật" } else { "tắt" }
                    );
                }
            }
            None => {
                self.noexp_save("na");
                lg!(
                    self.log,
                    "RUST NOEXP: server không trả lời nút Không nhận kinh nghiệm của Tajima (menu {}) -> coi như server KHÔNG CÓ chức năng này, bỏ qua{}",
                    NO_EXP_MENU,
                    if other.is_empty() { String::new() } else { format!(". Server trả: [{}]", other.join(" | ")) }
                );
            }
        }
        Ok(state)
    }

    /// Press the toggle until the answer matches `want` (at most `MAX_PRESSES`).
    /// Returns the last state read and any other server text seen meanwhile.
    async fn press_tajima(&mut self, want: bool) -> Res<(Option<bool>, Vec<String>)> {
        let mut state: Option<bool> = None;
        let mut other: Vec<String> = Vec::new();
        let mut silent = 0;
        for press in 1..=MAX_PRESSES {
            let Some(i) = self.g.npc_nearest(TAJIMA) else { break };
            let n = self.g.npcs[i];
            self.move_to(n.x as i32, n.y as i32).await?;
            self.g.npc_focus = Some(i);
            // nhanexp_and_doiyenquaxu.py waits 0.8 s after walking up before choosing.
            self.sleep(800).await?;
            self.g.infos.clear();
            lg!(self.log, "RUST NOEXP: bấm Tajima menu {} (lần {})", NO_EXP_MENU, press);
            svc::menu(&mut self.out, 0, TAJIMA, NO_EXP_MENU, 0);
            let mut got = None;
            let dl = self.now() + 8000;
            while got.is_none() && self.now() < dl {
                while !self.g.infos.is_empty() {
                    let t = self.g.infos.remove(0);
                    match classify(&t) {
                        Some(v) => {
                            lg!(self.log, "RUST NOEXP: server báo [{}]", t);
                            got = Some(v);
                        }
                        None => {
                            if other.len() < 5 {
                                other.push(t);
                            }
                        }
                    }
                }
                if got.is_none() {
                    self.sleep(100).await?;
                }
            }
            match got {
                Some(v) => {
                    state = Some(v);
                    if v == want {
                        break;
                    }
                }
                None => {
                    silent += 1;
                    // Two presses without a word: the server does not have it.
                    if state.is_none() && silent >= 2 {
                        break;
                    }
                }
            }
            self.sleep(600).await?;
        }
        Ok((state, other))
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn tajima_answers() {
        // Live answers seen in uplevelnlsk worker logs (nsm1).
        assert_eq!(classify("Đã bật không nhận kinh nghiệm"), Some(true));
        assert_eq!(classify("Đã tắt không nhận kinh nghiệm"), Some(false));
        assert_eq!(classify("Đã Bật Không Nhận Kinh Nghiệm."), Some(true));
        assert_eq!(classify("Bạn cần chờ thêm 5 giây nữa"), None);
        assert_eq!(classify("không nhận kinh nghiệm"), None);
    }

    #[test]
    fn once_a_day() {
        let today = hub::game_day_of(1_797_000_000);
        let at = 1_797_000_000;
        assert!(!needs_check("on", at, true, today));
        assert!(needs_check("on", at, false, today));
        assert!(needs_check("on", at - 86_400 * 2, true, today));
        assert!(!needs_check("off", at, false, today));
        assert!(needs_check("off", at, true, today));
        assert!(!needs_check("na", at, true, today));
        assert!(needs_check("na", at - 86_400 * 2, true, today));
        assert!(needs_check("err", at, true, today));
        assert!(needs_check("", 0, true, today));
    }
}
