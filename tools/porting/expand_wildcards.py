#!/usr/bin/env python3
"""Expand yarn wildcard imports (import net.minecraft.block.*) into explicit Mojang imports, renaming the
simple class names used in the file. Usage: expand_wildcards.py <yarn2moj.json> <src dir>"""
import json, re, sys
from pathlib import Path
m = json.load(open(sys.argv[1]))['classes']
bypkg = {}
for y, mo in m.items():
    if '$' in y: continue
    pkg, name = y.rsplit('/', 1)
    bypkg.setdefault(pkg.replace('/', '.'), {})[name] = mo.replace('/', '.').replace('$', '.')
for f in list(Path(sys.argv[2]).rglob('*.kt')) + list(Path(sys.argv[2]).rglob('*.java')):
    s = f.read_text()
    wild = re.findall(r'^import (net\.minecraft\.[a-z0-9_.]+)\.\*;?$', s, re.M)
    if not wild: continue
    java = f.suffix == '.java'
    body = re.sub(r'^import .*$', '', s, flags=re.M)
    new_imports = []
    renames = {}
    for pkg in wild:
        classes = bypkg.get(pkg, {})
        for yname, mo in classes.items():
            if re.search(r'\b%s\b' % re.escape(yname), body):
                new_imports.append('import %s%s' % (mo, ';' if java else ''))
                mname = mo.rsplit('.', 1)[1]
                if mname != yname: renames[yname] = mname
        s = re.sub(r'^import %s\.\*;?\n' % re.escape(pkg), '', s, flags=re.M)
    # rename simple names outside import lines
    lines = s.split('\n')
    for i, l in enumerate(lines):
        if l.startswith('import ') or l.startswith('package '): continue
        for y, mo in renames.items():
            l = re.sub(r'(?<![\w.])%s\b' % re.escape(y), mo, l)
        lines[i] = l
    s = '\n'.join(lines)
    # insert imports after package line
    idx = s.index('\n', s.index('package ')) + 1
    s = s[:idx] + '\n' + '\n'.join(sorted(set(new_imports))) + s[idx:]
    f.write_text(s)
    print(f, len(new_imports), renames)
