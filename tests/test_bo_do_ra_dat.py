import tempfile
import threading
import unittest
from pathlib import Path
from unittest import mock

import bo_do_ra_dat as bodo
from tools_web import app as web


def make_args(**extra):
    args = bodo.build_parser().parse_args([])
    args.character_delay = 0
    for key, value in extra.items():
        setattr(args, key, value)
    return args


class CharactersTest(unittest.TestCase):
    def run_account(self, max_characters, results=None):
        visited = []

        def fake_login(client, *_args, **_kwargs):
            client.characters = ["a", "b", "c"]
            return True

        def fake_character(_client, _username, name, *_args):
            visited.append(name)
            return (results or {}).get(name) or bodo.DropResult(
                processed=True, characters=1, matched=2, dropped=2,
                permanent_dropped={7: ("Đá", 1, 5)})

        with mock.patch.object(bodo.DropItemClient, "login", fake_login), \
                mock.patch.object(bodo, "process_character", fake_character):
            return visited, bodo.process_account("u", "p", make_args(max_characters=max_characters), set())

    def test_default_is_first_character_only(self):
        self.assertEqual(bodo.build_parser().parse_args([]).max_characters, 1)
        self.assertEqual(self.run_account(1)[0], ["a"])

    def test_limit_all_and_totals(self):
        self.assertEqual(self.run_account(2)[0], ["a", "b"])
        visited, total = self.run_account(0)
        self.assertEqual(visited, ["a", "b", "c"])
        self.assertEqual((total.characters, total.dropped), (3, 6))
        self.assertEqual(total.permanent_dropped, {7: ("Đá", 3, 15)})

    def test_failed_character_does_not_block_the_next(self):
        visited, total = self.run_account(0, {"a": bodo.DropResult(failed=1)})
        self.assertEqual(visited, ["a", "b", "c"])
        self.assertEqual((total.processed, total.characters, total.failed), (True, 2, 1))

    def test_login_failure_stops_after_one_try(self):
        with mock.patch.object(bodo.DropItemClient, "login", return_value=False) as login:
            total = bodo.process_account("u", "p", make_args(max_characters=0), set())
        self.assertEqual((login.call_count, total.failed, total.processed), (1, 1, False))


class DropListTest(unittest.TestCase):
    def drop(self, **extra):
        item = bodo._INVENTORY_MODULE.BagItem
        rows = [(0, 5, False, True), (1, 818, False, True), (2, 818, False, False), (3, 9, False, False), (4, 5, True, False)]
        bag = [item(index=i, template_id=t, name="x", quantity=1, is_lock=lock, upgrade=0, is_expires=exp)
               for i, t, lock, exp in rows]
        client = mock.Mock(bag=bag)
        client.map_state.map_id, client.map_state.zone_id = 69, 22
        client.throw_item.return_value = True
        bodo.drop_unlocked_items(client, "u", "c", {818}, make_args(drop_delay=0, **extra))
        return sorted(call.args[0] for call in client.throw_item.call_args_list)

    def test_default_keeps_expiring_permanent_items(self):
        self.assertEqual(self.drop(), [0, 2, 3])

    def test_list_drops_only_listed_ids_without_expiry_check(self):
        self.assertEqual(self.drop(drop_item_ids={5, 818}), [0, 1, 2])  # khóa (4) và ngoài danh sách (3) giữ lại

    def test_shipped_file_has_ids_1_to_2000(self):
        ids = bodo._INVENTORY_MODULE.read_item_ids(bodo.ROOT_DIR / "item_bo_dat.txt")
        self.assertEqual(set(ids), set(range(1, 2001)))


class ProxyTest(unittest.TestCase):
    def test_each_worker_connects_through_its_own_ip(self):
        seen, barrier = [], threading.Barrier(3, timeout=10)

        def fake_account(*_args):
            barrier.wait()  # giữ đủ 3 luồng cùng chạy
            seen.append(bodo.proxy_util.label(bodo._WORKER.proxy))
            return bodo.DropResult(processed=True)

        with tempfile.TemporaryDirectory() as tmp:
            (Path(tmp) / "p.txt").write_text("10.0.0.1:1080:u:p\n10.0.0.2:1080:u:p\n", encoding="utf-8")
            (Path(tmp) / "a.csv").write_text("username,password\na,1\nb,1\nc,1\n", encoding="utf-8")
            with mock.patch.object(bodo, "process_account", fake_account):
                code = bodo.main([f"{tmp}/a.csv", "--luong", "3", "--proxy-file", f"{tmp}/p.txt"])
        self.assertEqual(code, 0)
        self.assertEqual(sorted(seen), ["10.0.0.1:1080", "10.0.0.2:1080", "IP máy"])

    def test_connect_uses_proxy_and_never_falls_back_to_machine_ip(self):
        proxy = ("10.0.0.1", 1080, "u", "secret")
        client = bodo.DropItemClient("game", 1)
        with mock.patch.object(bodo._WORKER, "proxy", proxy, create=True), \
                mock.patch.object(bodo.proxy_util, "open_socket", side_effect=OSError("hỏng")) as opened, \
                mock.patch("socket.socket") as direct:
            self.assertFalse(client.connect())
        self.assertEqual(opened.call_args.args, ("game", 1, proxy))
        direct.assert_not_called()

    def test_bad_proxy_file_rejected(self):
        with tempfile.TemporaryDirectory() as tmp:
            (Path(tmp) / "p.txt").write_text("sai\n", encoding="utf-8")
            (Path(tmp) / "a.csv").write_text("username,password\na,1\n", encoding="utf-8")
            self.assertEqual(bodo.main([f"{tmp}/a.csv", "--proxy-file", f"{tmp}/p.txt"]), 2)


class WebTest(unittest.TestCase):
    def test_drop_list_only_passed_when_checked(self):
        task = web.TASK_BY_ID["bodo"]
        source = {f["name"]: web.items_text(f) for f in task["fields"] if f["kind"] == "items"}
        self.assertEqual(web.build_args(task, source), [])
        self.assertEqual(web.build_args(task, source | {"use_drop_items": True}),
                         ["--drop-items-file", "item_bo_dat.txt"])
        with self.assertRaises(ValueError):
            web.build_args(task, source | {"use_drop_items": True, "drop_items": ""})

    def test_web_passes_characters_and_proxy(self):
        task = web.TASK_BY_ID["bodo"]
        field = next(f for f in task["fields"] if f["name"] == "max_characters")
        self.assertEqual(field["default"], "1")
        with mock.patch.object(web, "items_text", return_value="1.2.3.4:1080:u:p"):
            values = {"max_characters": "0", "proxies": "1.2.3.4:1080:u:p", "permanent_items": "1 2 3 4 1080"}
            self.assertEqual(web.build_args(task, values), ["--max-characters", "0"])
            args = web.build_args(task, values | {"use_proxy": True})
        self.assertEqual(args[-2:], ["--proxy-file", "proxy-tk.txt"])
        with self.assertRaises(ValueError):
            web.build_args(task, {"max_characters": "9"})


if __name__ == "__main__":
    unittest.main()
