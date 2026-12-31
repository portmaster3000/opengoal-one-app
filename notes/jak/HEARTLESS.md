# Heartless in Jak (started 2026-12-25)

His words: U24 "KH2 Heartless roaming on/off; bosses; Sephiroth repeatable"; U47 "no heartless spawned eaither".

**Corrected 2026-12-25:** the black SHADOW is KH2 `M_EX020` (enmp row 34, prize row 2), type `kh-dark-foe`, script `E:\kh2-work\shadow020.txt`: it rises from the floor, claws three ways, slides flat under the floor where nothing hits it. `M_EX500` below is the GREEN one (type `kh-shadow-foe`, enmp 54, prize row 7). A group = 3; the third of every second group is green (OURS).
Both walk on the real floor.

## The green one (KH2 `M_EX500`)
- Body: `E:\kh2-work\foe.py kh-shadow-foe` -> `jak/kh-shadow-foe.glb` (40 joints, 24 movements, 30 a second). Art data 2 = slot 0 idle; 3-8 = 10-15; 9-15 = 16-22; 16 = 44 appear; 17 = 45 leave; 18 = 46; 19 = 47; 20 = 140; 21 = 151; 22 = 201; 23 = 202; 24, 25 = 203, 204.
- Mind: `D:\jak-android\mods-own\sora\data\goal_src\jak1\levels\kh_foe\kh-foe.gc`, from its own script (`E:\kh2-work\shadow.bdx.txt`, made by `bdx.py obj/M_EX500.mdlx`).
- HP: enmp row id 54 (named in its script), number 160, experience percent 150. Drops: przt id 7 (named in its script), which stands at place 6 of the table.
- Speeds: trap_obj_set_movement = 0x14042fda0 -> 0x1403b9da0 writes the length into the same field (+0x1c, direction at +0x10) as the player-side mover 0x1403b9c60, so its 13 a step (24 in the leap) counts like Sora's 8. The script's trap table 1 stands at file 0x752778 of kh2.exe, 16 bytes each, function 8 bytes before the flags.
- Distances: near 350, middle 600, leaves beyond 2000 (1200 off the picture). Large attack: slot 202, blow in steps 57-66.
- **Ours:** three at a time on Jak's own walking ground, 8 seconds after the last are gone; the reach of the claws (125 units).
- **Not built:** sinking into the floor, the dark ball of the small attack, its smoke, its own sounds; every other Heartless; bosses; Sephiroth.
- Where Jak has no walking ground (nav mesh) near, none can come up. The log says `[kh] N walking grounds, the best ...`.

## Traps met
- Art object `sora` is 6.9 MB: the loading buffer for GAME.CGO was 4 MB and ran into its neighbour = random crash while loading (klink "val is 0x..."). Now 7.25 MB (kmachine.cpp), the engine stops with a message if a file is ever larger, and pcpack.sh refuses to pack one.
- The S8 (Android 9) has no `input ... --duration`: "120" was taken as the key 120 = SCREENSHOT and nothing was ever held. S8 tests use `PLAY=` (the engine's timed pad, `libpad.cpp`).
