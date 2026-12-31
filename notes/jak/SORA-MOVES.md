# Sora does everything Jak does (his words, 2026-12-24 22:43)
"anthing jak can do sora can do also so use portals ride mounts anytrhing and mmake anmtions for sora onthe mounts no viusal bugs should be so good you can even tell sora doesnt belong on
the mounts make mock up plan and amaitions anything that might help frist then build"

Order: 1 mockups, 2 this plan, 3 the animations, 4 build. Jak's moves below are read from Jak 1's source (every `target-...` state, every `eichar-...` animation). KH2 names are the movement names in Sora's own file.

## How no move can go missing
Sora's body rides on Jak's own control code: Jak's states stay in charge, so gates, vents, switches, water, poles, doors, cutscene triggers and mounts work because the game still sees its own player.
Each of Jak's animations gets a Sora animation of the SAME NAME AND LENGTH in one of three ways:
  A. KH2's own movement, where Sora has one.
  B. Jak's movement carried over to Sora's bones, hands and feet put back on what they touch. For what KH2 never had (mounts, poles, tube, fishing).
  C. Both: KH2 upper body, Jak's hands or feet on the thing.
A name without a Sora version is an error in the build's report, so nothing silently shows a stiff or stretched body.

| What Jak does (states) | Way | Sora |
|---|---|---|
| stand, look around, walk, run, turn, slide down | A | KH2 stand, walk, run (A000, A001, A002) |
| jump, forward jump, double jump, high jump, launch, fall, land, hard land | A | KH2 jump, fall, land (A003, A004, A005); High Jump and Aerial Dodge once earned |
| duck, duck walk, duck high jump | B | carried over; KH2 has no crouch |
| roll, roll jump | A | Dodge Roll |
| punch, spin, uppercut, air attack, dive | A | Keyblade combo, finishers, air combo |
| yellow eco shots | C | shot from the Keyblade |
| eco power-up, blue / red / green eco | C | KH2 pose, Jak's timers |
| ledge hang, pull up, swing left / right | A, C | KH2 hang and climb (7, 8 in its list), hands put on the ledge |
| pole swing and both flips | B | hands on the pole |
| wade, swim, dive, swim up, jump out | B | KH2's Atlantica swimming is a merman body, so not used |
| periscope, switches, buttons, doors | B | hands on the handle |
| warp gate in and out | A | walks in; Donald and Goofy follow |
| fishing game, bird game (Billy) | B | same net and launcher |
| ice skating, snowball, tube ride | B | feet or seat on the thing |
| hit, knocked back, shocked, every death | A, C | KH2 hits; Jak's special deaths (lava, eco, drowning) carried over |
| power cell dance | A, C | a KH2 victory pose with the cell |
| cutscenes | later | Jak stays the actor until each scene is checked; never two heroes in one shot |
| ZOOMER: get on, idle, turn, dig in, all jumps, smack, get off, explode (18 animations) | B | see below |
| FLUT FLUT: get on, idle, walk, run, all jumps, attacks, hit, death, get off (24 animations) | B | see below |

## The mounts: what makes him look like he belongs
1. Seat: hips at Jak's own seat point, moved by the measured difference in leg length, so he neither floats nor sinks.
2. Hands: both palms on the grips in EVERY frame, arms solved to them as KH2 solves his feet. His big shoes: soles on the foot rests, never through the body of the zoomer.
3. Eyes and head look where Jak's do, into the turn. Lean comes with the ride.
4. Hair, chain, straps and trouser legs move with the speed.
5. Keyblade put away while riding, out again on getting off (KH2 does the same outside a fight, to be checked in its own data).
6. Donald and Goofy: they need a place too. First version: they vanish in KH2's own light when he gets on and come back when he gets off, as when they are left out of a Drive Form.
7. Light and shadow: Jak's own lights, shadow and outline on Sora's body.

## Passed only when
- every frame of every riding animation: palms within 1 cm of the grips, no point of Sora more than 1 cm inside the mount (measured on the meshes by our tool, not by eye)
- pictures beside Jak in the same frame, four sides, on a phone; then a ride of some minutes by real buttons, with jump, crash, get off in the air and a warp gate

Jak II and Jak 3 get their own table from their own source (guns, hoverboard, city and desert vehicles, mechs, Dark and Light Jak) before their build.

## No bugs, no animation glitches: what can go wrong, and the check that catches it BEFORE it reaches the game
(his words, 22:50: "paln sora so there no bug or amtionations gltiches and his pre mock up everhing might be need to make it work frfistr try no issuse". Nobody can promise zero on the first run;
these checks are how each fault is caught on the PC, by our tool, before a phone sees it.)

| Glitch | Cause | Check, on every frame of every animation |
|---|---|---|
| arms or legs twist, candy-wrapper wrists | bones turned the wrong way round | turn between two frames never above KH2's own largest for that bone; twist measured at wrist, elbow, ankle |
| foot slides | step length differs from the ground speed | the standing foot moves less than 1 cm on the ground at the game's own speed for that animation |
| feet or knees through the floor, floating | leg length differs from Jak's | lowest sole point between 0 and 1 cm |
| pop between two moves | last pose of one and first pose of the next differ | Jak's own blend times kept; the difference at every hand-over listed, largest first |
| loop jumps | first and last frame differ | compared for every looping animation |
| hands off the grips, through the mount | hand not solved to the grip | palm within 1 cm; no body point more than 1 cm inside the mount |
| hair, chain, clothes stiff or through the body | moving parts not carried over | KH2's own moving-part bones kept; body crossing measured |
| model torn or missing a part | too many bones or points for one draw | OpenGOAL's own limits read from its builder and checked before building |
| wrong face, black or see-through crown | picture's see-through part read wrong | drawn beside the KH2 game's own picture |
| T-pose for a moment | an animation name with no Sora version | the build stops with the missing name |
| crash when a level loads or leaves | art tied to a level | Sora's files live in the always-loaded part, as the mounts now do; memory measured |
| gets stuck, cannot finish the game | a state the game waits for never comes | Jak's states stay in charge; the scene tests of all missions run again with Sora |

## Mockups he sees before the build
1. Sora on the zoomer and on the flut flut beside Jak, four sides.  2. A sheet of every move in the table, Jak above, Sora below.  3. Moving pictures of the riding, run and combo.
4. The screen: KH2's command menu, HP / MP rings, Drive gauge, faces of Donald, Goofy and Jak, and the eco timers, on a real phone picture of Jak 1.  5. Party of three walking in Sandover.
6. The forms, one picture each.

## Mockup 1: Sora on both mounts (2026-12-24, 23:00) - what was measured
Tools in `E:\kh2-work`: `ride.py` (Sora's pose for any riding frame), `checkride.py` (every frame of all 40 moves), `inside.py` (body inside the mount, Jak beside Sora), `angles.py` (eight sides), `film.py`.
- Jak, zoomer, flut flut and all 151 of Jak's movements come out of his own game with OpenGOAL's own exporter (`rip_levels`), run on the S26 (2 seconds). Two things it leaves out, both found by measuring:
  the special movements live in the level files (added through OASIS_COMMON_ART), and the ROOT bones are not written: **Jak's body is made 1.4 times larger by them, the zoomer is moved back 0.84 m** (`OASIS_ROOTS=1` prints them; `jak\roots.txt`).
- Sora's size: 1.4 x 0.0158 m per KH2 unit (his shoulder height = Jak's; his legs then come out within 1 cm of Jak's). His arms are shorter: he leans up to 7 degrees more in normal riding, up to 29 in the wildest moves.
- **The zoomer has boots of its own and the game shrinks Jak's feet to nothing while he rides it.** Sora's feet do the same.
- On the big jump Jak's arms are stretched to twice their length (a handstand). Sora does the handstand without stretching.
- KH2 bones: 72/73 = his hood, 137 = neck, 140 = head, 78/79/85 and 170/171/177 = arms, 11/12/13 and 40/41/42 = legs, fingers from 91 and 183. The part with flag 0x800 is the crown on his head: hidden.
- Seat 10 cm above Jak's hip point, knees 45 cm wider on the flut flut, hood laid back in the wind: OUR numbers, chosen so that he is no deeper in the mount than Jak is (zoomer straight: Jak 7.0 %, Sora 7.1 % of the body's points).

## How he gets into the game (decided 2026-12-24 23:15, from OpenGOAL's own source)
1. **Body:** OpenGOAL swaps a character's body when `custom_assets/jak1/merc_replacements/<name>.glb` exists (`merc_replacement.cpp`). Sora's body goes on **Jak's own 83 bones** under the name `eichar-lod0`.
   The game's player stays the same object, so gates, mounts, triggers, water and missions keep working with no code change.
2. **Movements:** `build-actor` (`goalc/build_actor`) makes movements from our own .glb and can put each into the slot of an existing one by name (`master-art-group`, `master-ag-map`).
   All of Jak's 151 movements are made again for Sora's proportions (`ride.py` does it already for the 40 riding ones), and the KH2 ones take the place of run, jump, combo and so on.
3. Jak's spare bones (ears 4, hair 2, straps 8, shirt 2, trousers 4, pack 2, toes) carry Sora's hood, shorts, chain and hair, which Jak's body does not need any more.
4. Jak's face movements do not fit Sora's face: off for the swapped body; Sora's own blink and mouth come later.
5. Limits to keep: 83 bones, one skin, triangles only, at most 133 x 16 bytes a frame of movement (`build_actor.cpp:68`).
Order: body swap first (a test, stretched arms allowed), then his own movements, then combat, magic, forms, Donald and Goofy.

## The bar (his words, 23:15): "it should look just the sora team put them into jak them selfs"
So the body-swap test with stretched arms is only a test, never the result. The result: Sora's own proportions, his own KH2 movements wherever KH2 has one, KH2's own sounds, light effects and menus,
drawn with Jak's own light and shadow so he belongs in the world; each part laid beside the real KH2 and the real Jak before it counts as done.

## Test 1 in the real game (S26, 23:05) and his verdict
Sora's body stood in Sandover, walked, called and rode the zoomer: 673 MB, no errors. He watched it: "sora look so wrong ijn game lmao he need to move how he does in his game not how jak move".
So: no more showing him on Jak's movements. NEXT = KH2's own movements (run, jump, fall, land, combos) through build-actor, before the next look.

