#!/usr/bin/env python3
"""Build the mods in this repository, in dependency order.

    python3 scripts/build.py                 # build every mod
    python3 scripts/build.py hexical         # build hexical and the mods it needs (moreiotas, hexpose)
    python3 scripts/build.py hexical --only  # build just hexical, reusing jars already in dist/
    python3 scripts/build.py --list          # show the build order and exit

For each mod this script:
  1. checks the vendored jars in deps/ against deps/SHA256SUMS,
  2. recreates mods/<dir>/libs/ with exactly the jars listed in that mod's "needs" (mods.json),
  3. runs the mod's own Gradle wrapper (`gradlew build -x test`),
  4. copies the finished jar into dist/ and records it in dist/index.json.

Only the Python standard library is used, so it runs anywhere Python 3.8+ and Java 21 are installed.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import shutil
import stat
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DIST = ROOT / "dist"
INDEX = DIST / "index.json"
SKIP_SUFFIXES = ("-sources.jar", "-javadoc.jar", "-dev.jar", "-slim.jar")


def fail(message: str) -> "NoReturn":  # type: ignore[name-defined]
    print(f"error: {message}", file=sys.stderr)
    sys.exit(1)


def load_manifest() -> dict:
    with open(ROOT / "mods.json", encoding="utf-8") as fh:
        return json.load(fh)


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with open(path, "rb") as fh:
        for chunk in iter(lambda: fh.read(1 << 20), b""):
            digest.update(chunk)
    return digest.hexdigest()


def verify_deps(manifest: dict) -> None:
    sums_file = ROOT / "deps" / "SHA256SUMS"
    expected = {}
    for line in sums_file.read_text(encoding="utf-8").splitlines():
        if line.strip():
            digest, name = line.split(maxsplit=1)
            expected[name.lstrip("*")] = digest
    for key, rel in manifest["deps"].items():
        path = ROOT / rel
        if not path.is_file():
            fail(f"dependency '{key}' is missing: {rel}")
        want = expected.get(path.name)
        if want is None:
            fail(f"{path.name} is not listed in deps/SHA256SUMS")
        if sha256(path) != want:
            fail(f"checksum mismatch for {rel}; the file is corrupt or was replaced without updating SHA256SUMS")


def build_order(manifest: dict, targets: list[str], with_deps: bool) -> list[dict]:
    mods = {m["dir"]: m for m in manifest["mods"]}
    deps = set(manifest["deps"])
    for m in mods.values():
        for need in m["needs"]:
            if need not in mods and need not in deps:
                fail(f"mods.json: '{m['dir']}' needs unknown '{need}'")
    for t in targets:
        if t not in mods:
            fail(f"unknown mod '{t}'. Known: {', '.join(mods)}")

    order: list[str] = []
    state: dict[str, str] = {}

    def visit(name: str) -> None:
        if state.get(name) == "done":
            return
        if state.get(name) == "visiting":
            fail(f"dependency cycle involving '{name}'")
        state[name] = "visiting"
        for need in mods[name]["needs"]:
            if need in mods:
                visit(need)
        state[name] = "done"
        order.append(name)

    for name in (targets or list(mods)):
        visit(name)
    if not with_deps and targets:
        order = [n for n in order if n in targets]
    return [mods[n] for n in order]


def read_index() -> dict:
    if INDEX.is_file():
        return json.loads(INDEX.read_text(encoding="utf-8"))
    return {}


def write_index(index: dict) -> None:
    DIST.mkdir(exist_ok=True)
    INDEX.write_text(json.dumps(index, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    lines = [f"{sha256(DIST / jar)}  {jar}" for jar in sorted(index.values()) if (DIST / jar).is_file()]
    (DIST / "SHA256SUMS").write_text("\n".join(lines) + "\n", encoding="utf-8")


def stage_libs(mod: dict, manifest: dict, index: dict) -> None:
    libs = ROOT / "mods" / mod["dir"] / "libs"
    if libs.exists():
        shutil.rmtree(libs)
    libs.mkdir()
    for need in mod["needs"]:
        if need in manifest["deps"]:
            src = ROOT / manifest["deps"][need]
        else:
            jar = index.get(need)
            if not jar or not (DIST / jar).is_file():
                fail(f"'{mod['dir']}' needs '{need}', but dist/ has no jar for it. Build without --only.")
            src = DIST / jar
        shutil.copy2(src, libs / src.name)


def gradle(mod_dir: Path, extra: list[str]) -> None:
    if os.name == "nt":
        cmd = [str(mod_dir / "gradlew.bat")]
    else:
        wrapper = mod_dir / "gradlew"
        wrapper.chmod(wrapper.stat().st_mode | stat.S_IXUSR | stat.S_IXGRP | stat.S_IXOTH)
        cmd = [str(wrapper)]
    cmd += ["build", "-x", "test", "--console=plain", *extra]
    print(f"$ cd mods/{mod_dir.name} && {Path(cmd[0]).name} {' '.join(cmd[1:])}", flush=True)
    result = subprocess.run(cmd, cwd=mod_dir)
    if result.returncode != 0:
        fail(f"Gradle build failed for {mod_dir.name} (exit code {result.returncode})")


def output_jar(mod_dir: Path) -> Path:
    jars = [p for p in (mod_dir / "build" / "libs").glob("*.jar") if not p.name.endswith(SKIP_SUFFIXES)]
    if len(jars) != 1:
        fail(f"expected exactly one jar in mods/{mod_dir.name}/build/libs, found: {[p.name for p in jars]}")
    return jars[0]


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("mods", nargs="*", help="mod folders to build (default: all)")
    parser.add_argument("--only", action="store_true", help="don't rebuild the mods these depend on; reuse dist/")
    parser.add_argument("--list", action="store_true", help="print the build order and exit")
    parser.add_argument("--gradle-arg", action="append", default=[], help="extra argument for Gradle (repeatable)")
    args = parser.parse_args()

    manifest = load_manifest()
    order = build_order(manifest, args.mods, with_deps=not args.only)
    if args.list:
        for m in order:
            print(f"{m['dir']:18} needs: {', '.join(m['needs'])}")
        return

    verify_deps(manifest)
    index = read_index()
    built = []
    for mod in order:
        mod_dir = ROOT / "mods" / mod["dir"]
        print(f"\n=== {mod['dir']} ===", flush=True)
        stage_libs(mod, manifest, index)
        shutil.rmtree(mod_dir / "build" / "libs", ignore_errors=True)
        gradle(mod_dir, args.gradle_arg)
        jar = output_jar(mod_dir)
        DIST.mkdir(exist_ok=True)
        old = index.get(mod["dir"])
        if old and old != jar.name and (DIST / old).exists():
            (DIST / old).unlink()
        shutil.copy2(jar, DIST / jar.name)
        index[mod["dir"]] = jar.name
        write_index(index)
        built.append((mod["dir"], jar.name))

    print("\nBuilt:")
    for name, jar in built:
        print(f"  {name:18} dist/{jar}")


if __name__ == "__main__":
    main()
