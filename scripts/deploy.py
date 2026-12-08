#!/usr/bin/env python3
"""Copy built jars from dist/ into a Minecraft mods folder and verify the copies.

    python3 scripts/deploy.py "C:/Users/<you>/AppData/Roaming/PrismLauncher/instances/<instance>/minecraft/mods"
    python3 scripts/deploy.py ~/servers/test/mods hexical hexdebug   # only some mods
    python3 scripts/deploy.py <mods folder> --dry-run

Run scripts/build.py first. Each jar is copied (overwriting a file of the same name) and its
SHA-256 is compared with dist/SHA256SUMS. The script never deletes anything: if the target folder
holds another file with the same mod ID (e.g. an older version), it prints a warning so you can
remove it yourself.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import shutil
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DIST = ROOT / "dist"
MOD_ID = re.compile(r'^\s*modId\s*=\s*"([^"]+)"', re.MULTILINE)


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with open(path, "rb") as fh:
        for chunk in iter(lambda: fh.read(1 << 20), b""):
            digest.update(chunk)
    return digest.hexdigest()


def mod_ids(jar: Path) -> set[str]:
    """Mod IDs declared in a jar's neoforge.mods.toml (empty set if it has none or can't be read)."""
    try:
        with zipfile.ZipFile(jar) as zf:
            for name in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml"):
                if name in zf.namelist():
                    return set(MOD_ID.findall(zf.read(name).decode("utf-8", "replace")))
    except (zipfile.BadZipFile, OSError):
        pass
    return set()


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("target", type=Path, help="the mods folder to copy into")
    parser.add_argument("mods", nargs="*", help="mod folders to deploy (default: everything in dist/)")
    parser.add_argument("--dry-run", action="store_true", help="show what would be copied, change nothing")
    args = parser.parse_args()

    index_file = DIST / "index.json"
    if not index_file.is_file():
        sys.exit("error: dist/index.json not found. Run scripts/build.py first.")
    index = json.loads(index_file.read_text(encoding="utf-8"))
    sums = dict(reversed(line.split(maxsplit=1)) for line in (DIST / "SHA256SUMS").read_text().splitlines() if line.strip())

    target = args.target.expanduser()
    if not target.is_dir():
        sys.exit(f"error: {target} is not a folder")
    names = args.mods or sorted(index)
    unknown = [n for n in names if n not in index]
    if unknown:
        sys.exit(f"error: not in dist/: {', '.join(unknown)}")

    ok = True
    for name in names:
        jar = DIST / index[name]
        dest = target / jar.name
        ids = mod_ids(jar)
        others = [p.name for p in target.glob("*.jar") if p.name != jar.name and ids & mod_ids(p)]
        if args.dry_run:
            print(f"would copy {jar.name}")
        else:
            shutil.copy2(jar, dest)
            good = sha256(dest) == sums.get(jar.name)
            ok &= good
            print(f"{'ok      ' if good else 'MISMATCH'} {jar.name}")
        for other in others:
            print(f"  warning: {other} has the same mod ID; remove it if it is an older copy")
    if not ok:
        sys.exit("error: at least one copy does not match dist/SHA256SUMS")


if __name__ == "__main__":
    main()
