#!/usr/bin/env python3
"""Compile the recovered Java 8 sources and package the MIDlet."""
import argparse
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
from zipfile import ZIP_DEFLATED, ZipFile

ROOT = Path(__file__).resolve().parent
MANIFEST = "META-INF/MANIFEST.MF"


def files_in(directory):
    return sorted(path for path in directory.rglob("*") if path.is_file())


def build(output):
    output.mkdir(parents=True, exist_ok=True)
    tools = ROOT / "tools"
    resources = ROOT / "resources"
    classpath = os.pathsep.join(map(str, (
        tools / "cldcapi11.jar", tools / "midpapi20.jar",
    )))
    java = shutil.which("java")
    if java is None:
        raise SystemExit("Java is required to run the included Eclipse compiler.")

    with tempfile.TemporaryDirectory(prefix="auto50-", dir=output) as work:
        scratch = Path(work)
        classes = scratch / "classes"
        classes.mkdir()
        sources = sorted(ROOT.glob("src/**/*.java"))
        arguments = scratch / "sources.txt"
        arguments.write_text(
            "".join(f'"{path.as_posix()}"\n' for path in sources), encoding="utf-8",
        )
        subprocess.run([
            java, "-jar", str(tools / "ecj.jar"),
            "-source", "1.8", "-target", "1.8", "-encoding", "UTF-8",
            "-proc:none", "-nowarn", "-classpath", classpath, "-d", str(classes),
            f"@{arguments}",
        ], check=True)

        jar = scratch / "AUTO50_X1.jar"
        with ZipFile(jar, "w", ZIP_DEFLATED) as archive:
            archive.write(resources / MANIFEST, MANIFEST)
            names = {MANIFEST}
            for directory in (classes, resources):
                for path in files_in(directory):
                    name = path.relative_to(directory).as_posix()
                    if directory == resources and name == MANIFEST:
                        continue
                    if name in names:
                        raise RuntimeError(f"Duplicate JAR entry: {name}")
                    archive.write(path, name)
                    names.add(name)

        manifest = (resources / MANIFEST).read_text(encoding="utf-8")
        jad_lines = [
            line for line in manifest.splitlines() if line.startswith(
                ("MIDlet-", "MicroEdition-"),
            )
        ]
        jad_lines.extend((f"MIDlet-Jar-URL: {jar.name}", f"MIDlet-Jar-Size: {jar.stat().st_size}"))
        jad = scratch / "AUTO50_X1.jad"
        jad.write_bytes(("\r\n".join(jad_lines) + "\r\n").encode("utf-8"))
        os.replace(jar, output / jar.name)
        os.replace(jad, output / jad.name)
    print(output / "AUTO50_X1.jar")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, default=ROOT / "dist")
    build(parser.parse_args().output.resolve())
