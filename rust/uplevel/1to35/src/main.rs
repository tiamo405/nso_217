//! `nso-uplevel1to35`: main quest and level 1 → 35 (`uplevel1to35/` of the Java client).

#[macro_use]
extern crate nso_uplevel_core as core_;

mod as20;
mod as35;
mod bot;
#[cfg(test)]
mod e2e;
mod fake;
mod gift;
mod task12;
mod task17;

use core_::config::App;

pub static APP: App = App {
    bin: "nso-uplevel1to35",
    title: "Uplevel 1 → 35",
    accounts: "account-1to35.csv",
    web_port: 8091,
    run: "1to35",
    page: include_str!("../web/index.html"),
};

fn main() {
    // Local scripted server, for trying the program and its dashboard without the real one.
    let mut args = std::env::args().skip(1);
    if args.next().as_deref() == Some("--fake-server") {
        let port = args.next().and_then(|p| p.parse().ok()).unwrap_or(14499);
        return fake::main(port);
    }
    core_::entry::main::<bot::Bot>(&APP);
}
