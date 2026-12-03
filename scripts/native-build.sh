#!/usr/bin/env bash
# Build binary GraalVM native-image từ thư mục classes đã ghép của một runtime (dùng chung mọi build.sh).
#   native-build.sh <classes_dir> <output_path_không_đuôi>
# Không tìm thấy native-image hoặc NSO_NATIVE=0 => bỏ qua (exit 0), runtime vẫn chạy bằng java.
# Tìm theo thứ tự: NATIVE_IMAGE, GRAALVM_HOME/bin, JAVA_HOME/bin, PATH, ~/.local/opt/graalvm*/bin.
# Windows (Git Bash): cần GraalVM + Visual Studio Build Tools (C++); binary ra <output>.exe. Xem NATIVE.md.
set -euo pipefail

CLASSES_DIR=${1:?Usage: native-build.sh <classes_dir> <output_path>}
OUTPUT=${2:?Usage: native-build.sh <classes_dir> <output_path>}

if [[ "${NSO_NATIVE:-1}" == 0 ]]; then
    echo "[native] bỏ qua (NSO_NATIVE=0); worker chạy bằng java"
    exit 0
fi

find_native_image() {
    local c
    for c in "${NATIVE_IMAGE:-}" \
            ${GRAALVM_HOME:+"$GRAALVM_HOME/bin/native-image" "$GRAALVM_HOME/bin/native-image.cmd"} \
            ${JAVA_HOME:+"$JAVA_HOME/bin/native-image" "$JAVA_HOME/bin/native-image.cmd"} \
            "$(command -v native-image 2>/dev/null || true)" \
            "$(command -v native-image.cmd 2>/dev/null || true)" \
            $(ls -d "$HOME"/.local/opt/graalvm*/bin/native-image 2>/dev/null | sort -V | tail -1); do
        [[ -n "$c" && -f "$c" ]] && { printf '%s' "$c"; return 0; }
    done
    return 1
}

if ! NATIVE_IMAGE=$(find_native_image); then
    echo "[native] không tìm thấy native-image (GraalVM); bỏ qua, worker chạy bằng java. Xem NATIVE.md"
    exit 0
fi

out_dir=$(dirname -- "$OUTPUT")
mkdir -p "$out_dir"
log="$out_dir/build.log"
args=(--no-fallback -H:+AddAllCharsets
      '-H:IncludeResources=map/.*|font/.*|x1/.*|[^/]*\.txt|[^/]*\.png')
cp_arg=$CLASSES_DIR
out_arg=$OUTPUT
case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*)
        cp_arg=$(cygpath -w "$CLASSES_DIR")
        out_arg=$(cygpath -w "$OUTPUT")
        ;;
    *)
        # Linker cần libz.so; máy thiếu zlib1g-dev chỉ có libz.so.1 => symlink tạm (không cần sudo).
        if [[ ! -e /usr/lib/x86_64-linux-gnu/libz.so && -e /usr/lib/x86_64-linux-gnu/libz.so.1 ]]; then
            mkdir -p "$out_dir/zlib"
            ln -sf /usr/lib/x86_64-linux-gnu/libz.so.1 "$out_dir/zlib/libz.so"
            args+=("-H:NativeLinkerOption=-L$out_dir/zlib")
        fi
        ;;
esac

echo "[native] $NATIVE_IMAGE -> $OUTPUT (~2 phút, cần ~2GB RAM)"
if ! (cd "$out_dir" && "$NATIVE_IMAGE" -cp "$cp_arg" -o "$out_arg" "${args[@]}" OptimizedMain >"$log" 2>&1); then
    tail -30 "$log" >&2
    echo "Build lỗi: native-image thất bại (log: $log). NSO_NATIVE=0 để chỉ build classes." >&2
    exit 1
fi
rm -rf -- "$out_dir/zlib"
echo "[native] xong: $(ls "$OUTPUT" "$OUTPUT.exe" 2>/dev/null | head -1)"
