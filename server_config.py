"""Server game duy nhất, dùng chung cho web control Ubuntu và Windows."""

from __future__ import annotations

import os
from pathlib import Path


def _read_server() -> str:
    """Env NSO_SERVER > file server.conf ở gốc repo."""
    value = os.environ.get("NSO_SERVER", "").strip()
    if value:
        return value
    conf = Path(__file__).resolve().parent / "server.conf"
    for line in conf.read_text(encoding="utf-8").splitlines():
        if line.strip().startswith("NSO_SERVER="):
            return line.split("=", 1)[1].strip()
    raise RuntimeError(f"Thiếu NSO_SERVER=host:port trong {conf}")


# Giá trị truyền cho Java qua -Dnso.server / NSO_SERVER (dạng host:port).
DEFAULT_SERVER = _read_server()
GAME_HOST, _, _port = DEFAULT_SERVER.rpartition(":")
GAME_PORT = int(_port)
SERVER_LABELS = {DEFAULT_SERVER: f"NSO 217 ({DEFAULT_SERVER})"}


def normalize_server(value: str | None = None) -> str:
    """Luôn trả về server duy nhất.

    Giá trị cũ ("tk", "ninjamobile", ...) trong state/schedule.json vẫn được
    chấp nhận để không lỗi khi đọc cấu hình đã lưu, nhưng đều quy về IP mới.
    """
    return DEFAULT_SERVER
