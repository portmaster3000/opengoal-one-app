# Jak 1, II and 3 as worlds in Sora's journey (plan, 2026-12-25; nothing of it built yet)

**First mockups refused 09:0x ("kinda tame", the Keyhole style must make sense). Also asked: Jak playable beside Sora in KH2 through the mod menu. New mockups being made.**

**His rule, 08:51: "dont change anything about sora game it all going into jak as it is just add jaks world icon to his own map".**
KH2 stays whole and unchanged: story, fights, menus, numbers, saves. The ONE addition is Jak's worlds on its world map.

## What he gets (he confirmed this 09:1x: "yes that fine but sora can jump back and forth and beat both games")
1. One big game, one Sora. KH2 whole and Jak 1, II, 3 whole, BOTH beatable start to end; he jumps between them as often as he likes, in the middle of either story.
2. He leaves a Jak game as he leaves any world of his own (save point, world map) and stands on his own normal map; Jak's worlds stand there too.
3. Level, munny, Keyblades, forms and items go BOTH ways.
4. KH2's own game is not altered; Jak's icons are added to its map.
5. Jak (with Daxter) joins Sora in KH2 and can be played there: mod menu, off = KH2 as it was.
6. Art as wild as KH2's own.

## The three worlds (second mockups, sent 09:01; the first, tame ones were refused)
KH2's rule, seen by drawing its twelve: each world IS one giant character object (pumpkin, lamp, skull, hat) with the place built on it, and a hard-edged painted scrap of sky behind; about 2000-4900 triangles.
| World | Game | The object | On it |
|---|---|---|---|
| Sandover Village | Jak 1 | a giant Precursor orb, the sea running down it, Daxter on its side, small orbs round it | Sage's hut, red-roofed village |
| Haven City | Jak II | the Metal Head leader with his mane, dark eco, the Baron's statue with its sword up | palace, stadium, zoomer lane |
| Spargus City | Jak 3 | the sail-backed desert lizard walking through sand, a leaper beside it, the Day Star | the walled city |
All pieces are from his own discs. Made by `E:\kh2-work\jw\mk2.py` -> `world2.py`, `w2.sh`; map `wm\mock.png`. Still to do for the game: cut to KH2's triangle count, paint Daxter's eyes.

## Keyholes
KH1 hides a Keyhole inside the thing that matters in its world; in KH2 opening it "reveals a new path to a different world" (khwiki.com/Keyhole). So each one opens the way to the next Jak game, as Jak's own story does.
| Game | Inside | Opens the way to |
|---|---|---|
| Jak 1 | the Rift Ring, risen on the silo top (`finalboss-fight`) after Gol and Maia | Haven City |
| Jak II | the Precursor Stone (`precursor-stone` in the nest), after Metal Kor | Spargus City |
| Jak 3 | not chosen; look at its own Precursor places first | back to Sora's map |
Mockup `jw\sealg.png` (`seal.py`): Sora's own model and his own cast pose, his Keyblade, Jak II's real ring, Jak 1's real silo lid. The light, rays and circle in it are OURS. Still to find: KH2's own sealing scene and effects in its files; those replace ours.
The ring is a Jak II model; standing it in Jak 1 is OURS.

## How the two games join: they hand over, one runs at a time
Jak saves -> writes Sora's state (level, EXP, munny, Keyblades, forms, items) to a hand-over file -> closes -> KH2 opens. Back the same way. Two games are never in memory together (his RAM limit).

**What stands in the way, found today:**
- We do not have KH2's source code. We have its program (his Steam copy) taken apart: addresses, tables, files.
- That program is for Windows PCs. **It cannot run on his phone.**
- The PS2 KH disc in his folder is Kingdom Hearts **1**. No KH2 PS2 disc was found in his disc folders.
- So: **PC first** with his Steam KH2. **Phone** only if he dumps a KH2 PS2 disc of his own, which then needs the full port work the other PS2 games had.
- PC game tests are stopped since the blue screens, until he says go.