## KH2's own movements solved (2026-12-24, 23:30) - `E:\kh2-work\rig.py`
- The file's joint table is the working order; a formula node is type (8 bits), global flag, then the bone number in the top 16 bits (the earlier reader split it wrongly). The formulas are a foot-roll rig.
- Limits: kind 1 = longest reach from the source, kind 2 = box in the source's space, kind 0 = turn limits. The soft edge (damping .4/.6) is not in: hard edge instead.
- The animators stretch the body up to 1.09 on hard swings: limb lengths are measured through the real matrices.
- Clean: Sora 87 of 89 (left: A110 limb flags on the spine, A160 3.6 units), Valor 36 of 37. Donald: his root bone is flagged as a limb and a walk is 14 units off, NOT solved yet. Goofy not checked.
- Keyblade: `W_EX010`'s root bone takes the place of Sora's joint 178; both hands close on the grip in stance and run, which also shows the arms are right.
- Film `sora-kh2-moves.mp4` (film2.py). Not yet laid beside footage of the real KH2.

## Changed plan for the body (23:35): HIS OWN SKELETON, not Jak's
Sora's skin uses 110 bones, the engine allows 128 (`Merc2.h:108`), a frame may hold 2,128 bytes. So he goes in as his own character (own body, own bones, own movements), placed where the player is the way Daxter is,
with Jak's body hidden and Jak's states choosing Sora's movement. Gates, mounts, triggers and missions still see the same player. Donald 78 bones, Goofy 85: the same way.

