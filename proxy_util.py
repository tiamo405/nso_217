"""Proxy SOCKS5 cho script Python, cùng định dạng proxy-tk.txt của uplevel.

Mỗi dòng: host:port:user:pass. Dùng lại parser + SOCKS5 trong test_proxy_login.py.
"""

from __future__ import annotations

import socket

from test_proxy_login import masked, parse_proxy_text, socks5_connect


def parse_proxies(text: str) -> list[tuple]:
    """[(host, port, user, pass)]; dòng sai định dạng/trùng -> ValueError."""
    rows = parse_proxy_text(text)
    errors = [f"dòng {n}: {masked(raw)} ({err})" for n, raw, _, err in rows if err]
    if errors:
        raise ValueError("Proxy lỗi: " + "; ".join(errors))
    return [proxy for _, _, proxy, _ in rows]


def label(proxy) -> str:
    """Tên hiển thị trong log: không lộ user/pass."""
    return "IP máy" if proxy is None else f"{proxy[0]}:{proxy[1]}"


def lane_proxy(lane_index: int, proxies: list):
    """Luồng thứ lane_index (từ 0) dùng IP nào: vòng tròn [IP máy, proxy1, proxy2...]."""
    pool = [None, *proxies]
    return pool[lane_index % len(pool)]


def open_socket(host: str, port: int, proxy, timeout: float = 15) -> socket.socket:
    if proxy is None:
        return socket.create_connection((host, port), timeout)
    return socks5_connect(proxy, host, port, timeout)