## What can go wrong, and the answer
- A new world breaks a KH2 save: the save keeps a list of worlds. Jak's worlds must keep their state in our own file, never in KH2's save. Test on a COPY of his save only.
- His Steam folder: read only. The added world goes in a copy or a removable layer, backed up first.
- The map has no spare place for a world: count its places in the program and in `map/wm00.map` before anything else.
- Level and munny in both: SETTLED, one Sora (he confirmed). KH2 keeps its own save rules; what Jak gives is written only when he lands, after a copy of the save was made, and tested on a copy first.
- He jumps in mid-story: each game keeps its own story place; only Sora himself travels. A thing one game lacks (a KH2 key item, a power cell) stays home.
- The hand-over dies halfway: write the file, check it, then close. If it is broken, each game starts from its own save.
- He leaves Jak in a fight, ride or scene: not then; at a save point, as in KH2.

## Order
1. Sora finished in Jak 1 (beatable). 2. Count the map's places; load one symbol on a copy. 3. Row on the save sphere. 4. Hand-over on PC. 5. Keyhole in Jak 1. 6. Jak II, 3. 7. Phone, if a KH2 disc exists.

## Read out of KH2 (08:55): how it knows its worlds
- **Place list:** `ard/us/wm00.ard`, part `m_50`: a count (12) at +8, then 12 rows of 64 bytes from +0x34: object number, x y z, turn x y z, a number 0x0e.. at +0x1c. Our three = three more rows, count 15. Worlds stand 3000-15000 apart; free ground must be picked from the map model.
- **World table in the program:** 0x1405c07c0, 12 rows of 8 bytes: object number, then low byte = world number (2 Twilight Town, 4 Hollow Bastion, 5 Beast's Castle, 6 Olympus, 7 Agrabah, 8 Land of Dragons, 0xa Pride Lands, 0xb Atlantica, 0xc Disney Castle, 0xe Halloween Town, 0x10 Port Royal, 0x12 The World That Never Was); the two bytes above it not understood yet.
- The next data follows that table directly: there is NO room for a 13th row in place. Jak's icons need a longer copy of the table and the code pointed at it, from a removable layer in memory, never by changing his exe. Still to read: who uses the table, the visited/open flags per world, the "Land in" text choice.
- Symbols are ordinary objects (`WM_SYMBOL_xx` .mdlx/.mset): ours need three new object numbers in `00objentry.bin`.


## The map itself: KH2's own, nothing redrawn (his word, 2026-12-25 09:03)

"that not kh2 map menu lol dont resdfins an entire map menu figure how they work in the acfutal game". The screen I had laid out is dropped.
How KH2's map works, from its program and files:
- You fly the ship in one 3D space (`map/wm00.map`: 1185 pieces, star sky, 61 floating pieces of which 41 always show: 9 routes with their gates, rings, islands, meteors; 10 pairs only at points of the story).
- Camera (class ObjCamera, 0x140397a30): 2300 above and 3000 behind the ship, looking 500 above it, 65 degrees.
- Commands (03system 'cmd'): Lock on 0x84, Warp 0x246, Dash 0x247, "Land" (one command per world, 0xa0 to 0xac, third number = world number), "Proceed" for a route (0xb6 to 0xbe). The question has "Maybe later..." (0x4884). A Jak world needs its own "Land" command row.
- Worlds stand where `ard/us/wm00.ard` m_50 puts them, at height 400.
- Models (map and objects) are stored y-up and turned round against positions: game position = (x, -y, -z) of the model's points. Pictures: number from the PC record's NAME, not from the order in the record.
- Added, OURS: Sandover (-2600, 6200), Haven (6500, 700), Spargus (-6700, 300): empty stretches, clear of every route. Tools: `E:\kh2-work\wmmap.py`, `hd2.py`, `symx.py`, `jw\realmap.py`, `jw\rm.sh`.

## His rules of 2026-12-25 ~09:55 (his words, then what they mean)
"make the jak world open allways in kh2 so evegn in a new game for sora and no other wlorld opeon yet he can sitll go also fun thing to make tiw orth going to jak worlds lol make when beat one of the jak world maps open up in kindom hearts it self but only if the player beat the finalk boss of jak world world 1 2 3 as sora"
1. The Jak worlds are open on KH2's world map ALWAYS, from a new game on, before any other world is open.
2. Reward: beating a Jak game's FINAL BOSS opens something on KH2's own world map. One reward each for Jak 1, 2 and 3.
3. Only if the player beat it AS SORA. Beating it as Jak (or loading a save that was already finished) gives nothing.
How rule 3 is kept: the mod writes its own mark at the moment the final boss dies while Sora is the one playing (`sora-<slot>.dat`, beside the boss bits), never from Jak's own "game finished" flag.
OPEN, to be read from KH2's code first: who reads the world table's open flags; whether a world opened early (before its story step) can be entered without breaking KH2's story flags. A mod must never break a save (his standing rule), so an early world must be safe or its opening waits for the step it needs.

### Sequence breaking is WANTED (his message ~10:00, with advice pasted from another AI)
His words: "made so even on a new save game breakign is posisble cause beating any of the jak worlds as sora open other maps in kh2 eraly then itend but only beating the final boss of said jak game though does trhis happen lol as sora"
So a new KH2 save can go: Jak first -> beat its final boss as Sora -> KH2 worlds open earlier than the story means them to.
The pasted advice, kept as things to check (not as facts; KH2's own program decides):
- never set "world cleared" bits: only OPEN the world on the map, leave its story steps untouched, so its own first visit plays as on a normal save;
- before an early world is offered: read what its first rooms ask for (story step, party table, the way back to the Gummi/world map) and set only what it needs;
- the way back to the world map must work from the first save point of every world opened early; Donald and Goofy must be in the party table when its events use them;
- save, reload and carry on with the normal story afterwards: no step may be skipped or stuck. Tested on COPIES of a save only.
Which world opens for which Jak game: to be picked after reading the story tables (mine to choose, then told to him).

### How KH2 opens a world (read from its program, 2026-12-25 10:06)
- One record of 4 bytes per world number: 0x1409ad89c + 4 x world (inside the save data). Reader 0x1403f1e20(world), setter 0x1403f1e30(record, value).
- Byte 0 = state as the map object uses it (0x140390510): **0** hidden (flags 0x22), **1** shown but no landing (0x20), **2 and up** open, **3 and up** one more piece beside it (0x1403b6670, kind 5; counts on above 3). Byte 3: bit 0 = the "new" mark (setter clears it for value 2), bit 1 = landing blocked although open (tested at 0x140390596).
- The names of states 1 and 3 are my reading of what the code does with them; to be seen once in the running game.
- So the reward = call KH2's own setter with value 2 for a world that stands at 0 or 1, never for one at 2 or more. The world's own story steps live elsewhere and stay at their start: its first visit plays as normal. Later the story calls the same setter for that world: nothing changes.
- Table 0x1405c07c0 has one single user, the world object's birth (0x140390150, loop to 12 at 0x1403901c9): a longer copy with Jak's three worlds needs two places changed in memory (address, count), nothing in his exe.

### Plan (OURS), in the order it gets built
1. Jak's three worlds: rows 13-15 in the copy of the table, their records always at 2, from a new game on.
2. A new save has no world map yet (Roxas' days, no ship): Jak's worlds are offered there from the save point's own menu ("World"), which KH2 shows only later. To read: what switches that line on, and that coming back puts Roxas/Sora exactly where he stood.
3. Reward, only when the final boss falls while Sora is the one played: Jak 1 -> Beast's Castle and Land of Dragons; Jak II -> Olympus, Agrabah, Halloween Town; Jak 3 -> Pride Lands, Port Royal, Disney Castle. NEVER Hollow Bastion, Twilight Town, The World That Never Was: the main story runs through those and would be cut.
4. Before a world is offered early, per world: party table at its first rooms, way back at its first save point, what its scenes ask for. A world that fails this check waits until its need is met.
5. All on copies of saves. Running KH2 on the PC needs his go (PC game tests are stopped since the blue screens).

## Landing in part of a Jak world, and the maps of KH1 and KH3 (his order 2026-12-25)
- KH2's way: a world chosen on the map lists the save points visited there; he lands at the one picked. For Jak's worlds the list is Jak's own places where Sora has stood on a save
  point (Jak 1: every level with a warp gate or save sphere; the continue points of level-info.gc). Kept in Sora's own save, one bit a place. The world's first place is always open.
- Jak's three icons also go on KH1's map (the gummi route map) and KH3's (its star map), each in that game's own icon style: a mock-up for each first, the KH2 ones stay as made.
- To read before building: KH2's landing list (WM_LANDING / WM_GLANDING classes), KH1's map menu, KH3's (its packs are locked: seen through the capture only).
