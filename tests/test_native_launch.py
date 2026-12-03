import os
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import native_launch  # noqa: E402

JAVA_CMD = ["java", "-Xmx36m", "-XX:+UseSerialGC", "-Dnso.a=1", "-cp", "x", "OptimizedMain"]


class NativeLaunchTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.build = Path(self.tmp.name)
        (self.build / "native").mkdir()
        (self.build / "native" / "nso-x.exe").touch()

    def tearDown(self):
        self.tmp.cleanup()

    def test_uses_binary_and_strips_xx(self):
        with mock.patch.dict(os.environ, {}, clear=True):
            cmd = native_launch.launch_command(self.build, "x", JAVA_CMD)
        self.assertTrue(cmd[0].endswith("nso-x.exe"))
        self.assertEqual(cmd[1:], ["-Xmx36m", "-Dnso.a=1", "-cp", "x", "OptimizedMain"])

    def test_falls_back_to_java(self):
        with mock.patch.dict(os.environ, {}, clear=True):
            self.assertEqual(native_launch.launch_command(self.build, "missing", JAVA_CMD), JAVA_CMD)
        for env in ({"NSO_NATIVE": "0"}, {"JAVA_BIN": "java"}):
            with mock.patch.dict(os.environ, env, clear=True):
                self.assertEqual(native_launch.launch_command(self.build, "x", JAVA_CMD), JAVA_CMD)


if __name__ == "__main__":
    unittest.main()
