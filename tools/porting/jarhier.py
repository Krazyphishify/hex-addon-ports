#!/usr/bin/env python3
"""Dump class -> [superclass, interfaces...] for net/minecraft classes in a jar (JSON)."""
import json, struct, sys, zipfile

def parse(b):
    n = struct.unpack('>H', b[8:10])[0]; i = 10; cp = [None] * n; k = 1
    while k < n:
        t = b[i]
        if t == 1:
            l = struct.unpack('>H', b[i+1:i+3])[0]; cp[k] = b[i+3:i+3+l].decode('utf-8', 'replace'); i += 3 + l
        elif t in (7, 8, 16, 19, 20):
            cp[k] = ('ref', struct.unpack('>H', b[i+1:i+3])[0]); i += 3
        elif t == 15: i += 4
        elif t in (3, 4, 9, 10, 11, 12, 17, 18): i += 5
        elif t in (5, 6): i += 9; k += 1
        else: raise ValueError(t)
        k += 1
    cname = lambda idx: cp[cp[idx][1]] if idx else None
    acc, this, sup, ic = struct.unpack('>HHHH', b[i:i+8]); i += 8
    ifs = [cname(struct.unpack('>H', b[i+2*j:i+2*j+2])[0]) for j in range(ic)]
    return cname(this), [cname(sup)] + ifs

out = {}
with zipfile.ZipFile(sys.argv[1]) as z:
    for n in z.namelist():
        if n.startswith('net/minecraft/') and n.endswith('.class'):
            c, s = parse(z.read(n)); out[c] = [x for x in s if x]
json.dump(out, open(sys.argv[2], 'w')); print(len(out), 'classes')
