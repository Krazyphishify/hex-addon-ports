#!/usr/bin/env python3
"""Rewrite Yarn (Fabric) Minecraft names to Mojang official names in Kotlin/Java source.

Chains yarn mergedv2 tiny (official/intermediary/named) with Mojang's client mappings
for the same Minecraft version. Without type information this is a best-effort text
rewrite: classes are exact, members are only renamed when the Yarn name maps to exactly
one Mojang name across the whole game. Compile afterwards and fix the rest by hand.

usage: yarn2moj.py build <mappings.tiny> <mojmap.txt> <out.json>
       yarn2moj.py apply <map.json> <src dir> <hier.json> <library jars...> [--report report.txt]
"""
import json, re, sys
from collections import defaultdict
from pathlib import Path

PRIM = {'void': 'V', 'boolean': 'Z', 'byte': 'B', 'char': 'C', 'short': 'S',
        'int': 'I', 'long': 'J', 'float': 'F', 'double': 'D'}


def build(tiny, moj, out):
    # --- yarn: obf class -> yarn name; members keyed by (obf class, obf name, obf desc)
    y_cls, y_m, y_f = {}, {}, {}
    cur = None
    for line in open(tiny, encoding='utf-8'):
        p = line.rstrip('\n').split('\t')
        if p[0] == 'c':
            cur = p[1]; y_cls[cur] = p[3]
        elif len(p) > 1 and p[0] == '' and p[1] in ('m', 'f') and cur:
            kind, desc, obf, named = p[1], p[2], p[3], p[5]
            (y_m if kind == 'm' else y_f)[(cur, obf, desc if kind == 'm' else '')] = named
    # --- mojmap: moj class -> obf, members
    m_cls, m_members = {}, defaultdict(list)
    cur = None
    for line in open(moj, encoding='utf-8'):
        if line.startswith('#'):
            continue
        if not line.startswith(' '):
            mm = re.match(r'(\S+) -> (\S+):', line)
            if mm:
                cur = mm.group(1).replace('.', '/'); m_cls[cur] = mm.group(2).replace('.', '/')
            continue
        s = line.strip()
        mm = re.match(r'(?:\d+:\d+:)?(\S+) (\S+?)(\((.*)\))?(?::\d+:\d+)? -> (\S+)', s)
        if mm:
            m_members[cur].append((mm.group(1), mm.group(2), mm.group(4), mm.group(5)))
    moj2obf = m_cls
    obf2moj = {v: k for k, v in m_cls.items()}

    def tdesc(t):
        arr = ''
        while t.endswith('[]'):
            arr += '['; t = t[:-2]
        if t in PRIM:
            return arr + PRIM[t]
        i = t.replace('.', '/')
        return arr + 'L' + moj2obf.get(i, i) + ';'

    classes, methods, fields = {}, defaultdict(set), defaultdict(set)
    for obf, yn in y_cls.items():
        mn = obf2moj.get(obf)
        if mn:
            classes[yn] = mn
    for mcls, mems in m_members.items():
        obf = moj2obf[mcls]
        for ret, name, args, obfname in mems:
            if args is None:  # field
                yn = y_f.get((obf, obfname, ''))
                if yn and yn != name and not yn.startswith('field_'):
                    fields[yn].add((mcls, name))
            else:
                if name in ('<init>', '<clinit>'):
                    continue
                desc = '(' + ''.join(tdesc(a) for a in args.split(',') if a) + ')' + tdesc(ret)
                yn = y_m.get((obf, obfname, desc))
                if yn and yn != name and not yn.startswith('method_'):
                    methods[yn].add((mcls, name))
    json.dump({'classes': classes,
               'methods': {k: sorted(v) for k, v in methods.items()},
               'fields': {k: sorted(v) for k, v in fields.items()},
               'moj_method_names': sorted({n for mems in m_members.values() for _, n, a, _ in mems if a is not None}),
               'moj_field_names': sorted({n for mems in m_members.values() for _, n, a, _ in mems if a is None})},
              open(out, 'w'))
    print(f'classes {len(classes)}  methods {len(methods)}  fields {len(fields)}')


