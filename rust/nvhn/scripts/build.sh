#!/usr/bin/env bash
# Build bản release của nso-nvhn. Cài Rust (không cần sudo) nếu chưa có:
#   curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh -s -- -y
set -euo pipefail
source "$(dirname -- "${BASH_SOURCE[0]}")/common.sh"

if ! CARGO=$(nvhn_cargo); then
    echo "Không tìm thấy cargo. Cài Rust bằng rustup (xem ghi chú đầu file này)." >&2
    exit 1
fi
cd -- "$NVHN_DIR"
"$CARGO" build --release "$@"
ls -la "$NVHN_DIR/target/release/nso-nvhn"
