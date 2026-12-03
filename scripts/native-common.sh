# Source từ start-workers.sh / run-one.sh: chọn binary native-image nếu build đã tạo (xem NATIVE.md).
#   nso_use_native <binary>   -> có binary, JAVA_BIN chưa đặt, NSO_NATIVE!=0: JAVA_BIN=<binary>, return 0
#   nso_strip_xx "<opts>"     -> in lại opts bỏ cờ -XX:* (binary native báo lỗi "Could not find option")
# Ép chạy JVM: JAVA_BIN=java hoặc NSO_NATIVE=0.

nso_use_native() {
    local bin=$1
    [[ -z "${JAVA_BIN:-}" && "${NSO_NATIVE:-1}" != 0 ]] || return 1
    [[ -x "$bin" ]] || return 1
    JAVA_BIN=$bin
    return 0
}

nso_strip_xx() {
    local out=() a
    for a in $1; do
        [[ "$a" == -XX:* ]] || out+=("$a")
    done
    printf '%s' "${out[*]}"
}
