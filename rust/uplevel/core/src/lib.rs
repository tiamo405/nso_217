//! What every uplevel program shares: protocol, connection, game state, movement and
//! combat, the account runner, workers, proxies, dashboard server, and the character
//! upkeep (skills, gear, bag, potions, food) used at every level range.
//!
//! The program (`app/`) supplies a [`config::App`] and a [`flow::Feature`].

#[macro_use]
pub mod logx;

pub mod auto;
pub mod checkin;
pub mod config;
pub mod data;
pub mod fake;
pub mod flow;
pub mod game;
pub mod hub;
pub mod entry;
pub mod net;
pub mod proto;
pub mod proxy;
pub mod quest;
pub mod route;
pub mod runner;
pub mod skill;
pub mod svc;
pub mod text;
pub mod tilemap;
pub mod upkeep;
pub mod web;
