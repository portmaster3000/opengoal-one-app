# Sora's loot table in Jak (his U26: "his enitre loot table")

Everything here is read from KH2's program and files; what is ours is marked OURS.

## The rule (0x1403dc160)
- Table `przt` (00battle.bin): 184 rows of 24 bytes: id, counts of the nine orbs, 3 item places (item id, percent).
- Munny orbs (kinds 2 to 4) are multiplied by the party's munny ability (Jackpot).
- Each of the 3 item places is rolled ON ITS OWN: percent x luck > random 0 to 100. Luck = 1 + the sum of the party's Lucky Lucky.
- 77 different items. `enmp` (enemies) has no link to a row, so which Jak enemy uses which row is OURS: by the level of the place and a fixed row for each monster type.

## The dropped thing (0x1403f8170)
- Its look: byte 0x16 of the item's row in 03system `item` picks from table 0x1405c96c0: 0,1,2 PRIZE_BOX_RED (sizes 1.6, 2.3, 3.2), 3,4,5 PRIZE_BOX_GREEN, 6,7,8 PRIZE_BOX_BLUE, 9,10,11 PRIZE_BOX_YELLOW (same three sizes).
- Thrown: sideways -5 to 5, up 10 to 15 a KH2 frame, turned at random (0x1403f8950). Gravity 1.5, never faster than 25, sideways x .97 (0x1403f8500). Bounce .8 while faster than 2.5, sound 14 on the first two (0x1403f88c0), then it lies still.
- Taken: the same reach as the orbs (0x1403dc500). It flies to him in 30 + .05 x distance steps, 60 at most (0x1403f8770), rising 50 on the way, turning, and shrinking at the end (0x1403f8590). Then the item is his and the panel "OBTAINED" shows (0x1401595d0), the same as for a small chest.

## Which enemy uses which prize row (looked into 2026-12-26, NOT found, parked)
- `enmp` word 44 is 0 in all 229 rows: it is not the prize (an earlier note of mine said so, wrong).
- The enemy's own script drops it: `trap_obj_scatter_prize(self, row)` (shadow020.bdx.txt L1608); the row is its member 28, set to -1 at the start and filled from outside the script.
- Not in the placement's own numbers either (6,522 M_EX placements: one is a serial number, the other mostly 0). Next place to look: who writes member 28 when an area starts its battle (the area scripts and mission files).
- Birth by Sleep is simpler: each enemy's `.epd` holds its own drops.
