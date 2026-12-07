#!/usr/bin/env bash
# Build runtime uplevelvdmq = uplevel49to6x (động cơ As35, skill lv50) + farm Vùng Đất Ma Quỷ (map 139 qua
# Kamakura ở Làng Tone): đánh quái thường lv6x, nhặt tử tinh thạch / chuyển tinh thạch / nguyên liệu.
#
# Ghép nguồn trong thư mục tạm, KHÔNG sửa src/, optimized-runtime/, uplevel/, uplevel35/, uplevel1to35/,
# uplevel35to49/:
#   1. src/ + optimized-runtime/src + optimized-runtime/overrides   nền headless tối ưu (AutoNvhn, TaThu của src)
#   2. uplevel/scripts/apply-transforms.sh                          lớp uplevel (AccountAutoManager, vá Controller...)
#                                                                   — y như uplevel1to35, As20 có nhưng không dùng
#   3. uplevel35/src/**                                             As35 + nhiệm vụ 18..23 + buff (class mới)
#   4. uplevel35to49/src/**                                         Uplevel35to49 + nhiệm vụ 24..32 (class mới)
#   5. uplevel35to49/transforms/apply.py                            hook AccountAutoManager/Controller/As35/...
#   6. uplevel49to6x/src/** + transforms/apply.py                 skill lv50 (Uplevel6xSkills), farmTick (không dùng)
#   7. uplevelvdmq/src/** + transforms/apply.py                   VdmqFarm chạy trước mọi bước của As35
set -euo pipefail
source "$(dirname -- "${BASH_SOURCE[0]}")/common.sh"

UPLEVEL_DIR="$REPO_DIR/uplevel"
UPLEVEL35_DIR="$REPO_DIR/uplevel35"
UPLEVEL35TO49_DIR="$REPO_DIR/uplevel35to49"
UPLEVEL49TO6X_DIR="$REPO_DIR/uplevel49to6x"
OPTIMIZED_DIR="$REPO_DIR/optimized-runtime"
ACCOUNT_CSV=$SOURCE_CSV

if [[ ! -f "$ACCOUNT_CSV" ]]; then
    echo "Không tìm thấy account CSV: $ACCOUNT_CSV" >&2
    exit 1
fi
if [[ "$BUILD_DIR" == / || "$BUILD_DIR" == "$RUNTIME_DIR" || "$BUILD_DIR" == "$REPO_DIR" ]]; then
    echo "UPLEVELVDMQ_BUILD_DIR không an toàn: $BUILD_DIR" >&2
    exit 1
fi

BUILD_PARENT=$(dirname -- "$BUILD_DIR")
BUILD_NAME=$(basename -- "$BUILD_DIR")
mkdir -p "$BUILD_PARENT"
STAGING_DIR=$(mktemp -d "$BUILD_PARENT/.${BUILD_NAME}.build.XXXXXX")
WORK_SRC_DIR="$STAGING_DIR/src"
STAGE_CLASSES_DIR="$STAGING_DIR/classes"
SOURCES_FILE="$STAGING_DIR/sources.txt"
BACKUP_DIR="$BUILD_PARENT/.${BUILD_NAME}.old.$$"

cleanup() {
    if [[ "${UPLEVELVDMQ_KEEP_STAGING:-0}" == 1 && -n "${STAGING_DIR:-}" ]]; then
        echo "Giữ thư mục staging: $STAGING_DIR" >&2
        rm -rf -- "$BACKUP_DIR"
        return
    fi
    rm -rf -- "${STAGING_DIR:-}" "$BACKUP_DIR"
}
trap cleanup EXIT

mkdir -p "$WORK_SRC_DIR" "$STAGE_CLASSES_DIR"

echo "[1/6] Copy src/ + nền optimized-runtime"
cp -R "$REPO_DIR/src"/. "$WORK_SRC_DIR"/
cp -R "$OPTIMIZED_DIR/src"/. "$WORK_SRC_DIR"/
cp -R "$OPTIMIZED_DIR/overrides"/. "$WORK_SRC_DIR"/

echo "[2/6] Lớp uplevel (AccountAutoManager + vá Controller/TileMap/...)"
"$UPLEVEL_DIR/scripts/apply-transforms.sh" "$WORK_SRC_DIR"

echo "[3/6] Class uplevel35 + uplevel35to49 + uplevel49to6x + uplevelvdmq"
copy_new_classes() {
    local from=$1 label=$2 java_file name
    while IFS= read -r -d '' java_file; do
        name=$(basename -- "$java_file")
        if [[ -e "$WORK_SRC_DIR/$name" ]]; then
            echo "Build lỗi: $label/$name trùng file có sẵn sau khi ghép." >&2
            exit 1
        fi
        cp -- "$java_file" "$WORK_SRC_DIR/$name"
    done < <(find "$from" -name '*.java' -print0)
}
copy_new_classes "$UPLEVEL35_DIR/src" "uplevel35/src"
copy_new_classes "$UPLEVEL35TO49_DIR/src" "uplevel35to49/src"
copy_new_classes "$UPLEVEL49TO6X_DIR/src" "uplevel49to6x/src"
copy_new_classes "$RUNTIME_DIR/src" "uplevelvdmq/src"

