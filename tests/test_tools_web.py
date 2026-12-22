import csv
import tempfile
import unittest
from pathlib import Path
from unittest import mock

from tools_web import app as web


class ToolsWebTest(unittest.TestCase):
    def test_build_args_positional_flags_and_options(self):
        args = web.build_args(web.TASK_BY_ID["doiyen"], {
            "csv_file": "account.csv", "luong": "5", "exp_mode": "--bo-qua-exp",
            "vithu_mode": "--bo-qua-vi-thu", "max_accounts": "", "dry_run": True})
        self.assertEqual(args, ["account.csv", "--luong", "5", "--bo-qua-exp", "--bo-qua-vi-thu", "--dry-run"])

    def test_build_args_rejects_bad_values(self):
        task = web.TASK_BY_ID["doiyen"]
        with self.assertRaises(ValueError):
            web.build_args(task, {"luong": ""})  # bắt buộc
        with self.assertRaises(ValueError):
            web.build_args(task, {"luong": "abc"})
        with self.assertRaises(ValueError):
            web.build_args(task, {"luong": "1", "csv_file": "../../etc/passwd"})

    def test_gen_accounts_two_styles(self):
        with tempfile.TemporaryDirectory() as tmp, mock.patch.object(web, "ROOT", Path(tmp).resolve()):
            base = {"start": "7", "end": "9", "password": "pw", "output": "a.csv"}
            web.gen_accounts(base | {"prefix": "luonghihi", "style": "pad", "width": "3"})
            rows = list(csv.reader((Path(tmp) / "a.csv").open()))
            self.assertEqual(rows[0], ["username", "password"])
            self.assertEqual([r[0] for r in rows[1:]], ["luonghihi007", "luonghihi008", "luonghihi009"])
            web.gen_accounts(base | {"prefix": "namtp", "style": "plain", "width": "3"})
            rows = list(csv.reader((Path(tmp) / "a.csv").open()))
            self.assertEqual([r[0] for r in rows[1:]], ["namtp7", "namtp8", "namtp9"])

    def test_csv_roundtrip_and_only_editable_file_can_be_saved(self):
        with tempfile.TemporaryDirectory() as tmp, mock.patch.object(web, "ROOT", Path(tmp).resolve()):
            name = "account-gd-nhan.csv"
            (Path(tmp) / name).write_text("username,password,ingame,idmap,khu\na,1,x,1,20\n", encoding="utf-8")
            header = ["username", "password", "ingame", "idmap", "khu"]
            self.assertEqual(web.put_csv(name, {"header": header, "rows": [["b", "2", " y ", "1", "21"], ["", "", "", "", ""]]}), {"ok": True, "rows": 1})
            data = web.get_csv(name)
            self.assertEqual(data["rows"], [["b", "2", "y", "1", "21"]])  # dòng trống bị bỏ, ô được strip
            self.assertTrue(data["editable"])
            self.assertEqual(web.put_csv("account.csv", {"header": header, "rows": []}).status_code, 400)
            self.assertEqual(web.put_csv(name, {"header": header, "rows": [["thiếu cột"]]}).status_code, 400)

    def test_every_script_option_is_on_web(self):
        import importlib
        skip = {"--host", "--port", "--nhan-exp", "--nhan-vi-thu", "-h"}  # server chọn trên web; --nhan-exp/--nhan-vi-thu là lựa chọn mặc định
        for task in web.TASKS:
            mod = importlib.import_module(task.get("script", "x.py")[:-3]) if task.get("script") else None
            if not hasattr(mod, "build_parser"):
                continue
            on_web = {f["arg"] for f in task["fields"]} | {c[0] for f in task["fields"] for c in (f["choices"] or [])}
            for action in mod.build_parser()._actions:
                if action.option_strings and not (set(action.option_strings) & (on_web | skip)):
                    self.fail(f"{task['script']}: thiếu {action.option_strings[0]} trên web")

    def test_defaults_come_from_each_script(self):
        def default(task, arg):
            return next(f["default"] for f in web.TASK_BY_ID[task]["fields"] if f["arg"] == arg)
        self.assertEqual(default("hoatdong", "--login-delay"), "11000")
        self.assertEqual(default("doiyen", "--login-delay"), "3000")
        self.assertEqual(default("open_bodo", "--max-accounts"), "0")
        self.assertEqual(default("bodo", "--map-id"), "69")

    def test_time_fields_are_ms_on_web_and_seconds_for_scripts(self):
        task = web.TASK_BY_ID["tao_nv"]
        self.assertEqual(web.build_args(task, {"delay": "300", "create_delay": "1500"}),
                         ["--delay", "0.3", "--create-delay", "1.5"])
        self.assertEqual(web.build_args(task, {"delay": "0", "create_delay": "11000"}),
                         ["--delay", "0", "--create-delay", "11"])
        with self.assertRaises(ValueError):
            web.build_args(task, {"delay": "-1"})
        for t in web.TASKS:
            for f in t["fields"]:
                self.assertNotIn("giây", f["label"])
                self.assertNotEqual(f["kind"], "float")

    def test_job_files_only_lists_logs_written_during_job(self):
        with tempfile.TemporaryDirectory() as tmp, mock.patch.object(web, "ROOT", Path(tmp).resolve()):
            d = Path(tmp) / "log" / "x"
            d.mkdir(parents=True)
            for n in ("luong10.log", "luong2.log", "main.log"):
                (d / n).write_text("a")
            old = d / "luong1.log"
            old.write_text("cu")
            import os
            os.utime(old, (0, 0))
            patterns = web.log_patterns({"logs": ["{log_dir}/*.log", "{log_file}"], "fields": [
                {"name": "log_dir", "default": "log/x"}, {"name": "log_file", "default": ""}]}, {})
            self.assertEqual(patterns, ["log/x/*.log"])
            files = web.job_files({"patterns": patterns, "started": web.time.time()})
            self.assertEqual(files, ["log/x/main.log", "log/x/luong2.log", "log/x/luong10.log"])

    def test_items_list_only_passed_when_changed_and_source_file_untouched(self):
        with tempfile.TemporaryDirectory() as tmp, mock.patch.object(web, "ROOT", Path(tmp).resolve()), \
                mock.patch.object(web, "LOG_DIR", Path(tmp).resolve() / "log"):
            (Path(tmp) / "item_open.txt").write_text("1066;1067", encoding="utf-8")
            task = {"fields": [web.F("open_items", "Mở", "items", "--open-items-file") | {"file": "item_open.txt"}]}
            self.assertEqual(web.build_args(task, {"open_items": "1067\n1066"}, "t"), [])
            args = web.build_args(task, {"open_items": "1066, 999"}, "t")
            self.assertEqual(args, ["--open-items-file", "log/t-open_items.txt"])
            self.assertEqual((Path(tmp) / args[1]).read_text(), "999;1066")
            self.assertEqual((Path(tmp) / "item_open.txt").read_text(), "1066;1067")
            with self.assertRaises(ValueError):
                web.build_args(task, {"open_items": "1066; rm -rf"}, "t")


if __name__ == "__main__":
    unittest.main()
