# Sora (KH2) in Jak and Daxter — started 2026-12-24 22:20 on his word

His words: "make all of sora abiltys from kh2 steam and power and form all that and his leveling and donlongd goofy everyone workm in jak and daxter lol";
"i want sora to work as well as he does as the sora in edlen ring mod but for jak and dexter instead".

22:41, with a full list pasted: "but built into jak one and 2 3". So: **Jak 1, Jak II and Jak 3**. The list is `SORA-MASTER-LIST.md`, the plan for everything below; its tick boxes are the scope.
One shared core (model, moves, KH2 tables, levels, forms, magic, party) and a small part per game (enemy deaths, health, eco, unlocks), so nothing is built three times.
The list covers Jak 1's hooks only: Jak II (guns, Dark Jak, hoverboard, city) and Jak 3 (Light Jak, desert vehicles, arena) get their own sections, read from their source, not invented.
His saves: the list says "added to Jak's save file"; by his rule (mods never break saves) Sora's data lives beside the save, in the mod's own folder.

## The bar
"Sora In The Lands Between" (the KH2 Sora mod for Elden Ring, melty.gg/m/elden-hearts; needs the player's own KH HD 1.5+2.5). By its listing (read through a web search, the page itself
not seen yet): his real KH2 model and animations, ground and air combos, finishers, Guard, Reaction Commands, lock-on; High Jump, Glide, Quick Run, Dodge Roll, Aerial Dodge;
Fire, Blizzard, Thunder, Cure, Reflect, Magnet, Aero; Drive Forms, summons, team Limits; HUD, music, levels, items.

## Rules
- An add-on: Jak stays; Sora is a hero to switch to. In Jak 1's own way of fitting in. Private, never shared.
- Nothing guessed: every number from his own KH2 files (his Steam copy, READ ONLY), named here. A mod with its own cfg folder, never his saves.

## What is known (read from his files 2026-12-24)
- Archives open with our own reader (`garrys-mod\party\khpkg.py`); `E:\kh2-work\kh2find.py` finds and reads any KH2 file by name; `tables.py` splits the tables.
- `00objentry.bin`: 1900 objects of 96 bytes. Sora `P_EX100`; Valor `_BTLF`, Wisdom `_MAGF`, Master `_TRIF`, Final `_ULTF`, Anti `_HTLF` (Limit form's name not found yet);
  Donald `P_EX020`, Goofy `P_EX030`, Roxas `P_EX110`; Kingdom Key `W_EX010`. Each has `obj/<name>.mdlx` (model) and `.mset` (movements), in kh2_sixth.
- `00battle.bin`: lvup (levels), fmlv (form levels), magc (magic), limt (limits), sumn (summons), atkp (attacks), plrp (player numbers), przt (prizes).
  lvup's first character: 99 levels; level 1 = 40 EXP to the next, strength 2, magic 6, defense 2, AP 0.
- `03system.bin`: cmd (commands), item, went (weapons), wmst, pref (player movement numbers: to read for jump, glide, roll).
- OpenGOAL builds a character with animations from a .glb (`build-actor` in game.gp), and our compiler already runs on the S26.

## Order of work
1. Reader for .mdlx (mesh, bones, pictures) -> .glb; a picture beside the real game.  2. Reader for .mset -> animations in the .glb.  3. Sora standing, walking, jumping in Sandover as a
hero one can switch to.  4. Combos, finishers, Guard, Dodge Roll with the atkp / pref numbers.  5. Levels, HP/MP, HUD.  6. Magic.  7. Drive Forms.  8. Donald and Goofy beside him.
9. Summons, Limits, Reaction Commands.  Each step proven by picture and real button presses on a phone before the next.

## Where it stands (2026-12-24 22:36): our readers, in `E:\kh2-work` (nothing of this is in the game yet)
- `mdlx.py` opens the model, `body.py <object>` builds the whole body: Sora 228 bones, 2,973 triangles, 174.2 units tall, checked by picture (`P_EX100.png`). HD pictures: `pics.py <object>` (1024 x 1024 body
  pictures plus faces); in colour in `P_EX100-pose.png`. The crown's see-through part is still wrong.
- `motion.py` opens the .mset (bar slot -> name -> movement). Times run at 60 a second, `fd` = start, end, 30, return. `look.py <object> slot:time ...` draws poses with the legs solved:
  constraint 3 turns the hip at the foot's helper, 0 puts the ankle on it, 2 gives a hand its direction. Ankles land on their targets in standing, walking and jumping (0.0 off).
- `slotuse.py`: plain movements my reader does now: Sora 23 of 89 (stand, walk, jump, land ...), Donald 42 of 42, Goofy 40 of 44, Valor Form 12 of 37. The others (Sora's run A002, fall A004,
  the combo A3xx) use formulas on helpers ("expr", printed by `expr.py`) and limits (constraint kinds 12, 13): NEXT PIECE. Until then the run is drawn frozen and wrong; do not use it.
- Format learned from OpenKH's source (Mdlx.Model.cs, Motion.cs), which itself has no solver for the legs or formulas.
- Next: formulas and limits -> pictures from the .dds -> .glb -> `build-actor` -> Sora standing in Sandover.

## First answers for his list (2026-12-24 22:43)
- LVUP read by `tables.py`: 99 rows of 16 bytes: total EXP at which the next level comes, strength, magic, defense, AP, then the ability for the sword, shield and staff path (item numbers, names are in 03system `item`).
  Level 1: 40, 2, 6, 2, 0. Level 7: 840, 6, 6, 7, 4 and the first abilities 390 / 411 / 401. Level 99: strength 52, magic 54, defense 53, AP 66. EXP numbers are totals, not steps.
- Enemy names, checked against Jak 1's source: babak, babak-with-cannon, hopper, kermit, bonelurker, double-lurker, lurkercrab, lurkerpuppy, baby-spider, junglefish, snow-bunny, swamp-rat, yeti-slave,
  ram-boss, sharkey, ice-cube, green-eco-lurker and others are all `nav-enemy`, whose death is ONE state, `nav-enemy-die` (engine\common-obs\nav-enemy.gc:807): the hook for EXP and drops.
  The list's other names (bully, driller lurker, gnawer, puffer, quicksand lurker, balloon lurker, mother spider, jungle snake, swamp bat, the bosses) are not of that family: look up each one's own death.
