"""Chọn binary GraalVM native-image cho các launcher Python (Windows). Xem NATIVE.md.

build.sh của mỗi runtime tạo build/native/nso-<runtime>[.exe] khi máy có GraalVM; có binary thì
chạy nó thay java. Ép chạy JVM: đặt JAVA_BIN hoặc NSO_NATIVE=0.
"""
from __future__ import annotations

import os
from pathlib import Path


def native_bin(build_dir: Path | str, runtime: str) -> str | None:
    if os.environ.get("JAVA_BIN") or os.environ.get("NSO_NATIVE") == "0":
        return None
    for name in (f"nso-{runtime}.exe", f"nso-{runtime}"):
        path = Path(build_dir) / "native" / name
        if path.is_file():
            return str(path)
    return None


def launch_command(build_dir: Path | str, runtime: str, java_cmd: list[str]) -> list[str]:
    """java_cmd[0] là java; có binary native thì thay bằng nó và bỏ cờ -XX (native báo lỗi)."""
    native = native_bin(build_dir, runtime)
    if native is None:
        return java_cmd
    return [native] + [arg for arg in java_cmd[1:] if not arg.startswith("-XX:")]


def is_native_image_name(name: str) -> bool:
    """Tên tiến trình của binary worker (nso-optimized.exe, nso-uplevel35...)."""
    return name.lower().startswith("nso-")
