# The remade look for the four Jak games: plan (2026-12-30)

His order: "start are own project sandover for each game epxact for the frist one there one all ready done just have to make
it work on for the frist and and make other for the other 3 do mock up plans and check the best paths for each and make sure
grasss doenst end up where it should i want grass add real water lighting stuff like that but never guess read files so you
dont guess where grass should go". Before that: "build on open goal pc port for now ... but make sure it can also work on my phone".

Status of this file: PLAN. Nothing in it is built. Each fact has its source; choices of ours say OURS.

## 1. What Project Sandover is (read from its own pages, 2026-12-30)

- github.com/bouzou4/project-sandover, ISC licence, fork of OpenGOAL (merge base `76e8eeca3`), **Jak 1 only**, v0.9.0 public beta
  (2026-10-16), one file `sandover-v0.9.0-windows.zip`, 418,235,093 bytes. Lighting data is built for the **NTSC-U 1.0** disc.
- Adds: shadows from sun, moon and local lights; GTAO; light from glowing surfaces; PBR (normal + roughness per texture);
  reworked water (waves, shore foam, sun glint); neighbour levels in the distance; sun, moon, stars; HDR; TAA, FSR, DLSS; VR.
- Size of the work: 37 new renderer .cpp files, 87 new and 29 changed shaders. Needs Windows 11, OpenGL 4.3 (tessellation,
  compute shaders), FP16 targets. Phones are not mentioned anywhere.
- Its data is made offline from the game's files: per-texture PBR maps (procedural: height from difference of Gaussians, Sobel
  normal, roughness from contrast, on a 4x upscaled picture), `*.canopy` files, per-level lighting files (`<level>.unbake`).
- **It adds no grass.** Nothing in the pages read says it adds any plants. So the grass part is ours for all four games.
- Every effect has its own on/off row in the game's Options, plus "vanilla rendering". Measured costs it states: tile lights 1.6 ms
  and ocean +0.17 ms at 2560x1440 on a PC card.

## 2. Where grass may go: the game's own word (read from the source, not guessed)

Every collision triangle in all four games carries a "pat" word with a **material**. The list is in each game's
`engine/collide/pat-h.gc` (`defenum pat-material`), and **`grass` is in all four** (value 7 in Jak II, 3 and X):
stone, ice, quicksand, waterbottom, tar, sand, wood, **grass**, pcmetal, snow, deepsnow, hotcoals, lava, crwood, gravel, dirt,
metal, straw, tube, swamp ... (Jak 3 and X add `forest` and others). The same word has a **mode** (ground / wall / obstacle).

RULE FOR GRASS (OURS, built only on that data):
1. A blade may stand only on a collision triangle whose material is `grass` and whose mode is `ground`.
2. Not on triangles steeper than the game's own walkable limit (number to be read from the collide code, not chosen).
3. Second witness: the drawn ground under it must use one of the level's grass pictures (texture name from the level's own
   texture pages). If collision says grass and the drawn picture is a path or stone, no blade. Both must agree.
4. Nothing inside water volumes (the game's own water heights), nothing on `waterbottom`, `swamp`, `sand`, `dirt`.
5. Proof before any install: a top-down map per level, grass triangles in green over the level, looked at by him.
   A level with no `grass` triangles gets no grass at all.
What is NOT known yet: how carefully the original artists set `grass` in each level (it drives footstep sounds, so it should be
right where Jak walks; far, unreachable ground may be marked `stone`). The maps in step 5 answer that per level.

Water the same way: only where the game has water (its water volumes / ocean and the water texture pages), never added.

## 3. The path for each game

### Jak 1: use Project Sandover as it is (PC), then carry what fits to the phone
- PC: it installs as a mod in the OpenGOAL launcher (mod list address in `jak\HANDOFF.md`). His launcher in `E:\open goal`
  is his and read-only for the AI, so: **he adds it with three clicks**, or the AI runs the downloaded release from its own
  folder on D: with our own Jak 1 data. Check first which pressing his Jak 1 disc is (lighting data is for NTSC-U 1.0).
- Our additions (Sora, cheats, scene select) live in our own tree; Sandover is a different fork. They are NOT in it. Merging is
  a later, separate job (their base commit vs v0.4.3 must be compared first).
- Grass: ours (section 2), added to their build only after the maps are approved.

### Jak II, Jak 3, Jak X: our own, in our v0.4.3 tree, one shared set of passes
The three share most of the renderer in OpenGOAL, so one set of passes serves all three (and Jak 1 on the phone).
Order = most visible change for the least cost first; each step is one switch in Options, measured on vs off before it stays:
1. **Sun shadows** (one shadow map, direction from the game's own time-of-day sun; Jak X: its track light setup).
2. **Ambient occlusion** (half size, the cheap kind).
3. **Water**: the game's own water surfaces get real reflection of sky, depth colour, shore foam from scene depth.
4. **Materials**: normal + roughness maps made offline from each game's own textures (same procedural method, our own tool).
5. **Glow**: light from the game's own glowing things (eco, lamps, lava; in Jak II/3 city lights; in Jak X boosts, lights).
6. **Grass** per section 2.
7. Sky, fog and final colour (ties into the 2K OLED mode: true black, wide colour).
Not planned: anything that needs a PC upscaler (DLSS/FSR 4), VR.

### The phone (S26, OpenGL ES 3.2, his 1 GB / never-lag rules)
- Sandover's full set will not fit as it is: GL 4.3 PC paths, FP16 everywhere, dozens of passes.
- Phone tier = the same passes written from the start to run on ES 3.2: one shadow map (1024), AO at half size, water without
  tessellation, materials only on near ground, glow as a small tile pass, grass with a hard blade budget and distance fade.
- Budget (OURS, from tonight's numbers): Jak X spends 1.3 ms of chip time per picture now, so there is room; every pass must
  show its cost in the log and the total must stay under 8 ms at 60. Memory: Jak 3 already holds 819 MB of graphics memory;
  that has to come down BEFORE the look adds anything there.
- PC first (his word), but no pass is written with a feature ES 3.2 lacks.

## 4. Mockups (not made yet)

A mockup here = a real picture from our own PC build of each game, the same view with the planned passes painted in by a
script (shadow, AO, water, grass only on the green map), side by side with the untouched picture, marked MOCKUP.
One place per game to start (OURS): Jak 1 Sandover Village beach, Jak II Haven Forest, Jak 3 Spargus / wasteland oasis,
Jak X a Spargus or Kras track. Needs: our PC build running each game on the 2K screen (test window rules), and the grass maps.

## 5. Order of work

1. Sandover release downloaded and checked (in hand); read how it wants to be run; Jak 1 disc pressing checked.
2. Collision + pat export per level for all four games (our decompiler already extracts collision; find where pat is kept).
3. Grass maps (pictures) for 2-3 levels per game -> he looks.
4. Mockups (section 4) -> he looks.
5. Pass 1 (sun shadows) in our v0.4.3 PC build, one game, measured; then the rest in order; phone tier beside each.

## 6. Open questions that only measuring answers
- Does our decompiler's level output keep the pat word per collision triangle? (`extract_collide_frags` exists; not read yet.)
- Is his Jak 1 disc NTSC-U 1.0?
- How much of each level is marked `grass`, and does it match what the eye calls grass?
- Cost of each pass on the S26.