def dotted(internal):
    return internal.replace('/', '.').replace('$', '.')


def lib_names(jars):
    """Every UTF8 constant in non-Minecraft classes of the given jars (method/field names live there)."""
    import struct, zipfile
    names = set()
    for j in jars:
        with zipfile.ZipFile(j) as z:
            for n in z.namelist():
                if not n.endswith('.class') or n.startswith('net/minecraft/'):
                    continue
                b = z.read(n); cnt = struct.unpack('>H', b[8:10])[0]; i = 10; k = 1
                while k < cnt:
                    t = b[i]
                    if t == 1:
                        l = struct.unpack('>H', b[i+1:i+3])[0]; names.add(b[i+3:i+3+l].decode('utf-8', 'replace')); i += 3 + l
                    elif t in (7, 8, 16, 19, 20): i += 3
                    elif t == 15: i += 4
                    elif t in (3, 4, 9, 10, 11, 12, 17, 18): i += 5
                    elif t in (5, 6): i += 9; k += 1
                    else: break
                    k += 1
    return names


def apply(mapfile, src, hierfile, libjars, report=None):
    d = json.load(open(mapfile))
    hier = json.load(open(hierfile))
    cls = {dotted(k): dotted(v) for k, v in d['classes'].items()}
    skip = lib_names(libjars)
    # names the mod declares itself (functions, properties, extension members) are never Minecraft's
    for f in Path(src).rglob('*'):
        if f.suffix in ('.kt', '.java'):
            t = f.read_text(encoding='utf-8')
            skip.update(re.findall(r'\bfun\s+(?:<[^>]*>\s*)?(?:[\w.<>?, ]+\.)?(\w+)\s*\(', t))
            skip.update(re.findall(r'\b(?:val|var)\s+(?:[\w.<>?, ]+\.)?(\w+)\b', t))
    mmeth = defaultdict(list); mfld = defaultdict(list)   # owner -> moj names (for closure ambiguity)
    for k, v in d['methods'].items():
        for o, n in v: mmeth[o].append(n)
    for k, v in d['fields'].items():
        for o, n in v: mfld[o].append(n)
    log, skipped = [], defaultdict(int)
    for path in sorted(Path(src).rglob('*')):
        if path.suffix not in ('.kt', '.java'):
            continue
        text = orig = path.read_text(encoding='utf-8')
        is_kt = path.suffix == '.kt'
        # 1) classes
        simple = {}
        for fq in sorted(set(re.findall(r'net\.minecraft(?:\.\w+)+', text)), key=len, reverse=True):
            parts = fq.split('.')
            for n in range(len(parts), 2, -1):
                head = '.'.join(parts[:n])
                if head in cls:
                    new = cls[head] + ('.' + '.'.join(parts[n:]) if n < len(parts) else '')
                    text = re.sub(r'(?<![\w.])' + re.escape(fq) + r'(?!\w)', new, text)
                    ys, ms = head.split('.')[-1], cls[head].split('.')[-1]
                    if n == len(parts) and ys != ms and re.search(r'^import ' + re.escape(fq) + r'\s*;?\s*$', orig, re.M):
                        simple[ys] = ms
                    break
        for ys, ms in simple.items():
            text = re.sub(r'(?<![\w.$"])' + re.escape(ys) + r'(?!\w)', ms, text)
        seen, lines = set(), []
        for ln in text.split('\n'):
            if ln.startswith('import '):
                if ln in seen: continue
                seen.add(ln)
            lines.append(ln)
        text = '\n'.join(lines)
        # 2) closure of Minecraft classes this file uses (imports + supertypes)
        used = {m.replace('.', '/') for m in re.findall(r'^import (net\.minecraft[\w.]+)', text, re.M)}
        # inner classes: import a.b.Outer.Inner -> a/b/Outer$Inner
        fixed = set()
        for u in used:
            p = u.split('/')
            for i in range(len(p), 0, -1):
                cand = '/'.join(p[:i]) + ('$' + '$'.join(p[i:]) if i < len(p) else '')
                if cand in hier: fixed.add(cand); break
        todo, closure = list(fixed), set()
        while todo:
            c = todo.pop()
            if c in closure: continue
            closure.add(c); todo.extend(hier.get(c, []))
        def pick(table, yname, local_names):
            if yname in skip:
                skipped[yname] += 1; return None
            cands = {n for o, n in table.get(yname, []) if o in closure}
            if len(cands) != 1: return None
            n = cands.pop()
            # yarn name is itself a real Mojang member on a class in use: ambiguous
            if yname in local_names: return None
            return n
        loc_m = {n for o in closure for n in mmeth.get(o, [])}
        all_moj = set(d.get('moj_method_names', []))
        loc_f = {n for o in closure for n in mfld.get(o, [])}
        um = lambda y: pick(d['methods'], y, loc_m)
        uf = lambda y: pick(d['fields'], y, loc_f)
        out = []
        for ln in text.split('\n'):
            out.append(ln if re.match(r'\s*(import|package)\s', ln) else members(ln, um, uf, is_kt, lambda n: n in all_moj))
        text = '\n'.join(out)
        if is_kt:  # Mojang names that are Kotlin keywords need backticks (isOf -> is)
            text = re.sub(r'\.(is|in|as|object|fun|when|val|var)\(', lambda m: '.`' + m.group(1) + '`(', text)
        if text != orig:
            path.write_text(text, encoding='utf-8'); log.append(str(path))
    if report:
        Path(report).write_text('\n'.join(log) + '\n\nleft alone (also used by libraries):\n' +
                                '\n'.join(f'{k} x{v}' for k, v in sorted(skipped.items(), key=lambda x: -x[1])))
    print(f'rewrote {len(log)} files; {len(skipped)} names left alone because libraries use them')