echo "[4/6] Hook AccountAutoManager / Controller / As35 / Uplevel35 / AutoNvhn / TaThu"
python3 "$UPLEVEL35TO49_DIR/transforms/apply.py" "$WORK_SRC_DIR"
python3 "$UPLEVEL49TO6X_DIR/transforms/apply.py" "$WORK_SRC_DIR"
python3 "$RUNTIME_DIR/transforms/apply.py" "$WORK_SRC_DIR"
for hook in 'Uplevel35to49.phase(me)' 'new As35()' 'onUplevel35Finished' 'Uplevel35to49.onDailyStopped("finished")' \
        'Uplevel35to49.onDailyStopped("limit")'; do
    grep -Fq -- "$hook" "$WORK_SRC_DIR/AccountAutoManager.java" || { echo "Build lỗi: thiếu hook '$hook'" >&2; exit 1; }
done
grep -Fq 'Uplevel35.onNpcMessage(' "$WORK_SRC_DIR/Controller.java" || { echo "Build lỗi: thiếu hook NPC trong Controller" >&2; exit 1; }
grep -Fq 'Uplevel35to49.findTask(taskId)' "$WORK_SRC_DIR/As35.java" || { echo "Build lỗi: As35 thiếu findTask hook" >&2; exit 1; }
grep -Fq 'Uplevel35to49.onNvhnTick(this)' "$WORK_SRC_DIR/AutoNvhn.java" || { echo "Build lỗi: AutoNvhn thiếu hook" >&2; exit 1; }
grep -Fq 'Uplevel35to49.onTaThuTick(this)' "$WORK_SRC_DIR/TaThu.java" || { echo "Build lỗi: TaThu thiếu hook" >&2; exit 1; }
grep -Fq 'VdmqFarm.tick(this, this.support, me)' "$WORK_SRC_DIR/As35.java" || { echo "Build lỗi: As35 thiếu hook VDMQ" >&2; exit 1; }
grep -Fq 'VdmqFarm.skipMob(' "$WORK_SRC_DIR/Auto.java" || { echo "Build lỗi: Auto thiếu lọc quái VDMQ" >&2; exit 1; }

echo "[5/6] javac"
find "$WORK_SRC_DIR" -name '*.java' | sort >"$SOURCES_FILE"
if ! javac -encoding UTF-8 -source 8 -target 8 -Xlint:none -nowarn -d "$STAGE_CLASSES_DIR" @"$SOURCES_FILE" \
    2>"$STAGING_DIR/javac.log"; then
    cat "$STAGING_DIR/javac.log" >&2
    echo "Build lỗi: javac thất bại" >&2
    exit 1
fi
for cls in OptimizedMain AccountAutoManager As35 Uplevel35 Uplevel35to49 Uplevel49Session TaskMatsurugiTreasure35 \
        TaskKirin37 TaskKirin38 TaskKirin39 TaskSoba41 TaskSoba43 TaskSoba45 TaskSoba47 TaskSoba49 UplevelStatus \
        Uplevel49to6x Uplevel6xGear Uplevel6xSkills VdmqFarm VdmqClean; do
    [[ -f "$STAGE_CLASSES_DIR/$cls.class" ]] || { echo "Build lỗi: thiếu $cls.class" >&2; exit 1; }
done

echo "[6/6] Tài nguyên (map, account.csv)"
cp -R "$WORK_SRC_DIR"/. "$STAGE_CLASSES_DIR"/
find "$STAGE_CLASSES_DIR" -name '*.java' -delete
mkdir -p "$STAGE_CLASSES_DIR/map"
for map_id in $(seq 0 159); do
    if [[ -f "$REPO_DIR/src/map/$map_id" ]]; then
        cp "$REPO_DIR/src/map/$map_id" "$STAGE_CLASSES_DIR/map/$map_id"
    elif [[ ! -f "$STAGE_CLASSES_DIR/map/$map_id" ]]; then
        : >"$STAGE_CLASSES_DIR/map/$map_id"
    fi
done
cp -- "$ACCOUNT_CSV" "$STAGE_CLASSES_DIR/account.csv"
if [[ -f "$REPO_DIR/delllllllllll.txt" ]]; then
    cp -- "$REPO_DIR/delllllllllll.txt" "$STAGE_CLASSES_DIR/delllllllllll.txt"
fi
if [[ "${UPLEVELVDMQ_KEEP_STAGING:-0}" != 1 ]]; then
    rm -rf -- "$WORK_SRC_DIR" "$SOURCES_FILE"
fi

# Binary native-image (RAM ~12MB/worker thay vì ~40MB JVM); không có GraalVM thì bỏ qua. Xem NATIVE.md.
"$REPO_DIR/scripts/native-build.sh" "$STAGE_CLASSES_DIR" "$STAGING_DIR/native/nso-uplevelvdmq"

if [[ -d "$BUILD_DIR" ]]; then
    mv -- "$BUILD_DIR" "$BACKUP_DIR"
fi
if ! mv -- "$STAGING_DIR" "$BUILD_DIR"; then
    [[ -d "$BACKUP_DIR" ]] && mv -- "$BACKUP_DIR" "$BUILD_DIR"
    exit 1
fi
STAGING_DIR=''
rm -rf -- "$BACKUP_DIR"
trap - EXIT
echo "Build uplevelvdmq thành công: $CLASSES_DIR"
