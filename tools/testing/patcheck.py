#!/usr/bin/env python3
"""Check that Hex Casting pattern signatures can be drawn (no edge is used twice).

    python3 tools/testing/patcheck.py wddwaqawa aaqqadaqwqa

Before giving an action a new signature, also search every mod in the pack for the same string and
check the server log for Hex's "same signature" warning; Hex keeps only one action per shape.
"""
import sys

# Axial hex directions, in Hex Casting's order: NORTH_EAST, EAST, SOUTH_EAST, SOUTH_WEST, WEST, NORTH_WEST
DIRS = [(1, -1), (1, 0), (0, 1), (-1, 1), (-1, 0), (0, -1)]
TURN = {"w": 0, "e": 1, "d": 2, "s": 3, "a": -2, "q": -1}


def drawable(sig: str, start: int = 4) -> bool:
    pos, d, edges = (0, 0), start, set()

    def step(pos, d):
        nxt = (pos[0] + DIRS[d][0], pos[1] + DIRS[d][1])
        edge = frozenset([pos, nxt])
        if edge in edges:
            return None
        edges.add(edge)
        return nxt

    pos = step(pos, d)
    for c in sig:
        d = (d + TURN[c]) % 6
        pos = step(pos, d)
        if pos is None:
            return False
    return True


for s in sys.argv[1:]:
    print(s, "drawable" if drawable(s) else "REUSES AN EDGE")