def members(text, uniq_m, uniq_f, is_kt, moj_has=lambda n: False):
    # methods: .name( and ::name
    text = re.sub(r'(\.|::)(\w+)(\s*\()', lambda m: m.group(1) + (uniq_m(m.group(2)) or m.group(2)) + m.group(3), text)
    text = re.sub(r'(::)(\w+)(\b)', lambda m: m.group(1) + (uniq_m(m.group(2)) or m.group(2)) + m.group(3), text)
    if is_kt:
        # Kotlin property syntax for a yarn getter: .world -> (getWorld -> level) -> .level()
        def ksub(m):
            prop = m.group(2)
            if re.match(r'is[A-Z]', prop) and uniq_m(prop):
                mn = uniq_m(prop)
                return m.group(1) + (mn if re.match(r'is[A-Z]', mn) else mn + '()') + m.group(3)
            for pre in ('get', 'is'):
                yg = pre + prop[0].upper() + prop[1:]
                if moj_has(yg):   # e.g. .owner is getOwner() on both sides: leave it
                    return m.group(0)
                if uniq_m(yg):
                    mn = uniq_m(yg)
                    mg = re.match(r'(get|is)([A-Z]\w*)$', mn)
                    if mg and mg.group(1) == 'get':
                        return m.group(1) + mg.group(2)[0].lower() + mg.group(2)[1:] + m.group(3)
                    if mg and mg.group(1) == 'is':
                        return m.group(1) + mn + m.group(3)
                    return m.group(1) + mn + '()' + m.group(3)
            return m.group(0)
        text = re.sub(r'(\.)([a-z]\w*)(\b(?!\s*[\(=]))', ksub, text)
    # fields: .name not followed by (
    text = re.sub(r'(\.)(\w+)(\b(?!\s*\())', lambda m: m.group(1) + (uniq_f(m.group(2)) or m.group(2)) + m.group(3), text)
    return text


if __name__ == '__main__':
    if sys.argv[1] == 'build':
        build(*sys.argv[2:5])
    else:
        a = sys.argv[2:]
        rep = None
        if '--report' in a:
            i = a.index('--report'); rep = a[i+1]; del a[i:i+2]
        apply(a[0], a[1], a[2], a[3:], rep)
