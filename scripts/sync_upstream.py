#!/usr/bin/env python3
"""Check for, and merge, new commits from each mod's upstream repository.

    python3 scripts/sync_upstream.py status            # every mod: how many upstream commits are new
    python3 scripts/sync_upstream.py status hexical    # one mod, with the list of new commits
    python3 scripts/sync_upstream.py merge hexical     # git subtree pull upstream into mods/hexical

Each mods/<dir> folder was imported with `git subtree`, so it shares history with its upstream
repository and upstream commits can be merged in. "base" in mods.json is the last upstream commit
that has been merged; `merge` updates it.

Upstream is still Fabric 1.20.1 for every mod (except Hexcessible), so expect merge conflicts and
code that needs porting after a merge. See MAINTAINING.md, "Pulling in upstream changes".
"""
from __future__ import annotations

import argparse
import json
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MANIFEST = ROOT / "mods.json"


def git(*args: str, check: bool = True, capture: bool = True) -> str:
    result = subprocess.run(["git", *args], cwd=ROOT, text=True,
                            stdout=subprocess.PIPE if capture else None, stderr=None)
    if check and result.returncode != 0:
        sys.exit(f"error: git {' '.join(args)} failed")
    return (result.stdout or "").strip()


def fetch(mod: dict) -> str:
    """Fetch the mod's upstream branch and return the fetched commit."""
    remote = f"upstream-{mod['dir']}"
    if remote not in git("remote").split():
        git("remote", "add", "--no-tags", remote, mod["upstream"]["url"])
    git("fetch", "--quiet", "--no-tags", remote, mod["upstream"]["branch"])
    return git("rev-parse", "FETCH_HEAD")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="command", required=True)
    s = sub.add_parser("status", help="show new upstream commits")
    s.add_argument("mods", nargs="*")
    m = sub.add_parser("merge", help="merge upstream into mods/<dir> with git subtree pull")
    m.add_argument("mod")
    args = parser.parse_args()

    manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
    mods = {mod["dir"]: mod for mod in manifest["mods"]}

    if args.command == "status":
        names = args.mods or list(mods)
        for name in names:
            if name not in mods:
                sys.exit(f"error: unknown mod '{name}'")
            mod = mods[name]
            head = fetch(mod)
            base = mod["upstream"]["base"]
            count = git("rev-list", "--count", f"{base}..{head}")
            print(f"{name:18} {count:>4} new upstream commit(s)  ({mod['upstream']['url']} {mod['upstream']['branch']})")
            if args.mods and count != "0":
                print(git("log", "--oneline", "--no-decorate", f"{base}..{head}"))
        return

    mod = mods.get(args.mod) or sys.exit(f"error: unknown mod '{args.mod}'")
    if git("status", "--porcelain"):
        sys.exit("error: the working tree has uncommitted changes; commit or stash them first")
    head = fetch(mod)
    if head == mod["upstream"]["base"]:
        print("Already up to date.")
        return
    remote = f"upstream-{mod['dir']}"
    message = f"Merge upstream {mod['upstream']['url']} ({mod['upstream']['branch']} @ {head[:9]}) into mods/{mod['dir']}"
    result = subprocess.run(["git", "subtree", "pull", f"--prefix=mods/{mod['dir']}", remote,
                             mod["upstream"]["branch"], "-m", message], cwd=ROOT)
    if result.returncode != 0:
        print("\nThe merge stopped with conflicts. Resolve them, `git commit`, then set "
              f"mods.json -> {mod['dir']} -> upstream.base to {head} and commit that too.")
        sys.exit(1)
    mod["upstream"]["base"] = head
    MANIFEST.write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    print(f"\nMerged. mods.json now records base {head}. Review, build, test, then commit mods.json.")


if __name__ == "__main__":
    main()
