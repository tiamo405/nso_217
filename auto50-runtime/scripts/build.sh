#!/usr/bin/env bash
# Build AUTO50_X1 headless: src AUTO50 (nso/**) + stub javax.microedition (auto50-runtime/stubs) + Auto50Main.
set -euo pipefail
RUNTIME_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
REPO_DIR=$(dirname -- "$RUNTIME_DIR")
AUTO50_DIR=${AUTO50_SRC_DIR:-$REPO_DIR/AUTO50_X1-NetBeans-FullSource}
CLASSES=$RUNTIME_DIR/build/classes
STAGING=$RUNTIME_DIR/build/src-auto50
rm -rf "$CLASSES" "$STAGING"; mkdir -p "$CLASSES" "$STAGING"
# Bản sao src AUTO50 (không sửa gốc). Java 9+: "".getClass() là lớp java.base nên getResourceAsStream
# không thấy classpath -> map/font/x1 trả null; đổi sang lớp của game.
cp -r "$AUTO50_DIR/src/nso" "$STAGING/"
grep -rl '"".getClass().getResourceAsStream' "$STAGING" | xargs -r sed -i 's/"".getClass().getResourceAsStream/nso.GameMidlet.class.getResourceAsStream/g'
find "$RUNTIME_DIR/stubs" "$RUNTIME_DIR/src" "$STAGING" -name '*.java' >"$RUNTIME_DIR/build/sources.txt"
javac -nowarn -encoding UTF-8 --release 8 -d "$CLASSES" @"$RUNTIME_DIR/build/sources.txt" 2>&1 | grep -v '^warning\|^Note' || true
[[ -f "$CLASSES/Auto50Main.class" ]] || { echo "Build lỗi" >&2; exit 1; }
# Tài nguyên game (font, map, ảnh...) trừ acc.txt rỗng: acc.txt riêng từng worker.
(cd "$AUTO50_DIR/resources" && find . -type f ! -name acc.txt ! -path './META-INF/*' -exec cp --parents {} "$CLASSES" \;)
echo "OK: $CLASSES"