## Why his model was broken, and KH2's real movement in the game (2026-12-24, 23:20-23:35, all measured on the S26)
- **Skin on the wrong bones:** every piece of skin hung on the bone BEFORE its own (OpenGOAL's model loader counts joints from 1, build-actor puts "align" in front: one more). `pack.py` writes a second file for the drawing side, `jak\sora-draw.glb`, with every joint number one higher. All 101 bones themselves had been right (0 wrong).
- **Twice too fast:** the engine steps movements 60 a second, ours are stored 30 a second: half a frame a step.
- **KH2's movement is ported from its own program, not imitated.** `E:\kh2-work\code\kh2.exe` (a COPY), `fn.py <address>` prints a function, `off.py` finds users of a field. In `levels\sora\sora.gc`, each with its address:
  - unit of time 1/60 s (planted foot 2.03 a step in the walk, 7.45 in the run; the table says 2 and 8); unit of length .02212 m for body AND speed.
  - walk under .8 of the stick, run from .8 (0x1403aa700); speed at once on the ground (0x140422413); in the air .9 with stick, .95 without (0x1403b7ad0, 0x1403cb360); turn .2618 a step (0x1403b74c0).
  - jump: h * sin(90 sin(90 t/T)), T = sqrt(2h/g), g .408163, never faster down than 16 (0x1403cb360). Button let go after step 6 and more than 5 before the top: only 5.102 more (0x1403d701f, 0x1403cb7a3). Ceiling: moved less than .49 of what was asked (0x1403b8e4d).
  - movements: run from half of walk+run on, blend 8 (0x140422520); jump without blend, fall 5 steps before the top with blend 8 (0x1403cb680); land without blend, only when standing (0x1403cb940).
  - Keyblade/stance: slot = motion*4 + mode; mode = battle ? 1 : 2, xor 1 with the weapon in hand; table 0x1405c5d38 (0x1403c7c50). Battle = bit 20 of +0x120 (0x1403ba460), weapon in hand = 0x1403d7640.
- Measured in the game: run 7.98 (table 8), jump 183.9 (185) in 62 steps, short jump 111. Pictures `shots\ride-kh1.jpg`, `ride-kh2.jpg`.
- The program still has KH2's class names: SORA, WEAPON, PRIZE, TREASURE_BOX, SAVEPOINT, ACTION_* (virtual tables 0x1405cb368, 0x1405c9258, 0x1405c7470, 0x1405c9f28, 0x1405d1ad8, 0x1405cceb8 on).
- OURS, still to be replaced by KH2's own: how long battle lasts after a swing (4 s); springs of Jak's that throw higher than his jump; the stick's dead zone is Jak's.
## 2026-12-24 23:40-23:52: the drops and the battle rule (what is in sora.gc now)
- **Keyblade, as ported (replaces the "4 s" line above):** there is NO timer. Battle is on while an enemy has noticed him (KH2 0x1403abb20); a swing sets the battle bit (0x1403c8d95); at the end of a movement the bit is cleared when no battle is on (0x1403ba350). Seen on the S26 at `snow-pass-to-fort`: Keyblade out with a Lurker on him, gone after the Lurker was down.
- **Prizes, ported 1:1:** throw x,z rand*40-20, up 20..40 per 1/30 s (0x1403dc3d0); gravity 1.5 a 1/60 step, 50 at most, sideways *.97154 a step (0x1404132d0, 0x1403b4d30); bounce .8, rests under 5; may be pulled from the moment it falls (0x140413511); pull 120 sideways / 30 up-down (0x1403dc500); 40 steps to him, turning min(30/distance, .5934) (0x1404130a0); 900 steps of life, the last 12 fade (0x140413a80).
  Values (0x1405c7420): HP 1/5, MP 1/3, drive 1/3, munny 10/5/1. (The 30/60 in that table are glow times, NOT HP: a first reading was wrong.)
- **Orb pictures:** obj/PRIZE.mdlx, every frame with its own colour and quads (`E:\kh2-work\prizepack.py` -> kh-munny/hp/mp/drive .glb). No Jak daylight on them: color-mult 0, color-emissive 1. The munny really does pulse to double brightness in KH2's frames 13-18.
- **Traps:** `target-pos` gives the player's OWN vector: copy it before changing it (Sora flew into the sky). Texture alpha is halved by gltf_util, so vertex alpha = KH2 alpha/256. Jak's camera x runs the other way: x is negated in the file. A material whose name starts with "add" is drawn additively: our own change in `D:\jak-android\src\common\util\gltf_util.cpp` (extractor + libdecomp + libcommon rebuilt).
- **OURS (KH2 has no Lurkers):** which przt row an enemy of Jak's has; HP orbs give a piece of Jak's health per third of Sora's 20 starting HP; springs over 1.5x his jump.
- **Not ported yet:** the 3 item chances of each row, Treasure Magnet, the sounds 11-17/30/31, munny counter on screen, saving of munny (the purse is in memory only), EXP.
- **Save sphere, read so far:** object 0x23a SAVE_POINT; its .mdlx has NO model (84 bytes of settings only); all of it is an effect, `obj/SAVE_POINT.a.us` -> `E:\kh2-work\pax\save.pax`, 3 effects (0 and 1 without wait, 2 with sound 29). Needs a reader for KH2's particle parts ("ppp"), layouts in `ref\Dpd*.cs`.
- Test: `MOD=oasis-sora bash night/sorasteps.sh snow-pass-to-fort <tag> "h900:51 k34 p k34 k34 p" noinstall`; `E:\kh2-work\near.py` lists which start points have enemies near.
- STILL IN FOR TESTING: the `[kh]` log lines.

## KH2's save point (2026-12-25 00:10, PROVEN on the S26 in Sandover)
- Files: `obj/SAVE_POINT.mdlx` (only a touch cylinder: radius 50, height 50), `obj/SAVE_POINT.a.us` (effects; our copy `E:\kh2-work\pax\save.pax`), pictures: its own 64x64 feather and sheet no. 10 of `effect/texcommon.dpd` (256x448 at video memory 0x2a00; code 0x1402c2d06: under 0x3000 = the shared sheet). uv in a shape = 1/4096 of its TEX0 size.
- Code: SAVEPOINT 0x140418bf0 (made: effect 1 runs), 0x140418f30 (touch: HP and MP filled at once), 0x140418d90 (effect 2 only while someone stands in it).
- Effect 1 = items 0/1 carriers (199-step loop, 1969/65536 turn a step, up and down 1..68 units) + item 2 light (shape 1 x1.2, 3 degrees a step) with pppKeShpTail3X (79 feathers, size .25 to .5, gap 2 growing .025, yellow-green to blue-green, 28 remembered places) + item 3 pppRyjMegaBirth (2 a step, 14 steps, shape 3). Ours: `savepack.py` (kh-savet 80 sprites, kh-saves 56), `kh-save` in sora.gc.
- **Trap:** ja-post leaves the bones for *matrix-engine* after all processes; places written into bones are lost unless `(draw-status no-skeleton-update)` is set before ja-post.
- OURS: it stands 5 m beside Jak's plain continue points (flags 0), only the nearest within 60 m; touching it makes that point his checkpoint and autosaves when his autosave is on (test copy: off, so the save itself is NOT tested).
- NOT DONE: effect 2 (two light columns = models 5 and 4 with a moving texture, sheet no. 11; pppDrawMdlLoopZ 0x1404c9350: u and v start + speed a step; item 5 flash shape 4 x5.6 at 80 up; sparkle items 2, 3, 4), effect 0 (first appearance), sound 29, menu. Jak's character drawing cannot move a texture yet: do it together with his magic. Reader: `E:\kh2-work\mdlppp.py`.

## KH2's own screen display in Jak (2026-12-25 00:50, on the S26 by picture)
- Engine: `D:\jak-android\src\game\graphics\opengl_renderer\KhUi.cpp/.h` (layout player + gauge + command menu, own shader inside the file), called after the pcrtc step in OpenGLRenderer.cpp; GOAL calls `pc-kh-ui` (kmachine.cpp) once a frame with 19 numbers (order in KhUi.h). Not called for 0.25 s = draws nothing: plain games pay nothing. App 54.
- Art: `kh2ui.bin` (made by `E:\kh2-work\uipack.py`) goes into the MOD's data folder (`night\sorains-phone.sh`), never into the app. Reference picture maker: `E:\kh2-work\hud.py`.
- Rules from KH2's program: layouts hold on length-1 (0x140192130); danger = HP <= max/4 (0x1403c1d30); old HP fades 90 steps (0x140181a10); faces 3 calm, 1 hurt (59), 0 danger, 2 down; battle colour 0 blue / 1 noticed yellow / 2 boss red, 45 steps on, 120 off (0x1403ab4a0);
  menu rows y = 410-22n+22i, x 28, picked +8 (0x14015b6d0); text +10,-8, size 14 of 18 (0x14015d284), and a letter is drawn UP from its line: lower edge = row -8 +14 (0x1403b02eb) +2 (0x1403e243a).
- OURS: Jak's health share is shown as Sora's 20 HP; Magic, Items, Drive are grey until built; the menu is away while riding; D-pad up/down moves the cursor (so does the mount menu when it is open: still to be separated). Jak's heart and the small green count are not drawn while he is Sora.
- **Being struck, whole (read and built into Minecraft Dec 26 2026):** 0x1403d2eb0 chooses by the blow's kind (0x1403ced30: atkp +0xa -> table 0x1403ced80), jump table 0x1403d34c8. Kind 0 nothing; 3 = stagger: movement 14 from the front (he is turned to the striker) or 15 from behind, push atkp +0xc (0x7fff = 200), a tenth of what is left a step (0x1403d4960); in the air he falls on, sideways push x .048 (0x1403d4800, sstm +0x40); 4 = thrown (0x1403d31bd): movement 16 from the front, 18 from behind, up atkp +0xc, out +0xe, both 0 = 24 and 40 (sstm +0x2c, +0x30); flight 0x140422780: rising x .8 a step, out x .8 a step but never under a tenth of the first, falling .408163 a step to 16; on the ground 17 or 19 (A211, A214), command from 8, legs from 40. sstm is read 8 bytes in (0x142ae5760 = sstm + 8). Kind 5 (0x14040fbf0, 44 rows, being held) NOT read. Movement 40 (A212) = getting out of a throw in the air, needs its ability. Minecraft: `Being.hurt`, `You.hurt/reel`, poses `E:/kh2-work/khhurt.py`, kinds in fighters.json blows [8..10]. JAK: only the stagger is in (target-hit), the throw is not. Garry's Mod and s&box: the played Sora has neither.
- Struck: 0x1403d3840, table 0x1405c63f8 = movements 14 (A204, from the front) and 15 (A205, from behind), no blend. Dying: 0x140405a00 = movement 54 (A210) + action 41 ACTION_DEADSORA (action table 0x140750d30). KH2 also has thrown-back moves 10..13 (table 0x14074c390): not used yet.
- NOT done: munny on screen, enemy HP, party gauges, reaction command, information window, level-up messages, START/save menus, red boss colour, speed with/without measured.

## Riding (2026-12-25, S26 by picture)
- `sora-ride-copy` (sora.gc): Jak's channel state copied each frame (joint-control-copy!/remap!, as Daxter), 40 clips baked by `E:\kh2-work\ridebake.py`. Proven: zoomer get on, idle, drive, turn, hop, get off; Flut Flut get on, idle, run, jump, land, attack, get off.
- Not tested: zoomer high jump, crash, dying on a ride, Flut Flut flap and air attack, all eight angles, KH2's Light Cycle pose beside ours.

## KH2's combos: how a swing is chosen (read from the program, 2026-12-25 01:00; NOT built yet)
- Table: 00battle.bin `ptya`, set 1 = Sora, 37 rows of 68 bytes: `python E:\kh2-work\ptya.py 1`. Without abilities the rows are 00..0a: ground 151 (no enemy), 152 (enemy < 180 in front), 153 (180..300, closes in), finishers 154/155; air 181/182, finishers 183/184.
- Allowed (0x140402750): motion not 0; ability had (+0x40); flag bit 0 = in the air; flag bit 2 = finisher: only when swings done (+0xd74) + row's offset >= combo length (player status +0x200 ground, +0x201 air) (0x1403d7780), the others only when it is not time for it (0x1403d7850).
- Type: 2 = tested against every enemy, 1 = against the chosen target, 3 = always. Range (0x1404027f0): distance = flat length - target's radius, near <= d < far; in0 < cos(angle) <= in1; y down: high - h < dy <= low + h (flag 2, 8, 0x10 change these: high from own height, low - h, high + h).
- Pick (0x140402c50): FIRST allowed row in table order whose motion is not the one playing now; if it is the one playing and `sub` >= 0, row with id `sub` is kept as the way out. Nothing: id 5 on the ground, 9 in the air. Start 0x1403d78d0; a ground swing that throws him up uses jump/jmax/jmin and speed smin..smax toward the target.

### When the next swing may start, and when a swing hits (2026-12-25 01:20, read from the program)
- Time marks: range marks through the table at 0x14040dc98, single marks 0x14040e42c. Mark n sets a bit of +0x18c / +0x194: 0,1,2 -> 18c bits 2,3,4 (free again); 11 -> 18c bit 10 (next swing may start); 14 -> 18c bit 19; 29 -> bit 23; 50 -> 194 bit 5 (extra finishers); 47 -> 194 bit 2; 28[deg] -> turn to the target, deg a step; 10[atkp id, part] / 33 -> the hit is live (on the KEYBLADE's own movement, obj/W_EX010.mset, same slot numbers); 12 (weapon) = trail.
- 0x1403d6ca0: mark 11 AND the swing HIT something (+0x120 bit 25, set by the hit code 0x1403d61ea) -> swings done + 1, go. (Without a hit only with status +0x1e4 bit 13, 0x1403d7204: fits Combo Master.) Free (marks 0-2 or movement over) -> count back to 1. A hit through 0x1403d54b0/0x1403d63e0 takes one off the count again.
- Combo length: reset 0x1404016b0 writes 0x01010303 to +0x200: ground 3, air 3, extra finishers 1. Ability 0xA2 (Combo Plus) +1 ground, 0xA3 (Air Combo Plus) +1 air (0x140401730: the function that holds EVERY ability's effect, jump table 0x140401a5c).
- Steps (60/s): A300 hit 15-23 next 23, turn 15 deg 0-12 | A301 hit 20-32 next 30 | A302 hit 20-32 and 38-47 (atkp 147) next 44, turn 0-12, 32-44 | A303 hit 23-38, turn 22 0-8, extra 35-64 | A304 hit 29-39, turn 45 0-4, 5 32-38, extra 35-64 | A330 hit 12-23 next 22, turn 15 0-23 | A331 hit 8-22 next 20, turn 15 0-22 | A332 hit 12-23 extra 21-50 | A333 hit 12-26, turn 18 0-10, extra 23-52.
- atkp power %: A300 100, A301 65, A302 65 (+147), A303 150, A304 200, A330 100, A331 100, A332 200, A333 150.
- BUILT AND TESTED on the S26 (2026-12-25 01:10): own state `target-kh-swing` in sora.gc; Jak's spin, punch, air spin and flop lead there while he is Sora (yellow eco keeps Jak's blast; roll and crouch uppercut still Jak's). Travel per swing from the movements' own root block (`rootmove.py`): A300 150 units, A301 99.5, A302 264, A303 145, A304 157; measured in the game 149.8 / 99.5. Hit at step 18 of 15-23; a miss does not chain. pack.py now takes out only that travel, so his hips keep KH2's sway in every move (before: pinned).
- Ours, not read yet: target = the nearest enemy within 650; the next press is kept from step 8 (mark 14); finishers go to Jak's things as 'flop so they break what his flop breaks. Not seen yet: a full 3-swing chain (Jak's lurkers die at the first blow), rows 00/0a (rise to a flying enemy).

## HP, damage, EXP and levels (read 01:12, working on the S26 01:16, 2026-12-25)
- Enemy status 0x1403c2240: HP = enmp HP (+4) * lvpm HP% / 100 rounded up; +0x44/+0x46 (10000, 1000 of 10000) = the most and least one blow may take: all its HP, a tenth. lvpm row = HP%, attack, defence, most, least, EXP%.
- Blow 0x1403c13cf: STR - DEF, held between the attacker's and defender's least and most, * resistance% * atkp power% (each rounded up by +999999/1000000). Sora: attack = level STR (lvup) + weapon (Kingdom Key 3, 03system item parameter 80); 20 HP at the start; least 1, no most (0x1403c0120).
- In Jak: `kh-blow` (enemies, 16 places), `pickup-collectable!` wrapped (Sora's losses; falls and lava stay Jak's). Seen: lurker level 3 with 17 HP struck 2, 2+1, 3 or 4 a swing to 0, EXP + 3, prizes; Sora loses 3 of 20 a blow.
- OURS (KH2 has no answer): which KH2 enemy each of Jak's stands for, the enemy level of each place (never more than Sora's + 2), 40 steps dazed after a blow, power 100 for Jak's blows.
- Sora's own data: `kh-purse` (munny, HP most, MP, drive, EXP, level, 24 spare) in `settings/sora-<slot>.dat`, 128 bytes, written and read after Jak's own save or load worked (auto-save-which); new game = level 1. Save, wipe, load tested.
- LEVEL UP! display (KhUi.cpp `levels`, app 55): LEVELUP_INFO 0x14017e050, LEVEL_UP 0x14017d6f0, layouts 104/105 for Sora (table 0x14071ad38: 100-103, 106, 107 others; 80-87 GET BONUS!; 88-95 forms, summons), texts sys 0xade-0xae1, one line of words a level (0x14017dd80 drops the second). Up to four lines at once. Seen at levels 7, 8, 9.

## Magic (started 01:32, 2026-12-25): READ, nothing in Jak yet
- 00battle.bin `magc`, 36 rows of 56 bytes: spell, level, form, file, then item, command, and pairs (movement id, blend): ground, air, finisher. Fire 56/57/58, Blizzard 59/60/61, Thunder 62/63/64, Cure 65/-/67, Magnet 68/-/70, Reflect 71/72/73.
- MP cost (03system `cmd`, 48 bytes a row, 15th short): Fire 12, Blizzard 15, Thunder 18, Magnet 30, Reflect 10, Cure 255 = everything.
- A `.mag` is a BAR: one PAX (type 18, the effects) and two equal BDX scripts (type 3) that ARE the spell. `python bdx.py magic/CURE_1.mag` (E:\kh2-work) prints any KH2 script with the names of all calls (tables learned from OpenKh's public source; reader our own).
- Cure: T20 = the cast begins (effect on him, stops when his movement changes; ability 114 = also on himself); T21 = the spell: effect 2 at the target's bone, then for each of the party in reach (within the caster's +56) effect 3 + strike 708 for the TARGET of the spell (Sora himself when nobody else is), effect 4 + strike 709 for the others in reach (corrected 02:15; it stood the wrong way round).
- NEXT: a player for PAX effects in the engine (as KhUi: reads the .mag itself, so every spell, form and summon uses the same one), then Cure whole, the Magic menu, MP recharge, then Fire, Blizzard, Thunder, Magnet, Reflect.

### KH2's effect system (PAX/DPD/"ppp"), READ from the program 2026-12-25 01:50 (all addresses 0x1404xxxxx)
- Tools: `E:\kh2-work\paxr.py magic/CURE_1.mag [effect]` (whole pack as text), `pax\table.txt` (all 245 programs with their functions: table 0x140779a00, 0x50 a row: name, calc, -, draw, ..., init, loop init, free). Six spells = 270 items, 50 different programs.
- Item: ptr, cv, flag, status, start, total, loop from, loop to, bytes of values, prio, count. Frame = 0x1000 a step. start 0x7ffff000 = never by itself (children of pppVertexAp). At `loop to` back to 0 and run forward to `loop from`; at `total` removed (0b09e0). Each program: list of keys [frame, values]; key counts once at its frame, the last one stays current.
- Values: Accele/Move/Point (0bfcf0, 0c0250, 0c0900) and Ang/Scl/Col the same: at its key's frame add the key to itself, every frame add itself to the next. Angle = 65536 a turn. Colour = 4 x s16 /128 to bytes (128 = full), alpha max 127.
- RandFloat 0c1ae0: v += f*(r)-f, r = 2*rand or rand+rand (byte 0xc). RandIV 0c2950: ints, one r for all three, only at its key.
- Matrices: XYZ = Rz*Ry*Rx (0be820) x scale, then place. DrawMatrix = view*W*M; Front (0c6490) = only scale (effect scale) in view, place by W; ParMatrix 0c60c0: place = parent's matrix * place. KeZCrct 0c7200: second matrix used only for DEPTH (mode 0 add before W, 1 in view space, 2 in world x scale).
- MegaBirth: draw 0bbdb0, calc 0bc3b0, update 0bbbe0, born 0bac40, step 0bb8b0, matrix 0bc710. Key: +4 shape, +8 anim speed, +1c places, +1e a burst, +20 wait, +22 life, +24 fade in, +25 fade out, +26 kind (0-3 ray, 4-5 box, 6-9 model points; odd = world axes), +27 spread degrees, +28..34 colour speed, +38..44 colour accel, +48 colour random, +4c/50 size, +58/5c size speed, +64/68 size accel, +70/74 size random, +7c angle, +80 speed, +84 accel, +88 random, +8c dir, +98 pull dir, +a4 speed, +a8 accel, +ac random, +b0/b4 pull, +b8 radius, +bc axis scale, +c8 spread kind, +c9 colour on, +ca size flags, +cb angle flags, +cc place follows (0 now, 1 W at birth, 2 local at birth, 3 both), +ce, +d0 point list, +d2 flips, +d3/d4 grow and shrink frames, +d8 pull random.

### Cure in Jak (built and tested 2026-12-25, 02:15, app 57)
- Engine: `KhPax.cpp` (KH2 effect player, no graphics), `KhFx.cpp` (time, places, drawing after bucket SPRITE), GOAL call `(pc-kh-fx words)`: 1 start, 2 move, 3 end the round, 4 stop, 5 time goes on. Files read from the MOD: `data/khfx/<SPELL>_<level>.mag` + `texcommon.dpd`; none of it in the app. An effect steps 30 times a second (0x1402c29b2).
- Healing 0x1403c170b: Magic x power / 100, rounded up. Magic = level + weapon (Kingdom Key 1). Level 1: 7 x 400% = 28. Powers 708: 400/500/600, 709: 200/250/300 for Cure 1/2/3.
- MP: any spell can be cast with MP over 0; what it costs beyond that empties the gauge (0x1403d3cf0), then it refills over 3000 sixtieths = 50 s (prty +0x1c) and is full at once at the end. No magic meanwhile. MP orbs then take 12 off the wait a point (0x1403c0890).
- Refill gauge 0x140181af0: 110 then 111 (label), 113 back, 114 frame, 109 fill = time left / all.
- Magic list: layouts 60 head, 57 chosen, 59 row, 58 last; 16 to the right of the command menu (table 0x140717ef0).
- Places (0x1403b50f0): 16385 = 85 over the ground, 16393 = 105, 16387 = tip of the Keyblade, 78 along the blade (its model ends at 75.4).
- Movement A364 (slot 260): let go at 18, next command at 26, end 68. OURS: next command = attack only so far; the list closes and the cursor goes back to Attack after a cast; attack button opens and confirms, circle closes. KH2's own handling of the cursor after a cast is NOT read yet.
- NOT done: Cure 2/3 as upgrades, finisher cast (A372), healing friends (nobody there yet), sounds 129/130/131 of the spell, all other spells. Programs still missing: FIRE 157, 90; BLIZZARD 210, 211, 213-217, 219, 157; THUNDER 49; MAGNET 90, 117, 211-217, 219, 232, 238; REFLECT 96; and some textures at 0 (FIRE, THUNDER, MAGNET) and 23 (THUNDER).

### Fire in Jak (app 58, 2026-12-25 02:45, seen on the S26)
- KH2's Fire is a RING of fire round Sora, no ball. T20: element 0 at the blade tip, till the movement changes. T21 (mark 17, step 22 of A362): element 2 on the ground (element 5 jumping), follows his place. Strike 502 from the next step for magi[2] = 44 sixtieths, shape 0 (egg) magi[0] 200 wide, magi[1] 80 high to each side, at the effect's place (92.9 up). Test on the S26, level 1 against a level 3 babak: 2, 2, 6 of 17; 12 MP. Same as KH2's sums.
- **atkp row, 48 bytes:** 0 sub (which hit on the same body), 1 variant (0/1 level 1 and its finisher, 2/3, 4/5; 10-15 ...lk/Wisdom; 20s, 30s others), 2 id, 4 kind, 5 = 1 Magic instead of Strength, 6 power %, 9 element, 0x1c hit effect, 0x26 sixtieths before the same body can be struck again. A sub that has no row takes sub 0's (0x1403eb230).
- **Marks in the cast movements (BAR kind 16):** 17 the spell is let go and the MP taken (0x1403c6150 -> 0x1403d7e90), 14 next command, 28 turns to the target. Go/next/end: Fire 22/30/80, Blizzard 16/24/72, Thunder 18/26/68, Cure 18/26/68, Magnet 34/42/94 (A365), Reflect 0/30/80 (A362). Air and finisher casts not built.
- **Magic settings (magi in 03system pref):** rows of 31 numbers, one a variant; the scripts read them by byte.
- **`halt` in a script = wait one step**, not the end. The printer stopped there and hid the strikes; fixed in bdx.py.
- **Point lists (5th list of a pack): id, model, count, points (u32 u32 u32 u16..).** They were read wrongly (always empty) until app 57, so Cure lacked its bulbs and stars; fixed in KhPax for both.
- Player programs added: 88, 90, 91 (turn orders: names read as products, YXZ = Rz*Rx*Ry), 157 pppKeShpTail3X (0x1404ceab0 / 0x1404ceef0).
- Order of the Magic list: KH2's own table 0x1405c5d18: Fire, Blizzard, Thunder, Cure, Magnet, Reflect.
- OURS: Jak's monsters take magic whole (no KH2 weakness is theirs); crates break as from yellow eco, dark eco crates are left alone.
- Owed: spell sounds (116 cast, 117 fire), hit effects (element 3/4 of the pack), air casts, finisher casts.


### Blizzard in Jak (app 59/60, 2026-12-25 03:00, S26 tests bz1, bz2, bz3)
magic/BLIZZARD_1.mag. T20: element 0 on the blade. T21 at step 16 (mark 17, 59): element 1 on the blade with the blade's own turn, one step later ONE crystal (element 2) along his facing, push-back 50
(0x1403d4960: a tenth of it a step, x0.9 every step, 0x1403d4580). Crystal thread L859: strike 248, ball of 80, 40 a sixtieth, fades from 18 in 12, ends at 30, at the first body or at a wall/ground
(element 5 along the wall's normal). No homing at level 1. He turns 15 degrees a step to the target in steps 0-16. Cost 15. Seen: 10 off a level 3 babak (7 of 17 left), a wall 3 steps away, 85 MP left. Crates: OURS.

### Thunder in Jak (app 60/61, 03:10, S26 tests th1, th2, th3)
magic/THUNDER_1.mag, movement A364, goes off at 18 (mark 62). Element 1 at the blade; ONE bolt on the target's place, or 300 before him and 80 up with none. Bolt thread L796: looks down from 100 over that
place (330 with no target); ground less than 150 under it (magi [8]) = element 2 there and strike 250, else element 3 in the air and strike 251. Strike stands from step 6 (magi [12]) for ten ([13]):
a ball of 170 ([9]; height 0 = the same, 0x140437c00) and its double 249, an egg 30 wide, 340 high, 340 up ([11], [10]); trap_attack_dup 0x1404372e0 keeps the first's number (+0x28), so one body is struck once
by the two. 250 %. Cost 18. Seen: 10 off a level 3 babak, 82 MP left, bolt + pillar + dome + ground flash in Sandover. Crates: OURS.

### What this taught about KH2's effects (true for all spells)
- The hit flash (element with "when" 1) is put on the VICTIM at its bone 0 (0x1403d13xx -> 0x1403d3dc0), not at the strike's face; the one before on the same victim fades in 10. Fire, Blizzard, Thunder do so now
  (`kh-flash`, a place for each monster). Mask: 1 << (atkp byte 0xb - 1); the first element that fits is taken (0x1402c6730).
- Model polygons with TEX0 = 0 have no picture: 24 bytes for four corners, 20 for three; the PS2 takes their colour as it is (255 full), so they are drawn with a dot of 128.
- Program 115 DrawMatrixWood (0x1404c6630, matrix from 0x1402c335c) = upright like a tree: y the effect's own, x across the picture, place untouched. 113 = full to the camera.
- Program 49 VtMime = one model on its way to another; 75 SRandFV = three floats by chance.
- The camera's right and down came out turned round (Jak's fog number is below nothing): every piece facing the camera had been drawn head down until app 62.


### Magnet in Jak (app 62, 2026-12-25 03:27, S26 tests mg1-mg4; copy sora-0327-magnet-good.gc)
magic/MAGNET_1.mag, movement A365 (goes off at 34), cost 30. Middle = 180 over the ground at the target's place (or the blade tip), strike 658, a ball of 250, at once with element 2; at 16 element 3 grows
for 16 by (sin((f-.5)pi)+1)/2, stays 135, strike over at 168, then element 4 while 3 shrinks for 16. Reaction 5 = 0x14040fbf0, step 0x14040f8f0: own circle by chance 40..120; d = middle - body centre;
speed clamp((|d| - wide)*.1, -20, 20) along d and -3 across it, worked out every SECOND sixtieth, back to the middle; when the strike is gone it falls. State `kh-caught`; its data is in a table, since an
enemy keeps only 256 bytes of stack over (suspend). Program 241 EiDrawShipoly (a ribbon through a natural cubic spline) and 65 RandDownFV ported. 100 %: 4 off a level 3 babak.
NOT there: the ripple in the hit flash (programs 117 KeDMatFr + 238 SnoMdlDttNorm bend the picture behind them: needs a copy of the screen). OURS: a second Magnet replaces the first; monsters keep Jak's
own pose while they hang; back to where it was caught if it would land off its nav mesh. Not tested: near walls, a kill in it.

### Reflect in Jak (app 63, 2026-12-25 03:45, S26 tests rf1-rf7; copy sora-0350-reflect-good.gc)
magic/REFLECT_1.mag, movement A362 in slot 284, goes off at 0 (mark 71), next command at 30, cost 10. Element 0 = the shield, bound to his body; the strike 573 (a ball of 110, no power) stands as long as that
effect lives: 52 sixtieths. A blow turned away adds one (0x1403d2162) and lights element 1. Over, with 1 or more: magi [28] and [25] are WHOLE numbers, 10 and 5 (not floats): 10 on = element 6, 380 x 220,
strikes 578/669; 5 on = element 5, 300 x 180, 576/668; else element 4, 240 x 150, 574/667. First strike 28 long, 50 % every 10; second 6 long, 20 larger, 550 % once.
Program 155 KeShpTail2X = 157 with 31 places and fixed colours; 96 RyjMatrixNoRot = the effect's own turn and size taken off. Jak's side: every blow at Jak goes through `target-attacked`: replaced by
`kh-attacked`, which asks the shield first (blows from himself and 'attack-invinc = falls, lava pass). OURS: a monster counts once per shield, a blow without a monster at most every 30; crates broken.
Seen (rf7): 1 turned away, then 2, 2, 2 and 22: the babak died: the first kill by a spell. rf7 used a test switch that cast on the attack button (taken out again); rf1 cast from the list.
Not known: the range 35 marks in A362 (ids 71 and 56, handler 0x14040dba7); whether KH2 keeps him safe in the gap between the shield and the burst (here he can be hit there, rf7 shows it).
Not tested: 5 or 10 turned away, shots, bosses, in the air.
Checked again after the camera fix (03:50, sp1, sp2): Fire, Blizzard, Cure.

## Abilities (read and built 04:10-04:45, 2026-12-25)
- **What an ability does:** 0x140401730 (status+0x1d0, ability id) adds to: +0x200 combo 3 (Combo Plus a2 +1, Negative Combo 18a -1), +0x201 air combo 3 (a3), +0x202 finishers 1 (189), +0x203 EXP 1 (191), +0x204 defence (19e +3), +0x208 reach (195 +125), +0x20c MP refill (19d .25, 1a5 .5, 1a6 .75), +0x210 drive (18d +.2), +0x214 form (18e x.8), +0x218/21a/21c Fire/Blizzard/Thunder 100 (198/199/19a +20), +0x21e Combo Boost 10 % (186), +0x220 Air (187), +0x222 Reaction 50 (188), +0x224 Item 50 (19b), +0x226 Berserk +2 (18b), +0x228 Damage Drive 50 (18c), +0x22c MP Rage 75 (19c), +0x234 Combination x.8, +0x238 Jackpot .5, +0x23c Lucky .5, +0x240 Summon x.8, +0x244 Drive Converter x.5, +0x248 Damage Control .25. At its end the ability's own bit (item row u16@4).
- **Where used:** Combo Boost only on blows whose atkp byte 0x2e has the bit: the finishers 129 130 (ground, bit 0), 133 134 (air, bit 1): + ceil(blow * 10 % * swings). Element Boost: x1.2 rounded up. Defender: HP <= max/4. EXP Boost: HP <= half -> EXP x2 (0x140410a5d, struct +0x33). Draw: prize reach 120 + 125 (0x1403dc596). Second Chance 0x1403d5266 / 0x1403d6676: more than 1 HP is left with 1 (status +0x1dc bit 31); Once More (+0x1e0 bit 0) the same while movement 10..39 (being struck) plays. Berserk: only while MP comes back (0x1403c1386). MP Rage 75 * lost / max HP. MP Haste: refill clock 1 + .25.
- **Not found:** Leaf Bracer (0x72): no reader of its bit seen. Magic Lock-On, Item/Drive/Form/Summon/Combination Boost, Damage Drive, Drive Converter, Jackpot, Finishing Plus, Damage Control (needs its sstm +0x178 share): not built, they belong to parts that do not exist yet or are not finished.
- **Who gives them:** lvup sword column by level (table `*kh-learn-at*` in sora.gc), fmlv by form level (growth + Combo Plus etc.). OURS: everything learned is on, AP not counted, form levels all 1 until the Drive Forms are built.
- **Growth** (fmab, reader 0x1403e92d0, levels 0x140401680 kinds 0 High Jump 1 Quick Run 2 Aerial Dodge 3 Glide 4 Dodge Roll): High Jump 0x1403b59e0 height 235, movement 201 B003 (slot 806). Aerial Dodge 0x1403cba20 once a jump, height 145, speed 18 the way of the stick, movement 202 A160 (810). Dodge Roll 0x1403a8460 faces the stick at once, movement 209 A180 (838), travel 438 units in 24 steps, untouchable 10 steps; marks 14 at 8, 35 at 34 (falls), 2 at 36 (free), end 52. Glide 0x1403a9ae0 over 60 units: hover 208 A173 (834) speed x.9, with the stick glide 205 A170 (822), left 207 A172, right 206 A171 (outside cos .98), blend 16; speed -> 16 by .91, turn .052 a step; sinks min(3, height * .015); over at height < 10 or button let go (0x1404235b0). The roll is tested before Quick Run on the same button, so with both learned Quick Run never comes: not built until the abilities menu.
- **In Jak:** roll and glide on L1/R1 (OURS, Jak's roll button). Air speed is worked out every 2nd step (0x1403b8ac0): was every step, put right. Clips outside a fight have the Keyblade scaled away: every growth clip is packed twice (index 29-35 without, 36-42 with).
- **Camera:** he left the top of the picture in jumps because Jak's camera keeps a head 2.65 m high on screen (onscreen-head-height); Sora is 174.2 units = 3.85 m. Set to his own height. Tried and wrong: the 'launch-jump name (launcher doors and the last boss read it) and the up/down-move ratios.
- **Proven on the S26:** combo of 4, finisher 18 -> 26 (40 %); EXP 44 -> 88 at low HP; Second Chance: 3 HP -> 1, the next blow kills; high jump 234.6 of 235; roll, dodge, glide by picture. Not measured: glide speed, Draw's reach, MP Haste/Rage, element Boosts, Defender, the roll's untouchable steps in a fight.

## Treasure chests (only read so far, 04:48, 2026-12-25; nothing built)
- Class TREASURE_BOX vtable 0x1405c9f28, methods 0x140402190-0x140402560. When it starts (0x140402200): its row (+0xc00) already taken (0x1403a1ea0) -> movement 0x98 = 152 and it stays open; else movement 0x97 = 151 (closed). Row found by 0x1403daea0 from the object's own number. Its type info 0x14074fec0 (set at 0x1405777f7).
- Models: F_EX030 (small, 40 KB) and F_EX040 (big, 73 KB): model 4, textures 7, block 23; movements in .mset 00A (800), 01A (800/784), 02A (1654/994): one of the last two must be the opening (check lengths); .a.us holds effect/sound, F_EX040 also a type 22 block.
- Contents: 03system.bin trsr, u16 3, u16 430 rows of 12: u16 id, u16 item, u8 kind, u8 world?, u8 room, u8 number in the room, u16 event, u16 overall number (guess from the look of the rows: check). First rows: Dark Shard, Ether, Mythril Shard, Hi-Potion, Lightning Shard, Recovery Recipe, AP Boost, Frost Shard, Torn Pages.
- Message box: TREASURE_BOX_INFO 0x1405b1b00 made at 0x140157fa0, 0x14015817f, 0x140159360; TREASURE_PRIZE_INFO 5b1b30 at 0x140158033, 0x140159412; TREASURE_EVENT_INFO 5b1b60 at 0x14015820f, 0x140158a64, 0x140159008; TREASURE_INFO 5b1b90 at 0x140159376. Layout 108 "obtained".
- Still to read: who opens it and Sora's movement for it, the reaction command, the message's steps, items kept (bag). OURS to decide: where chests stand in Jak's levels and which rows they hold; plan and mockup first.
- **HOW A CHEST OPENS (05:35):** 0x1404025c0(chest, Sora): chest plays 153 (= 02A, opening), Sora plays slot 252 OF THE CHEST'S OWN .mset (0x1403c6cc0), item given at once by 0x1403a1e80 (its row +0xc00; no row -> 0x1403a19c0(8,0,0)), then 151->... taken = 152 (01A, open), closed = 151 (00A). +0xbf8 of the chest = 1 when it has a row: then no blend and 0x1403d9fe0(Sora, chest, 0x4002, 1) + 0x1403db2f0; without it blend 8. Taken flag = bit table 0x1409abc5c, number = u16 at +0xa of the trsr row (so that column IS the flag number).
- Slot 252 is type 20 (a BAR in a BAR) `AZ10` small / `AZ50` big: part 0 Sora (228 bones like his own movements), part 1 the Keyblade, part 2 (small only) a second blade. Small 60 sixtieths, big 180; the small chest's own opening 74, big 180.
- Marks: small Sora 53 -> 19(1); Keyblade sound 47 at 1, 34 at 28; blade hidden/shown range k12 0..23; chest: effect 0 at 34 (k 1), sound 22 at 28. Big: Sora sound 309 at 2, face ranges; blade sounds 55 at 26, 56 at 62, 34 at 104, k12 25..64 and 94..104; chest effects 0 and 1 at 0, sound 35 at 104.
- Printers: E:\kh2-work\tr1.py (which rooms), tr5.py, tr6.py (marks).
- **No blink:** KH2's timer after a blow (+0xd70: 80 sixtieths 0x1403d6344/0x1403d6b98, roll 0x1403a8495) is only read by the damage code; Jak's blink taken off him (`kh-flags`). **Upright:** 0x1403b6420 keeps a heading only; Jak's lean with the slope taken off (except on rides).
- **Corrected:** chest +0xbf8 = 1 when its .a.us holds the camera script "00" (type 22): that is the BIG chest; only then Sora is fastened to the chest (0x1403d9fe0) and stands at (0, 0, +180) of it turned back at it (rp block), front of the chest = +z. SMALL: he stays where he stands, blend 8, and mark k22(15) over steps 0..12 turns him 15 degrees a step to the chest. Zone: collision row type 5, circle 150 round the chest, reaction 0x20. Body of the chest: small radius 50 half height 30, big 80 / 30-40.
- Caller of the opening: reaction code 0x1403a8cc8. Still open: the reaction's text id ("Open"?), the message box steps.

### Treasure chests in Jak (built 05:00-06:00, 2026-12-25, S26 tests ch3, it1, bg1-bg4)
- Models kh-chest (F_EX030) and kh-chestb (F_EX040); Sora's clips 43 (slot 9030, 60 steps) and 44 (9040, 180). Circle within 150 units opens. Small: message 60 steps later (0x140159550), layout 79, 100 steps, picture ipic 6. Big:
  KH2's own screen TREASURE_EVENT_INFO 0x140158ee0: layout 77 (loop from 90), step 0x140159ae0 (30 steps before a button counts), words 0x140159210, layout 78 when it closes; here it opens at step 180 and closes on circle/x from 210; 20 steps wait so the closing press does not swing.
- Contents: trsr kind-0 rows with item types 0, 1, 0xe, 0xf, 0x10 = 271 rows, 55 things; big rows 28 53 56 59 67 68 111 114 158 243 268 269 270. OURS: chest n = n-th start point over *level-load-list* (76 places); opened chests and the 55 counts stand in the purse beside Jak's save, never in it.
- NOT ported: chest sounds (small: Keyblade 47 at 1, 34 at 28, chest 22 at 28; big: Sora 309 at 2, Keyblade 55 at 26, 56 at 62, 34 at 104, chest 35 at 104), chest effects, the big chest's camera script, "Open" words, using the items. Sweep of all places: `night\chestsweep.sh` (goes on where it stopped), result `night\chestsweep.txt`.

### Guard, Counterguard and the ability swings (built 06:00-06:20, app 65, S26 tests gd1-gd3, cg1-cg3, cb1, mv1)
- Everything of ptya set 1 comes from `E:\kh2-work\swinggen2.py` -> swing2.txt (24 movements: rows of 22 numbers, up to 5 blows each, travel, the choice table in KH2's own order, bonuses) and swing-snd.txt.
- Choice 0x140402c50: first row allowed (0x140402750: ability, air bit 0, finisher bit 2) and in range (0x1404027f0), not the movement playing; else its `sub`; else row 5 / 9. Type 0 rows only by command.
- Guard 0x1403a9c70: row 0b, movement 173 = A322 (60 steps, free 52), blade live 6..37 with atkp 161 (type 2, 120 degrees each side, self 1); meeting 0x1403d61e0: turns to the other, push 200 (a tenth a step, less a tenth), movement 42 = A321 (70, free 40), untouchable 80 steps. Attack in it = Counterguard (row 27, 0x1403a76d9).
- KH2's square in a swing (0x1403a8389/0x1403a9950): Finishing Leap 25, Upper Slash 0c, Horizontal Slash 26, after a hit and at mark 11 or 50. Combo Master 0x1403d7204: chain without a hit.
- OURS: L1/R1 = square; Sora wins his n-th story bonus (bons) with the n-th power cell, Guard with the first; the attacker held off stands 40 steps. TEST switch `*kh-all-skills*` is #t: must be #f before he gets it as finished.
- Seen: guard holds off a babak at steps 6 and 7; every new movement plays and ends (rows 9-16 one after the other). Left out: Retaliating Slash (needs KH2's blown moves), Magnet Burst (needs its pull).

### When a blow lands (his words 06:16: "attacking amtiomtion dont seem like they land then monster diees"; apps 66, 67)
- Cause: our monsters were only frozen for 40 steps. KH2 does four things: the spark 0x1403d13a1 -> 0x1403d3dc0 (the weapon's own effect pack, element marked 1 << (fx - 1); W_EX010: 1 = blow, 2 = heavy with a ring), the sound atkp +0x1c, the reaction 0x1403d2eb0, the push.
- Reaction class 0x1403ced30, table 0x1403ced80 = 1 2 3 4 5 3 4 3 4 3 4 1 3 14 4 3 4 3. Class 3: turned to the striker or its back (0x1403d3840), staggers, push = s16 +0xc (0x7fff = 200). Class 4 = thrown; too heavy: pushed 8 * length of (+0xc back, +0xe up), 24/40 when both 0 (0x1403ceab0): Jak's monsters get this one.
- Spark: khfx/KEY_10.mag = W_EX010's pack with its unused effect 0 pointed at the second data sheet. Programs 63 RandFV (0x1404c2610) and 183 KeBornRnd5 (0x1404d4ea0) ported. The program table: names and functions, 80 bytes a row, e.g. 0x7781b0 in the file = 63.
- Stagger `kh-struck`: 40 steps (M_EX500's own A024); Jak's art has none, so OURS: the first 8 frames of the monster's own death movement and back.
- Sounds: the Steam copy's bank `se/obj/se500` beside obj/W_EX010.a.us (`hdsnd.py` reads such parts, `sndpack.py` makes khfx/se500.snd). Number n of mark 8 / atkp 500000 + n = sound n. Played by the engine (`game/sound/khsnd.h`, mixed in player.cpp), called with pc-kh-fx word 0 = 9.


## Morning of 2026-12-25: feet, starts, swimming, who hurts him, bosses, the menu
- **Feet that grew and shrank:** the DRAWN model on the phone was older than the movements (another skeleton: 11 bones of the right leg off by one). `E:/kh2-work/skelcheck.py` compares both; `night/khtry.sh` refuses when they differ; `night/drawsora.sh` pushes a new drawn model.
- **KH2 Motion.fd = (start, end, 30, return):** key times count from 0, a movement begins at its start and goes back to its return. Starting at 0 gave a frozen landing and jump. Now in motion.py, rig.py, pack.py (`loop-at.txt`) and `*kh-loop-at*`.
- **Swimming:** KH2's Sora has none. KINGDOM HEARTS' own (xa_ex_0010.mset 45 tread, 46 swim, 47 fast, 48 dive) carried onto KH2's Sora by swim.py. Seen on the S26: swims, dives, comes up, treads water.
- **Who hurts him:** only a monster that charges, attacks or jumps; not one that stands, beats its chest, wanders or is staggered (`kh-attacked`). Seen: one charge = 3 HP, then seconds beside him without a loss.
- **Bosses (`ed-boss.py`):** KH2's bosses carry 0 EXP and give a bonus (00battle bons); commonest for Sora is 5 HP. Dark Plant, Klaww, Snow Ram, the last robot: +5 HP most and one whole level (OURS), once ever each (spare word 19 of his own save). NOT yet tested on a real boss.
- **Levels for the gang:** lvup has a table each for Donald (2) and Goofy (3); all get the same EXP. plrp start: Donald 18 HP 100 MP, Goofy 28 HP 100 MP.
- **The OASiS menu:** `levels/oasis_menu/oasis-menu.gc` (rows), KhUi.cpp `menu` (drawing), `menusheet.py` (letters and banner, sheet 'menu' in kh2ui.bin). L3 opens, D-pad, X, circle back. Needs app 68.
- **Donald and Goofy (ready to build in):** one-bone spine chain added to rig.py (joint -> child with constraint 0); `mate.py donald|goofy` packs model, weapon and 22 movements; weapon bone = where the right hand's fingers fork (131, 101). Behaviour scripts printed: `donald.bdx.txt`, `goofy.bdx.txt` (bdx.py follows action tables now): target distance < work+48 attack, < work+52 short, else long; leaves when farther than work+56 (+60 off screen) from Sora and appears beside him again. Entry type 23 of the .mdlx (64 bytes, then 20 a row) is NOT a list of actions as first written here: it is the body's collision shapes (kind, bone or 0x4000 = the whole body, offset x y z, then sizes: Donald 50/35/35, Goofy 80/45/55). Which attack is chosen in btl_normal etc. is still to be found.
- **Where the partners' moves are chosen: `FriendPersonality@kn`** (table 0x1405b4148) with a version per member; found by KH2's own class names with `code\rtti.py <text>` (every class name -> its functions; -l lists). Partner classes: PARTY 0x1405c6918, FRIEND 0x1405c5b60, Friend@kn 0x1405b3880, SUMMON 0x1405c8200, SORA 0x1405cba28. `btl_normal` etc. in the scripts are only names of a shared header.
- **Depth in the water:** Jak's water holds the feet `swim-height` under the surface (1.8 m default, 2.0 m at Sentinel Beach: measured). `ed-lift.py` lifts Sora by the difference. Treading water in Kingdom Hearts' own movement still leaves the bottom of his head .13 to .47 m under (measured), so there he is lifted .25 m more: OURS, KH1's water line is not in its files. The rest of his sinking and rising far out is Jak's own sea: its height for swimmers moves -1.1 to +.66 m (ocean-get-height, logged) while the drawn sea looks nearly flat; Jak himself, filmed at the same place (sw11), goes under to his hat the same way. Settled, left alone. Good copy: E:\kh2-work\sora-swim3-good.gc.
- **The menu's Jak/Sora switch works both ways** (mn2 on the S26). `scantext.py <text>` searches all of KH2's small files for a text (about a minute).
- **KH2's partner thinking, FOUND (2026-12-25 07:1x):** in the program at 0x14071d800: offsets of 19 blocks, one per member (`python E:\kh2-work\friend.py <n>...` prints them). Block head: floats/ints 0 200 160 240 200 1000 ... (following distances, being read), then +0xa0 the number of moves, +0xa4 where they start; a move is 128 bytes: id, movement number (151 = A300, 152 = A301, 181/182 = A330/A331), 0, 0, nearest, farthest, lowest, highest (KH2 units), 1 = in the air. Class FriendPersonality@kn uses it (made at 0x1401b0d60, block number at partner+0xe08).
  - Block 0 = DONALD: A300 0-200, A301 0-180 (height -100..150), air A330 0-150, A331 0-130 (100..385), Fire (57) 0-350, Blizzard (58) 250-750, Thunder (59) 0-500 (-500..1000), Cure (60) when HP < .4. Head: .1, 800, 1200, 6, 60, 6, 180, 1200, 100, 1000.
  - Block 1 = GOOFY: A300 0-220, A301 0-300, air A330 0-100, A331 0-80 (100..385), 92 0-500, 93 250-750, 94 0-500 (Tornado, Blade, Turbo in some order: read by strike). Head: .5, 800, 1200, 6, 60, 600, 900, 1200, 100, 1000.
  - All heads start 0 200 160 240 200 1000 three times (one row per attack setting?): the meaning of each head number is still to be read from the code that uses it, not assumed. Blocks 2-13 are the world members, by movement and strike; 14-18 have no moves.
  - **Following, read from the code (0x1401b42a4 and 0x1401b6444):** a gear g at partner+0xe14, 0 stand 1 walk 2 run. Farther than max[g] -> g+1 (up to 2), nearer than min[g] -> g-1 (down to 0). Head pairs (min, max): stand 0-200, walk 160-240, run 200-1000 (first row 0x00, second 0x20, third 0x40 chosen by two flags; third has stand 0-0); doubled when the leader's kind is 3. Speed walk = +0x128, run = +0x12c (prty 2 and 8), standing 0. The distance is to his place in the formation (0x71d760, vectors), not to the leader.
  - **Choosing (0x1401b3aa0):** every move whose own check passes (nearest, farthest, lowest, highest) goes into a list of at most 32, one is taken at random; the last three are kept at 0xed0-0xee0 so they are not repeated.
  - Head, read from its users: +0x68 (800 Donald, 800 Goofy) = how far he sees an enemy (0x1401b69c6 and others); +0x6c (1200) = loses it when it is farther than this from him; +0x88 (1000) = or farther than this from the leader (0x1401b3420). Leader-side places: 0x723b90 = (+-0.86, .51) times (160 - half the body's width, at least 1), see 0x1401b25f0.

- **Donald and Goofy, first version (2026-12-25 07:21):** `levels\party\party.gc`, made by `E:\kh2-work\partygen.py` from `party.tpl` (edit the .tpl). From KH2: places (.86/.51 at 160 less half the width, turned with Sora: ahead of him, 60 degrees to each side), gears 160-240, walk 2, run 8, turn 15 degrees a step, sight 800, lost at 1200 or 1000 from Sora, four blows each with their marks (W_EX020/030.mset), power rows 151-159 (65, 50, 50, 65 | 65, 50, 65, 65), balls on the weapon, wait 6-60 steps, own strength by level from Sora's EXP (lvup). OURS: closes in to 60, steps of 40, never walks off 400, comes back beside Sora when farther than 1000, gone while Sora rides or swims. NOT yet: magic, Goofy's Tornado/Blade/Turbo, being struck, their HP, Limits, voices, fading.
- **Memory (2026-12-25 07:23):** Sora + Donald + Goofy did not fit Jak 1's global memory (the last load got address 0, crash in link_begin). Engine: 16 MB more out of the empty gap before the debug heap (`game\kernel\jak1\kmachine.cpp`, OASIS_MORE_HEAP), app 69 and later. A mod with the partners needs app 69.
- **Where the scenes of Limits and summons are:** 00battle.bin `limt`, 31 rows of 64 (file, who, command number, name text): KH2 plays `limit/us/<file>.bar`: donald, donald2, goofy, goofy2, trinity, auron, beast, mulan, aladdin, sparrow, simba, jack, tron, riku, peterpan, stitch, chickenlittle, genie_brave/wisdom/master/final, sonic_rave, last_alcanam, strike_raid, ragnarok. `sumn`: 4 rows (command, item, object, ..): 0x1bf Chicken Little, 0x59 Peter Pan, 0x58 Stitch, 0x132 Genie by item order (to be checked).
- **Drive Forms' own movements:** `obj/P_EX100_<BTLF|MAGF|TRIF|ULTF|HTLF|KH1F>.mset` (37, 45, 52, 50, 33, 62 movements); all have slot 215 (A121).

## Donald's spells, Goofy's skills, being struck (2026-12-25 07:55, S26, pt4..pt9)
- Donald (P_EX020.bdx 2003/2571/5052/5453, his own effect pack = file 49): Fire 1163 (ball 220 x 70 round him, 50/50/125 % again after 12), Blizzard 1164 (ball 80, 250 %, 30 steps at 50), Thunder 1165 (ball 160 + egg 25 x 320, 100 %), Cure 1525 (200 % MAG, when HP < .4). Seen: Fire, Thunder. Price = Sora's (OURS).
- Goofy (P_EX030.bdx 1967/2924/3406): whirl (A400, live 50..380, 1160 25 % again 12), throw (A401 mark 80, ball 60, 1161 25 % again 16), charge (A403 live 92..330, 1162 100 % again 16, new aim every 30). Seen: whirl, charge. Price 34 (OURS). Pull strike 1188 not built.
- Body sizes: Sora 35, Donald 35, Goofy 45, Shadow 50.
- Struck: only by a monster that is attacking (same list as Sora's). A third of his health a blow, 180 steps free, falls at 0, up after 3000 steps or by Sora's Cure within 300 (all OURS: Jak's monsters have no KH2 strength). Proven: struck, fell, "up again".
- BUG 1: a monster kept only the LAST blow's number; two attackers at once struck every frame. Now one number a kind of blow (id / 100000), `kh-blow-at`.
- BUG 2: the table of monsters has 16 places; spells and skills asked about every monster in the level, the one in the fight was thrown out and came back with full health. Now distance first. Proven: 17 16 15 .. 1.
- Menu page Party: Donald, Goofy with you / resting, Heal both. Proven by picture (Donald left, Goofy stayed).

## Ledge grab, feet, footfalls (2026-12-25 evening; all read from KH2)
- **My earlier line "KH2's Sora does not hang" was WRONG.** ACTION_HANG 0x1405cd7d0 (begin 0x14040efa0, step 0x14040ee70, drop 0x14040ef40).
- WHEN: only in the jump action (0x1403cb6d1): more than 6 steps after the top, or 15 steps into a fall without a jump. Not in a glide. Antiform never (its prty +0x14 = 0).
- WHICH edge (0x14040ea20): 150 over his feet (prty +0x10), 30 higher to 60 lower (sstm +8, +0xc) = 90..180 over the feet; within 90 (body, collision row 0) + 20 (sstm +0x10); he looks toward it; 210 or more over the floor (prty +0x14).
- THERE: 90 out from the edge, 150 under it, facing it. Movement 7 (A100, slot 30, loops from step 110). Stick UP (raw y, 0x1403a90bb) = movement 8 (A101, slot 34, 30 steps, root 200 up / 110 forward), then falls 50 onto it.
- In Jak: `find-edge-grabs!` wrapped (KH2's box and times, Jak's search for edges and room), `target-edge-grab` wrapped, new state `target-kh-climb`, moves 67/68 (Sora's own art, in every form). Jak's `target-compute-edge` (logic-target.gc:900, every frame while the flag edgegrab-cam stands) pulled him to JAK's hands and dropped him after 0.5 s: does nothing for Sora now.
  The jump button lets go: OURS (KH2 has no button for it). Edges Naughty Dog marked `noedge` stay closed to him.
- TEST TRAP: `(send-event *target* 'jump a b)` needs its third value (#f = no surface); without it Jak reads garbage and crashes in surface-mult!.
- **Feet sliding:** `(ja-num-frames 0)` IS the last pose (one pose was left out at each loop: 8 units of slide for Sora, 15 for the friends); `(ja-done? 0)` is always #t with our own stepping: use `(sora-over?)`.
- **Sound numbers = bank * 1000 + n** (0x14040e0a9). Bank 0 = `se/se000.win32.scd` (299 roll, 300 walk, 301 run, 303 jump, 304 climb, 308 hang), 500 Keyblade, 999 = se999 (19 Aerial Dodge). A sound row with flag 0x10000 at +4 has its (track, audio) pair at +64, else +16.
- **Footfalls** (mark 2, 0x1403b4fc0): bank * 1000 + 16 * floor + kind; kinds 0..3 run and 4..7 walk take turns, 9 off, 10 down, 11 high jump. Bank per room: `12soundinfo.bar`, 24 bytes a room, +0xe Sora, +0x10 Donald, +0x12 Goofy.
  Floor = byte 0 of the 16-byte collision face (COCT section 3); names by where maps use them (`E:\kh2-work\floors.py`): 1 stone, 2 rough rock, 3 earth, 5 sand, 7 wood indoors, 8 planks, 10 grass, 11 leaves, 13 shallow water, 15 snow, 16 metal, 18 carpet, 23 Space Paranoids.
  Tools: `steppack.py` (sounds -> khpax/se500w.snd), `ed-steps.py` (mark tables and kh-mark). Which KH2 floor answers which Jak material: OURS.

## Items in battle (2026-12-25 evening; read from KH2, built, PC tests pi1-pi3)
- KH2: movement A110 (slot 38, 50 steps, our move 69). Marks: ground only, next command from 26, sound 305 (bank 0) at 10, voice kind 3, mark 6 at 18 = the item is let go (0x14040dfe7 -> 0x1403f6790).
- Task 0x1403f6b40: effect 0 of `00effect.bar` (one type-18 entry, ours = khfx/ITEM.mag, file 58) at his joint; 30 steps later effect number = item row +6 (1 Potion, 2 Hi-Potion, 3 Ether, 4 Elixir) on the target,
  and healing 0x1403c4ab0: max * param(+4) * (100 + Item Boost) / 10000, rounded up. Potion 40, Hi-Potion 60, Ether 100 MP, Elixir 255 both; 5 and 6 (Mega) for the whole party.
- The list: window kind 2 ITEM (51 head, 48 chosen, 50 row, 49 last), one row for each item place (plrp: Sora starts with 3), no counts: KH2 draws none.
- OURS until the pause menu's Items page: the places fill themselves from the bag (one of each kind first, then more). Circle closes the list. Grey only when he has none, or in Antiform.
- A forms' own item movement is not looked up yet: in a form he plays Sora's.
- Trap met: a Potion seemed to heal to full. Donald had cast Cure on him in the same half second (`[party] Donald casts 3`): both heals are right.

## SHORT CUT panel, L1 held (2026-12-25 evening; read from KH2, built, PC tests sc1-sc3)
- 0x14015df90 draws list kind 5 in the command menu's own place: x 28, head y 388 - 22 * rows, layout 65; rows 22 apart. The maker 0x1403f2f30 always makes four rows from the save's four shortcuts
  (0x1409acfa8, u16 each) and numbers them 1..4; layouts 0x140718330: 1 circle 67, 2 triangle 69, 3 square 68, 4 cross 66. So from the top: circle, triangle, square, cross.
- Word 0x14015aab0: 25 back, the button's picture, 2 on, the name. TRAP: these four layouts have their first animation at x 10 (others 0) and the word starts from there; without it the button stood beside the one in the row's picture.
- White, grey (0x80646464) when it can not be cast. Which spell is on which button is still OURS (Cure on triangle, Thunder circle, Fire cross, Blizzard square) until the Customize page is built.
- Items, final proof (sc2): Potion 1.0 -> 2.2 of 3 = 8 of 20 = 40 per cent.
- Each world of KH2 has a command menu look of its own (bb0command.2dd, tt6, he1, lm0, wi0, lk0, hb2, nm0 ...; list 0x1405b1710): to be used when KH's worlds are joined.
- PC tests: read `D:\oasis-jak-pc\data\log\<newest>`, not the program's own output: that one stops early.


## Poses come from KH2's OWN code (2026-12-25 19:0x, his order U62 "compare one to one")

- KH2's pose routine: evaluate 0x1401d2c80 (class table 0x1405b4958, maker 0x1401d2610), joint loop 0x1401d3b80, formulas 0x1401d9950, curves 0x1401d30c0. Called with (movement object, pose object, root matrix, time in 1/60 steps, 0, 0). Pose object: +0x20 the model (its table's 7th entry hands out the 64-byte bone rows), +0x30 sizes, +0x38 turns, +0x40 places, +0x48 matrices seen from the parent, +0x50 matrices in the world.
- `E:\kh2-work\truth.py` lays a copy of KH2's program into Python's memory and calls that routine: `Own(model, movement).solve(t)`. `rig.py`'s `solve` uses it since then; the old hand-written solver stays as `mine()` for comparison only.
- What it showed (`trueall.py`): the hand-written solver was right standing (0.4 units) but up to 30 units / 150 degrees off on single bones in the swings (63 of 64 land movements had something), forms worse (Antiform 128, Final a182 170). Skin (`skinchk.py`): Sora up to 59 units, Donald 39, Goofy 66 (his shoulder). Now: Donald 1.5, Goofy 2.3, Sora 7 and the forms 6-10, those only at fingertips that share a joint.
- At exactly time 0 KH2's repeating curves give their END value; its own blend hides it. Poses are asked .002 of a step after it.
- Jak's engine has room for 100 moving joints (`joint-work` tq-acc in anim/joint-h.gc), so 13 of Sora's small bones ride on a neighbour. That list is settled in `jak/sora-fold.json`; `pack.py --fold` chooses anew (then every joint number in sora.gc moves!).
- In the game: `parade.py on`, build, run, `paradecheck.py <log>`: every movement played once, joints written down, compared with KH2.

## From one movement to the next (2026-12-25 19:1x; read from KH2, built, played on PC and S8)
- Setup 0x1403c8a40, step 0x1403c67a7, weight 0x1403c6b90: with a blend b a counter starts at 2 and goes up 1 a step; the picture is counter/b between the kept old pose and the FIRST pose of the new movement. No travel and no marks meanwhile; at counter >= b the movement runs from start + (counter - b). So it begins b - 2 steps late. Ours: `kh-mix!` + `hold`.
- 0x1403c6dc0: walk (1) and run (2) into each other: start = fmod((t + 1 + blend) / old length * new length, new length). Ours: `stride?` in sora-play.
- 0x1403c88c0, NOT BUILT: asked for idle (0) while the mode goes from calm (0,1) to battle (2,3) or back, KH2 first plays movement 6 (A010) of the new mode with blend 0: entry 24 (mode 0 = with the Keyblade, 26 steps) draws, entry 27 (mode 3 = without, 70 steps) puts away. Their marks 's19' (0x140424c60) are the weapon's lights.
- Drawing order: a skeleton group with `:texture-level 2` needs `:sort 1` or its own shadow is stamped on it.

## KH2's enemy gauge (dk::GAUGE_ENEMY, vtable 0x1405b21e0; read 2026-12-25 19:2x)
- Setup 0x140182dd0, numbers 0x140183640, a blow 0x1401832a0. 200 HP a bar, 1 dot a point, to the left from the corner. Layouts of `zz0field.2dd` 'gaug': 38 corner with HP, 39 back, 40 left end, 42 faint length of the full bars below, 41 the lost part (fades in 90), 43 the HP, and for each bar behind it (16 at most, 11 apart) 45 empty, 44 full, 46 lost.

## Movements that carry him up or down (found and built 2026-12-25 19:45)
- KH2 mark 3 = +0x18c bit 5 = no floor and no gravity (0x1403ba9a0, 0x1403ba1e0, 0x1403ba098, 0x1403b957d); the movement's root height (ty, rootmove.py) moves the ACTOR, his pose has none of it. Rows: Sora A167 (150 up at the end), Valor A154, Final A154 and A183 (400 up, then 300 under where it began), Anti A155 and A183.
- What was wrong: his body flew alone, camera, shadow and hits stayed, and he snapped back at the end (A167 even went up twice). Now `pack.py` takes ty out of the pose, `*kh-lift*`, `*kh-lift-row*`, `*kh-lift-from*` in sora.gc carry him (`ed-lift.py`). Foes keep it in the pose (`LIFT=0`).
- Travel tables are 200 steps long now, not 118 (Final A183, Anti A152 A153 A182 A183 went on after that).
- Single collapsed steps: KH2's aiming at a stretched arm gives two axes of size 0 at single steps (Master A183, 10 steps). `truth.py` then takes the pose a hundredth of a step beside it.

## Calm and battle (2026-12-25 19:50)
- A caught or staggering enemy still counts as one that noticed him (`kh-noticed`): battle went off and on with each blow of a friend.
- Standing up from one mode into the other plays movement 70 (draw, entry 24) or 71 (put away, entry 27) (`*kh-drawn*`, sora-choose); the Keyblade plays its own (`*kh-key-at*` 7). Forms have only entry 24: not built for them.
- Jak's heart, eco ring and small count are sent off each frame while he is Sora (`kh-jak-hud-off`): they slid over KH2's gauge on L2/R2 or a changed number.
## Compared again after the last repack (PC, 2026-12-26)
`parade.py on 0 71` with `paradecheck.py`: 65 of 72 movements. NOT compared, because the checker leaves them out: the four swimming ones (KH1's, not in KH2), chest, chest-big and climb (placed another way). Sora's joints in the running game against KH2's own pose program, worst joint .2 KH2 units (about 3 mm), mean .09. This is poses only: the change from one movement to the next, timing in play and the Drive Forms were not part of it.

### Fighters' own effects, and the light cycle (READ 2026-12-26, 23:10)
- **Mark 1 of a movement** (60ths, number; table 0x14040e42c, handler 0x14040deba) starts the first element of the fighter's own `.a.us` PAX whose word +2 is that number (0x1402c6b30). Element, 80 bytes from 16: +0 effect, +2 number, +5 fade byte, +6 joint, +16 flags, +20 wait, +24 sound, +28 place, +40 turn, +52 size. Flags: 1 follows the joint, 2 only where it was at the start, 4 place without turn, 0x40 fades over byte +5, 0x80 its round runs out, 0x200 ends with the actor, 0x10000 ribbon between two joints. A new movement ends the old one's (0x1403c8a40 -> 0x1403c7300).
- Joint numbers from 0x4000 (0x1403b50f0): 0x4000 the actor, 0x4001/0x4009 collision row of kind 1/9, 0x4002 his foot, 0x4003/4 tips of the right/left weapon, 5/6 their roots, 7/8 half way; 0x8000 a named joint.
- Built: `E:\kh2-work\khfx.py` + `fxbake\k2\bake3.cpp` -> `D:\oasis-kh\kh2\fx.json`, `fx\f\*.kfz`; Minecraft `client\Effects.java`.
- **Light cycle** = action class YS::ACTION_LIGHTCYCLE (0x1405cdd00). It moves by `prty` row 54: walk 12, run 50 (Sora's row 1: 2 and 8), turn .262, keep .95. Asked speed goes in with .8 (0x1404215d0). Hits a wall (0x1404216e0): way against wall under -.866 (within 30 degrees of head on) = event `dead_crash`; else half the speed is lost. Movements 0x97 / 0x98 = leaning to one side / the other, 12 frames over. Actions 0x3e0, 0x3e1 = the crash and the scrape of the AI's (or second) form. NOT READ YET: its Attack, Charge and Guard, the course's walls that close, its health and time.
- **A model's HD pictures** (khglb.order): picture part -1 = several sets (Hades calm/burning); bit 30 beside bit 29 on some places. 104 models had wrong or doubled pictures before (Hades wore flames); mended 23:00, old ones in `D:\oasis-kh\kh2-before-sets`. **s&box and Garry's Mod still have the old ones** (names: `E:\kh2-work\ordnames.txt`).

### Guard's meeting table and lock-on, read 2026-12-27 (used in Minecraft; Jak still has the older numbers)
- **Square** 0x1403a8389: in a swing that struck, ptya rows 0x25, 0x0c, 0x26 in that order; else Dodge Roll with the stick pushed and the growth ability; else Guard. (Dodge Roll: movement 209, built in Minecraft since 2026-12-27, Grow.java.)
- **Which blows meet** 0x1405c5e98 [type][type]: guard (type 2) meets type 0 only; Reflect (3) meets 0 and 1; type 0 meets 0, 2, 3; type 1 meets 3. Of KH2's blows: type 0 4,199, type 1 783, type 2 365, type 3 200, type 4 20.
- **Sora** 0x1403d61d0: turns to the other, pushed back 200, movement 42 (slot 168) 70 steps, free from 40, untouchable 80. Attack from there = Counterguard (row 0x27).
- **The foe** 0x140411060: its blow's own +0x13 == 2: it goes on. Else its movement +0x15 (140-143) and pushed back by +0x16 (below 0: 50). The "40 steps" in Jak was OURS and is wrong.
- **Lock-on** 0x1403dcd70: sstm +0x4c = 1200 (R1 and switching), +0x50 = 1500 (lets go). Jak's 650 / 2000 were OURS and are wrong.
- **Whom he means by himself** 0x1403be4b0, plyr row 1: flat distance less its radius up to 300, 435 up, 50 down; weight (flat + |dy| * .4) * ((1 - cos) / 2 * .75 + .25), the least wins. Switching 0x1403bd460: smallest turn that way within 1200.
- **Marker's size** 0x14017c630: .4 + .00001 * depth, between .5 and 1. What the depth holds is not proven (0x140166a20 gives the raw third number of the screen matrix); taken as cm it is .5 everywhere he can lock on.
- OURS in Minecraft: blows of games without a KH2 row count as type 0; Minecraft's own monsters are held off wherever a shield would hold them.

## When a blow lands (KH2, read from the exe 2026-12-27; built in Fighter.java; where older lines here differ, this counts)
- Four things: the spark (0x1403d13a1 -> 0x1403d3dc0, number at atkp +0x2e), the sound (+0x1c: 500000+n), the reaction (0x1403d2fe0, 0x1403d2eb0), the push.
- The kind (+0xa) picks a class from the table 0x1403ced80: 1 push only; 2 staggers on the ground, no push; 3 staggers and is pushed (in the air movements 14/15); 4 thrown (16 from the front, 18 from behind, then 17/19 lying and getting up); 5 held (not read, thrown instead: OURS).
- On the ground 10/11 from the front, 12/13 from behind; which of the two hangs on +8 (table 0x1403d4498, not checked byte by byte). Push: a tenth of what is left each step. My old "stagger after 25 % of HP" was invented and is gone.
- Growth abilities' numbers: fmab, read at 0x1403e92d0.
