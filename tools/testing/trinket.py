#!/usr/bin/env python3
"""Print a /item command that gives a player a fully charged Hex Casting trinket holding the given patterns.

    python3 tools/testing/trinket.py 0 "qaq:NORTH_EAST aa de:NORTH_EAST"            # hotbar slot 0, player Dev
    python3 tools/testing/trinket.py 3 "aawe:SOUTH_WEST de:NORTH_EAST" --player Steve

Each pattern is SIGNATURE[:START_DIRECTION]; the direction defaults to EAST. Paste the output into the
server console (or send it to the console's stdin) and have the player use the trinket. Useful for
testing patterns without drawing them by hand.
"""
import argparse

parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
parser.add_argument("slot", type=int, help="hotbar slot, 0-8")
parser.add_argument("patterns", help='space-separated SIGNATURE[:DIRECTION] list')
parser.add_argument("--player", default="Dev", help="player name (default: Dev, the dev-client name)")
args = parser.parse_args()

pats = []
for tok in args.patterns.split():
    sig, _, direction = tok.partition(":")
    pats.append('{type:"hexcasting:pattern",value:{orientation:"%s",signature:"%s"}}' % (direction or "EAST", sig))
print("item replace entity %s hotbar.%d with hexcasting:trinket[hexcasting:patterns=[%s],"
      "hexcasting:media=100000000,hexcasting:start_media=100000000]" % (args.player, args.slot, ",".join(pats)))
