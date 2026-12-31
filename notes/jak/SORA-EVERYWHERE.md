# The real Sora in Garry's Mod and s&box (U66, 25 Dec 2026)

His words: "and now do that for are garry mods heros on the sora lol and sabox lol that was i try to point for gmod and sabox lol".
What he means: Sora in Jak runs on KH2's own rules, measured against KH2. The Garry's Mod Sora (KH1 body, a few movements picked by number,
blows by our own table) does not. He always wanted this kind for the heroes in both sandboxes.

## The way (read from what is there, 25 Dec)
- Both sandboxes already load a hero as a library behind ONE interface: `garrys-mod\live\gmod_link.h` (`oasis_start`, `oasis_state`; the ground,
  the foes and the buttons go in; place, health, blows and the hero's triangles come out). Mario: `garrys-mod\live\mario.cpp`. s&box: `oasis-sbox\native\oasis_sbox.cpp`.
- So: ONE new library `oasis_sora.dll`, used by both, with no change to either sandbox's interface unless a part below needs it.
- The numbers come out of the same generators that make Jak's tables (`E:\kh2-work`: pack.py, swinggen3.py, formtab.py, retab.py, keypack.py), written a
  second time as C. One source: a number is never typed twice.
- The rules are the ones already written and proven in `mods-own\sora\...\sora.gc`, carried over to C++ function by function, each with the same KH2 address beside it.
- The poses come from KH2's own pose code as checked by `truth.py`; the same comparison runs on the library's own output (no game needed, so it can run in seconds).

## Order (each proven before the next)
1. Body, idle, walk, run, jump, fall, land, on the sandbox's ground: joints compared with KH2's own, foot slide measured.
2. The Keyblade: draw and put away, ground and air combos, hit shapes, damage to NPCs through the interface's blow list.
3. Hurt, death, guard, dodge roll, the growth moves, ledge grab.
4. Magic with its effects and sounds. 5. HP/MP/Drive gauge and command menu (KH2's own sheets). 6. Forms. 7. Donald and Goofy.
8. Level, EXP, items, saved beside the sandbox's save.
Then the same treatment for the other heroes, each from its OWN game's code (Link and Mario already run their real code).

## What could go wrong, accounted for now
- Lengths: Garry's Mod's man is 72 high; Jak's scale for Sora is not used. One scale, worked out from KH2's own height and the sandbox's man.
- Step rate: KH2 steps 60 a second; the sandboxes do not. The library steps by itself at 60 and is drawn between steps.
- The interface holds 96 foes, 64 blows, 40,000 triangles a picture: Sora, a Keyblade and both friends must be counted against that first.
- Effects need see-through triangles in the right order: check the interface's flags before magic.
- **Smart App Control:** it blocked our Garry's Mod libraries on 17 Dec when he turned it on again. Only he decides that setting. s&box ran ours on 21 Dec
  (the Mario tests). So s&box first; in Garry's Mod the test asks `steam-gate\tools\will-windows-load.ps1` before anything opens.
- A fault in the library must stop Sora, not the sandbox (mario.cpp's guard).
- The Sora who is in Garry's Mod now stays until the new one is better in every point; then a switch, never a deletion.
- PC only, light runs, one at a time (the processor).

## State
Plan only. Nothing built. No picture made for him yet.


# Part 2: every thing of Kingdom Hearts as something to spawn (his order U67, 2026-12-25)

**Chain (all from his own copy, all can be stopped and started, nothing of it is ever shared):**
1. `E:\kh2-work\khglb.py` -> `D:\oasis-kh\kh2\<name>.glb` (body, HD pictures, joints). `khanm.py` -> `.anm` (standing, walking, running; both kinds of KH2 movement: curves, and the ready-made matrices of type 1).
   `khthumb.py` -> `.png` tile picture (Blender). `khindex.py` -> `index.txt` (name, kind, title). **1,792 things, all read, none failed; 1,099 have movements, the rest are objects that have none in KH2 either.**
2. **s&box:** `oasis-sbox\sandbox-side\Code\KhThings.cs` reads those files as he clicks (20-190 ms each). Rows "KH II Heroes ... Other" in the OASiS tab.
3. **Garry's Mod:** `garrys-mod\party\kh2_mdl.py` -> real Source models; `kh2_tab.py` -> `E:\garrys-mod-work\oasis_kh_data`; add-on `garrys-mod\addons\oasis_kh` (tab "Kingdom Hearts II"); test `garrys-mod\tools\kh-look.ps1`.

**Measured, so nobody works it out again**
- KH2's unit is ONE CENTIMETRE (Sora 169 to the top of his hair, Donald 98, Goofy 182). The .glb files carry .0158 m a unit, which is Jak's scale: divide it out.
- Physics refuses three kinds: one movement of nonsense numbers (N_HE010_SIT_RTN), 35 things with no thickness, and KH2's horizons (F_TT880 is 110 km wide). s&box CLOSED ITSELF on it ("Box3D assert: det >= 0", body.c:1038).
  Now: rest pose only; a thin box; a horizon is a 100 m model of itself; a living giant (Jafar 109 m, Xemnas's dragon 859 m) keeps its size and movements but stands fixed.
- A borrowed movement set needs an identical skeleton of at least 10 joints (a two-joint sword is "identical" to anything).
- Garry's Mod: 128 joints, 3 a point (225 things have more: the joints with the fewest points ride on their parents). Half of KH2's HD pictures are DXT5 (copied block for block), half plain 32 bits (`party\tex\dds2vtf.cpp`).
- A chest: movement 0 shut, 2 opening, 1 open.
- s&box: every one of the 1,792 spawned once in the real game, 0 wrong at the end, about 85 frames a second; undo works.

**Not done yet:** they stand, walk in place and can be carried, but do not fight; heroes cannot hit them; items, munny and orbs; KH1 (499 bodies found); KH3 (its packs are locked, needs the capture).

## Part 3: fighters, levels, playing as anyone (2026-12-25 evening)
- **What they fight with** is KH2's: `E:\kh2-work\fighters.py` -> `D:\oasis-kh\kh2\fighters.json` (274 who can fight, 965 attacks: the movement, from which to which 60th the blow counts, its power, the joint it hangs on, its radius; HP and EXP from `enmp`; the 99 level rows and the enemy level rows). `khfgt.py` -> `.fgt` = walking/running on the spot, attacks, hurt, dying, arriving. `arms.py` -> `arms.json` = who holds which weapon on which joint. A weapon's own first joint IS the hand's joint and has a resting place of its own that must be undone first.
- **Garry's Mod**: `garrys-mod\addons\oasis_kh` (`oasis_kh_foe.lua` the fighter, `level.lua` levels and playing as one: `oasis_kh_play`, `rooms.lua`, `tab.lua`). PROVEN: they beat each other and Heartless, Xemnas beaten by Aladdin and Cloud, he is hurt with god mode off (3 to 6 a blow), plays Sora, wins EXP, gets out with his guns back. His own setting `sbox_godmode 1` means nothing hurts him there until he turns it off.
- **s&box**: `oasis-sbox\sandbox-side\Code\KhFighter.cs` + `KhThings.cs`. E = wait/come along, crouch + E = play as (enemies too), left/right mouse = first two attacks, reload = the others in turn, crouch + E again = leave.
- **Traps**: s&box's CharacterController shakes itself loose from anything inside it: whoever is played must ignore the "player" tag, or it goes through the floor. Accelerate + ApplyFriction holds anything slower than ~90 units/s still. A fighter's attack that leaves more than 10 m backwards (Xemnas' 213) is left out: made for his own arena.
- OURS, not KH2's: walking speed 170 where none is known, HP of the 30 or so without a row, player health by level, 8 Heartless at once and back after a minute.

## Part 4: every room as a real place (U70)
- **KH2**: `khmap.py <room>` -> `kh2map.py`/`convert.py` -> `E:\garrys-mod-work\khmaps\out\kh2_<room>` (oasis_worlds' own file). All 278 rooms. `bobs.py` = the props that stand in 127 rooms (models "BOB", placed by the "out" table of 104-byte rows; their axes are turned like KH2's other placements: 27 of 31 then have floor under them, 15 the other way). `khstart.py` = KH2's own entrance as the start. `khrooms.py` = chests with their contents, things, who attacks.
- **Birth by Sleep**: `bbsmap.py <room>` (formats from OpenKH's public notes), `bbstitle.py` names. 201 files = 181 rooms + 19 that only point to another room (sb20-28 -> sb05, sb29-37 -> sb19, dc12 -> dc05, ls14 -> ls09, vs15 -> vs03) + 1 more empty. Seven rooms carry flag 1 on everything: there it does not mean hidden. Start = middle of the floor until BBS' own entrances are read.
- **Still to do**: doors from room to room, moving pictures (UV scroll), 78 kinds of things without a model of ours, KH1 (.ard/.img), Re:CoM (MAPnn), KH3 (locked packs: capture), Dream Drop Distance (not on this PC), the same rooms in s&box.

### Part 4b: skies, doors, the same places in s&box (2026-12-25, 22:40)
- **Skies.** Birth by Sleep: things with flag 1 = the sky (a 5 m dome that goes with the eye; in rooms where everything has flag 1 it is the room itself). KH2's skies are real places up to 35 km wide. Garry's Mod draws both before the room (`oasis_worlds.lua`, hook `oasis_worlds_sky`); seen right in dp01 and tt05.
- **Props.** `bobs.py`: the 'out' table of a KH2 map places its BOB models (127 rooms).
- **Doors.** `khdoors.py` reads them: a group `m_1x` with a trigger of option 0 is the door, its head names the room (byte 0x1c) and entrance (0x1d); the trigger of option 1 is the bigger box in which the next name is shown. `khdoorsin.py` puts 419 of them into rooms.json. He comes out at KH2's entrance nearest the door back (OURS: the entrance numbers fit only 271 of 355, `doortest.py`).
- **Story walls.** `khbarrier.py`: faces marked dispBarrier/dispMessage before a door are taken out (250 in 58 rooms), so every door is open (OURS). Order after a new conversion: khmap.py, convert.py, khrooms.py, khdoorsin.py, khbarrier.py.
- **s&box:** `oasis-sbox\\sandbox-side\\Code\\KhRoom.cs`, row "Kingdom Hearts places" of the OASiS tab; reads the same world files; bag in `oasis_kh_bag.json`, console `kh_use` drinks a potion.

### Part 4c: installed, and what s&box taught (2026-12-25, 23:00)
- **In both his Garry's Mods since 22:58** (`garrys-mod\tools\kh-install.ps1`, only while none is open; what it replaced is in `his-settings\before-kh-*`; rtx.conf untouched): `oasis_kh`, `oasis_kh_data`, newest `oasis_worlds` and `oasis_destruct`, 459 places. The ray-traced copy also needs `tools\kh-traced-textures.ps1` (DXT; unpacked would be 37 GB). `kh-look.ps1` refuses now that it is installed.
- Tested the evening before installing (kh-tab-views.txt, no Lua errors): tab with photos of the places, chests page, Disney Castle, a chest gives its item once, a potion heals 40, eight Heartless take 100 to 69 in seven seconds.
- **Photos** `khmaps\out\<room>\look.jpg`: taken in s&box with `kh_pictures` (console), only for places without one. Rooms still black in theirs: kh2 di00, es01, po00; bbs kg04-06, kg51, kg52, sw04, dc06.
- **s&box lessons:** the map's CubemapFog paints over everything past ~20,000 units (off in a room, back on leaving); film curve Linear and no bloom, or the colours wash out; KH2's painted colours count 128 as full, as in Garry's Mod; the room casts no shadow and the map's sun is off there (it left everyone black), even white light instead; a player who dies comes back as a NEW object; a room's pictures must be given back when he leaves (300 rooms had filled 21 GB and hung the game).
- **Flinch:** a player just struck can't be struck again for .6 s (Sora's own flinch, slot 58, 18 pictures at 30 a second; that it guards him is OURS). Both sandboxes.
- In Garry's Mod nothing hurts him while his own setting `sbox_godmode 1` is on.

## Part 5: Birth by Sleep's people, enemies, chests and battles (night of 2026-12-25)
All generators are in `E:\kh2-work`; game files read only, formats from OpenKH's public notes.
- **Bodies** `bbsbody.py` (.pmo) and movements `bbspam.py` (.pam, walks on the spot; speed measured from the lowest standing foot joint). 991 things in the list. Coats and skirts have every triangle twice, back to back: `linings()` moves each 2 mm to its own side (OURS), or dark squares flicker through.
- **Attacks** `bbsaac.py`: .aac data rows are 52 bytes, groups 32, frames at 30 a second. `.epd` in `bbsfight.py`. 107 fighters, at most 6 attacks each (OURS). HP 1.0 of an Unversed = 100, EXP 1.0 = 75 (OURS scale).
- **Keyblades in the hand** `bbsarms.py` (joint R_buki). **People without an everyday movement** `bbsidle.py`: 46 got a calm one from their own scenes (choice OURS), 15 stand still.
- **Chests** contents from `Item/TBoxDt*.itb` (rows from byte 28: number, reward, kind; kind 0 = item, 1 = command, the public notes have it reversed); names from `.ctd` (12-byte rows from 32).
- **Battles** `bbsplace.py`: the game's own groups. A group wakes when he is within its radius + its "appear" metres; when its "dead rate" per cent are beaten, the group it points at comes. 1,543 enemies in 476 groups in 64 rooms. One battle file a room, the fullest (OURS). Bosses are left to the menu (OURS). PROVEN in s&box in bbs_cd02: 2 Flood + 2 Scrapper, then 3 Bruiser + 1 Scrapper.
- **Doors** `bbsdoors.py`: 201 doors, 186 to the numbered entrance; a room with no way out gets one back to where he came from (OURS). 19 rooms still have none (jb20-22, most of vs: story only).
- **ORDER:** bbsbody, bbsidle, khindex, bbsfight, khindex again, bbsarms (after arms), fighters, garrys-mod\party\kh2_mdl, khthumb, kh2_tab. Rooms: bbsolo2, bbsdoors, bbsplace LAST (bbsdoors empties what it wrote).
- Garry's Mod can't build two: bbs_f05kg00 (97,725 points) and bbs_g59dc00 (over 64 materials).
- **Found by the test:** a fighter struck while turning to strike lost its blow and threw an error every time (KhFighter.cs, `hit == null`): fixed.
- **Sounds:** KH2's fighters call theirs (6 counted in one Sora/Xemnas fight, muted, so not judged by ear). Birth by Sleep's have none yet.
- **Not done:** BbS levels, drops, sounds, voices, music; about 700 placed things whose bodies are not in our list; KH1, Re:CoM and KH3 places.
- **Installed 2026-12-25, 23:47**: both Garry's Mods (`kh-install.ps1`, 457 places) and his s&box copy. PROVEN as installed on gm_construct (`tools\kh-look2.ps1` with `kh-bbs2-views.txt`, no Lua errors): 2,782 things (990 BbS), the game button in the tab, photos, BbS heroes against Unversed/Vanitas/Xemnas, the waves of bbs_cd02, chest, door, out again. His `data\oasis` steps aside for the test and is put back.
- **Sounds open:** 56 of KH2's 274 fighters have no sound mark in their movements, and bosses like Xemnas only in a few; the rest is probably started by their effects (not read yet: NOT checked).
- **Drops (2026-12-26, 00:10):** `E:\kh2-work\orbs.py` makes KH2's own HP and munny balls (obj/PRIZE.mdlx, 24 frames) and `drops.json`; `KhOrb.cs` and `oasis_kh_orb.lua` throw, bounce and give them by KH2's rules. Birth by Sleep enemies use their own .epd lists (47 of 107 have one). KH2 enemies: row by monster type and level, as in Jak (OURS, see LOOT.md). Munny and things go into the bag. MP, focus and drive orbs left out while nothing uses them; a dropped thing has no box yet (OURS). PROVEN and installed in both.

## 6. DREAM DROP DISTANCE (2026-12-26, U71)
His copy `E:\SteamLibrary\steamapps\common\KINGDOM HEARTS HD 2.8 Final Chapter Prologue`, READ ONLY. Archives `Image\dt\kh3d_*.hed/.pkg` (same kind as 1.5+2.5). Tools in `E:\kh2-work`: `ddd.py` (get, hd), `dddpmo.py` (models), `dddpam.py` (movements), `dddhit.py` (.tcd when, .ccd where), `dddolo.py` (placements).
- **Order:** `dddbody.py list` -> `dddbody.py <i> <n>` -> `dddfight.py <i> <n>` (join `all/ddd-f*.json` into `all/ddd-fighters.json`) -> `khindex.py` (names: `dddnames.py`) -> `dddarms.py` -> `fighters.py` -> `orbs.py` -> `kh2_mdl.py` -> `khthumb.py` -> `kh2_tab.py`. Rooms: `all/maprun3.sh all/dddmaps.txt dddmap.py ddd` -> `dddolo.py` -> `dddplace.py` (LAST).
- **Formats:** 1 unit = 1 m. Model v4: corners of 28/20 bytes hold FLOATS THAT ARE WHOLE 1/32767ths of a metre (a room's pieces then fill their own boxes exactly); 26/22/14 are i16/32768 x the model's scale; uv = i16/2048, v upside down against glTF; in a strip a corner of strength 0 cuts it. `_g0` picture layers = the paint mask of a Dream Eater (left out: unpainted look). Pictures by NAME, some lie in another file (`all/ddd-pics.json`).
- **btlparam.bin** rows of 72 from byte 0 (8 bytes trail): EXP %, weaknesses, [11]/7 = row in dropprm.bin, [12] = first row in techprm.bin (its rows count 1,2,3.. per fighter), [18] HP %. Drops 87-89 HP orb x1-3, 90-92 munny x1-3, 93 large munny.
- **A hero's sword blows are in the WEAPON's own files** (`w_so01.tcd/.ccd`, joint Z_00 on the blade).
- **Chests:** `g_<world>010`, number in field 10 of the placement; `tboxdtso/ri.itb` = Sora's / Riku's. A number stands in the world of the one who finds it: 282 of 282 have contents. Movements 001 shut, 002 opening, 003 open.
- **Doors** 109 of 109 lead to their numbered entrance (`eNN` files). `g_ex010` = save point (its model does not read yet).
- OURS: HP and EXP measure (Meow Wow = KH2's Shadow: 50 HP, 15 EXP), a blow = the middle power of the fighter's own techniques, at most 6 attacks, Sora's and Riku's placements together, one battle file a room.
- Not done: paint colours of Dream Eaters, sounds and music (.scd), 4 models that do not read (b_de320, g_ex010, g_tw100, g_tw110), Dream Eaters with a second body (links), 0.2 Birth by Sleep (an Unreal pak).
- **Seen working in s&box 2026-12-26:** all 151 rooms (photo of each), a fight in tw01 (12 out, 21 orbs), a chest (Ice Dream Cone), a door (tw01 to tw03). Six rooms are the game's own empty Debug Rooms (nothing drawn): left out. The four models of the older kind read with the BbS reader (dddbody.py); g_tw110 and g_ex010 (save point) have no picture and stay out.
- **VIDEO MEMORY (s&box):** Texture.Dispose does not give back a picture that was ever drawn (24 of 2048x2048 = +500 MB each round; pointing the material at white, ReleaseCopy, GC: no help). Texture.Update on the same texture is free of growth, small copies too. So `KhPics.Take/Give` for everything that comes and goes; never ToTexture + Dispose.

### Garry's Mod: the places of all three games, 2026-12-26 11:20-12:00 (tested in his gm_construct)
- **Light:** the colours in KH's corners count 128 as full (two DDD rooms end at exactly 128 with a quarter of all corners on it). Garry's Mod read 255 as full: every KH2, BbS and DDD room was half as bright as in s&box. `corners( f, n, two )` in oasis_worlds.lua doubles them for `kh2_ bbs_ ddd_`. The engine's own exposure is reset each frame in these rooms (`render.ResetToneMappingScale( 1 )`): Twilight Town was white after a dark room. Check: `E:/kh2-work/floorcol.py <room>=<picture>`.
- **Pictures:** packed .vtf for his normal copy too (`tools/kh-share-textures.py`: hard links to the ray-traced copy's, no space used); `kh-traced-textures.ps1 -Part i -Of n` makes them, `ddd_` included. ORDER after new rooms: kh-install, kh-traced-textures, kh-share-textures. A 15-room tour: graphics card 2.7 GB before, 1.8 GB after, and the rooms open in time.
- **Giving back:** `W.GiveBack` drops meshes, tables and pictures of places not seen (keeps the last four).
- **Under the map:** with the eye in solid space Source draws no entity and sends none. A place put outside a map without open sky was black for good. Now: open sky first; else we draw the place and everybody in it ourselves (`unseen` in oasis_worlds.lua) and the server marks them "always send" (`EFL_IN_SKYBOX`). Tested with tw01 forced to z -8500: room, sky, twelve Dream Eaters, 69 fps, the door too.
- **Rooms behind him:** from the menu the old room stayed for ever (only doors cleared it). `K.Behind`: friends come along, the room goes after 3 s when empty. A place standing on a Game Table is left alone.
- Test traps: `console.log` is moved away at the end of a run (gmtest.sh keeps our lines in `D:/jak-android/j2w/gmkh.txt`); use a new tag each run or old pictures look like new ones. At 11:44 PowerShell itself crashed (the processor); his settings were compared and were untouched.

## 2026-12-26 afternoon: lag, zone triggers, walking everywhere, Kingdom Hearts 1
- **Why enemies lagged (Garry's Mod)**: one step of one enemy cost 1.1 ms because rooms were solid twice: the games' own collision (1,300-2,600 triangles) AND everything drawn (9,400-13,900; ddd_tw01 37,101). Now only the games' own (`W.OwnSolid`), drawn ones where a room has no floor or no wall of its own. 12 foes: 22.3 -> 4.7 ms.
- **KH2's zone triggers**: ard, b_ tables, event activators (areadata.md). 440 groups, 403 with boxes, 37 there from the start, 235 rooms, 2,533 enemies. Shape 0 box; 1 and 2 round (x and z differ), taken as an upright oval, their ends above/below not read out. The "approach direction" byte (45 groups) is not used yet. Closing the exits in forced fights: not yet.
- **Walk check** (`E:\kh2-work\expall.py <part> 4`, reasons with `expwhy.py <room>`): 12-inch grid on the own collision, jumps to 66 in. Traps/unreachable: KH2 al14 hb21 hb25 he05 lm00 tr00 tr04 tt04 tt36 bb12 he07 tr05 al09 eh28 al13 hb06 hb18 hb22 eh07 ca01 eh08 hb24 tt06 (no floor at the start: lm04 eh23 lm03); BBS cd02 ls09 sb04 sb05 sb14; DDD tw07 eh02 fa06 tl06 tl15 fa02 pi05 tl07 nd18 nd11 (no floor: tw10 eh09 tm14 pi09). Reasons: lifts, platforms and floating blocks are objects, not part of the room; or a drop higher than a jump. Wants a plan + mock-up (platforms of light, OURS) and Sora's own high jump.
- **Kingdom Hearts 1 rooms**: .bin block at 0x10 = collision: (place, size) x 9: bounds; corners 3f; normals 4 x i16/8192; faces 20 bytes (4 corners u16, normal u16, 0, plane height f32, mark u32); every face fits its plane (tw00_01 2,847, al00_02 6,463). Drawn part as noclip.website (bin.ts); textures: GS TEX0/CLAMP by register; psm bit 3 = second half of the .img block; HD pictures `-<place>+n`, matched by comparing pictures. 1 unit = 1 cm. Sky goes with the eye (made 2.5 m big). `kh1map.py`, `all/maprun3.sh all/kh1maps.txt kh1map.py kh1`, `kh1title.py`, `roomstart.exe write`.
- **KH1 .ard**: 32 parts: 0 models, 5 names (32 bytes each), 6-31 scene sets; records name their actor (MOGLIE2, CITIZEN1, SORA) but their places are 0: the script (EVDL) sets them. Not read yet: so KH1's rooms have no people, chests, doors yet.

- **Correction: KH1's rooms are y DOWN**; the first pass stood on its head. Turned half round x (no mirror: the ITEMS sign of tw00_01 reads right). 130 rooms photographed in s&box, installed in both Garry's Mods. Nine "Beta" Atlantica rooms (lm00_09-17) are black: no light in their corners.
- **KH1's people, chests, doors, things: SOLVED** (`E:\kh2-work\kh1set.py tw01`, layout in its head): <world><room>.ard, parts 6-31 = scene sets, records of 0x78 bytes with place, scale, turn, model and name (mo_tbox = chest, mo_dr = door, kind 2 people, 3 the party, 4+ things). 236 .ard files. Places at 0 are set by the script. Next: KH1's models (500 .mdls, .moa, .mfa) into the library, then these places into rooms.json.
- **Stuck rooms fixed** (`khreach.py 0..3`, then `khreach.py write`; LAST of the room steps): 26 starts and 17 arrivals moved to floor that leads on, 34 doors work a second time from reachable floor (OURS).
- **MINECRAFT (U73)**: `projects\kh-minecraft` (PLAN.md): mod `oasis_kh`, stage 1 works: any room by `/kh go kh2_tt04`, true size, 100 fps in the test copy, feet exactly on the games' floor.

### Kingdom Hearts 1's files, worked out 2026-12-26 (tools in `E:\kh2-work`; public notes read as text only: `lists\kh1evdl`, `lists\kh1fm`)
- **Bodies**: `kh1things.py` (mesh, pictures, chests, props, .glb/.anm). Name lists of a model archive: the part after place o[4] whose start holds `.mdls\0` or `.moa\0`.
- **Poses**: `kh1pose.py`, the game's own rules. Each movement has a word per joint: 0x4000000 leave out, 0x2000000 set only when the movement starts, 0x1000000 turn from the actor's root and not the parent, 0x800000 place already set by the limb, bits 21-22 limb kind (1 one bone, 2/3 two bones with the knee either way), low 2 bits where the turn comes from (0 channels, 1 aims at a helper, 2 copies a helper, 3 pole helper). `kh1mset.solve` (guessed 16 Dec) is only used by Garry's Mod's old KH1 Sora.
- **Whose movements**: the room records name model AND movement file (`all/kh1mset.json`: 200 variants use a sibling's, ..9 the dictionary's `_dic`).
- **Rooms**: `kh1set.py` = `.ard`: kind 2 people, 3 party and enemies, 4/5 things, 9/10 breakable. Facing in our axes = -turn - 90. Chest number of its world = top byte of the third word at +0x50; contents from `Chest_Items.csv`. Enemies are named by wave: `KAGE_4_1` = wave 4, member 1. `kh1place.py write` puts it all in rooms.json (one story set a room, how near a wave wakes: OURS).
- **Fights**: `kh1bd.py` reads an enemy's program (`.bd` in its .mdls), `kh1fight.py i n` makes blows, health, EXP, drops. MakeAttack (0:0x17) gets a record of 28 words: 4 joint, 5 power, 13 which hit window, 23 reach in cm. Hit windows: event list at movement+0x3c, kind 1. The program runs on past its stated size (`kh1bd.end`).
- **Order**: kh1things (all) -> khthumb -> khindex -> kh1fight 0..2 of 3 -> merge to `all/kh1-fighters.json` -> fighters.py -> orbs.py -> kh2_mdl.py -> kh2_tab.py -> kh1place.py write -> khreach -> `roomturn.exe write` LAST.
- **Not done**: thrown attacks (Nocturnes, Wizards, Cannons: the ball itself carries the blow); 340 placed names without a body; 71 room files without a sure map; doors between KH1's rooms.
- **Thrown attacks, read 2026-12-26, not built** (`kh1bd.py ex_2110`): movement 200 charge, then 201; 40 frames into 201 a ball leaves attach point 32769 (80 cm up): `<ball> <self> <place> #turn #speed call` then `<ball> #effect #life #fade call`. Red Nocturne: turn 1 degree a frame, 12 cm a frame, 90 frames, effect 7; its stronger one 2 / 22 / 90 / effect 11. It homes on the target, dies at life's end, on a hit or on a wall. Same shape in the others. Still needed: KH1's own effect pictures for the ball (no substitute), a ball in the three engines.
- **2026-12-26 14:40: KH1 (93 fighters, 828 enemies in 229 waves, 59 places) seen working in all three**: Minecraft 97-100 fps, Garry's Mod 4-6 ms, s&box 11.1 ms (its cap). Installed in his Minecraft and both Garry's Mods; his s&box copy built (not opened). s&box check: `bash E:\kh2-work\all\sk1.sh "<rooms>"` (needs Steam running: after a crash it isn't).

- Wall groups (KH2, 2026-12-26): `E:\kh2-work\barriers_all.py` once per map change, `wallsup.py` last after `storyjson.py`; Rockshatter `khrock.py -w` after `khhurt.py`.
