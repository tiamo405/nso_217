//! `nso-uplevel`: every part of the uplevel road in one process with one dashboard. The parts are
//! libraries (`1to35/`, `35to49/`, `49to6x/`); an account plays the ones ticked for it, one after the other.

#[macro_use]
extern crate nso_uplevel_core as core_;

mod bot;
#[cfg(test)]
mod e2e;
mod fake;

use core_::config::App;

pub static APP: App = App {
    bin: "nso-uplevel",
    title: "Uplevel",
    accounts: "account-uplevel.csv",
    web_port: 8091,
    run: "uplevel",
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
