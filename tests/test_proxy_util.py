import unittest
from collections import Counter
from pathlib import Path
from unittest import mock

import proxy_util
from tools_web import app as web

PROXIES = "\n".join(f"10.0.0.{i}:1080:u:p" for i in range(1, 10))


class ProxyUtilTest(unittest.TestCase):
    def test_100_lanes_9_proxies_gives_10_per_ip(self):
        proxies = proxy_util.parse_proxies(PROXIES)
        counts = Counter(proxy_util.label(proxy_util.lane_proxy(i, proxies)) for i in range(100))
        self.assertEqual(len(counts), 10)
        self.assertEqual(set(counts.values()), {10})
        self.assertIn("IP máy", counts)

    def test_bad_line_rejected_without_password(self):
        with self.assertRaises(ValueError) as ctx:
            proxy_util.parse_proxies("1.2.3.4:1080:u:secret\nkhong-hop-le")
        self.assertIn("dòng 2", str(ctx.exception))
        self.assertNotIn("secret", str(ctx.exception))

    def test_web_passes_proxy_file_only_when_checked(self):
        task = web.TASK_BY_ID["doiyen"]
        base = {"luong": "100", "proxies": PROXIES}
        self.assertNotIn("--proxy-file", web.build_args(task, base))
        with mock.patch.object(web, "items_text", return_value=""):
            args = web.build_args(task, base | {"use_proxy": True}, run_tag="test-proxy")
        path = web.ROOT / args[args.index("--proxy-file") + 1]
        try:
            self.assertEqual(len(proxy_util.parse_proxies(path.read_text(encoding="utf-8"))), 9)
        finally:
            path.unlink()
        with self.assertRaises(ValueError):
            web.build_args(task, base | {"use_proxy": True, "proxies": ""})


if __name__ == "__main__":
    unittest.main()
