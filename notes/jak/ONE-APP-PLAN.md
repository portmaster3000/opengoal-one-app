# One phone app for every port: plan (2026-12-30)

His words: "i wanna build all are apk ports into open instead of each having there luancher and apk i wann build them into
the open goal it side like this"; "we can reodo it so all the game auto install inside opengoal as a master luincher for each
game instead of having 15 icons lol minus wreckfest that was a mistake". His mockup: `pictures\HIS-MOCKUP-one-app-hub-2026-12-30.webp`.
The long text he pasted with it is another AI's advice: weighed here, not followed as orders.

Status: PLAN. Nothing built.

## What his mockup shows (the design to build)
- Top bar: OpenGOAL mark, "Launcher phone 1", "Tooling v0.4.3", clock.
- Left: a two-column list of game tiles that scrolls; Settings and Help pinned under it.
- Right: the chosen game's logo, name, play time, PLAY, Scene Selection, Features, Advanced, gear. Backdrop changes with the game.
- Tiles in it: Jak 1, Jak II, Jak 3, Jak X, FFX, Ratchet, Azkaban, Kingdom Hearts, God of War, Sly 3, SOTC, Okami, HP 5, GTA III,
  Hit & Run, Tak, MODS. (Wreckfest: his mistake, left out.)
- Rule kept from his earlier order: the page fills the screen and is never cut off.
- A tile is shown only for a game whose port really exists on the phone or can be installed; no dead tiles.

## What exists today (read 2026-12-30)
- Jak app `com.oasis.jak.next` (project `D:\oasis-jak-android`): the OpenGOAL-style launcher (launcher.html + LauncherActivity),
  engine `libmain.so`, GameActivity already in its own process. Four games' data in the app's own folder.
- One separate app project per other port on D: `oasis-deadlocked-android`, `oasis-ffx-android`, `oasis-kh-android`,
  `oasis-hp3-android` (Azkaban), `oasis-hp5-android`, `oasis-gow-android`, `oasis-gta3-android`, `oasis-okami-android`,
  `oasis-simpsons-android`, `oasis-sly3-android`, `oasis-sotc-android`, `oasis-tak-android`. Each has its own package name,
  own launcher, own native library, own data and saves in its own app folder. State of each: `ps2-android\HANDOFF.md`.

## The best path (OURS), in three stages, each one usable and reversible
### Stage 1: the hub page, starting the apps that exist (days, no risk to any port)
- The Jak launcher becomes the hub: his sidebar, all tiles, pinned Settings/Help, per-game right-hand card.
- A tile for another port starts that port's own app straight into its game (skipping its launcher).
- Nothing about the other ports changes, so nothing can break. Icons: still many. This stage proves the hub design.

### Stage 2: one APK (the real merge), one port at a time
- Each port's engine goes into the hub APK as its own library with its own name (`libjak.so`, `libffx.so`, `libdeadlocked.so` ...),
  and its own game Activity in its OWN PROCESS (`android:process`), ended when the game ends. That is the "swap the disc" reset:
  no leftover sound, graphics or memory from the last game. (The Jak game already works this way.)
- Why a process and not unloading the library: Android does not promise to unload a library or reset its globals.
- Per port: Java package and native names made unique, its settings pages moved into the hub's Settings, its saves and data
  COPIED from the old app's folder into the hub's (`files/ports/<game>/`), compared file by file, old app removed only after
  he has loaded a save in the hub and says so (as done for the Jak app tonight).
- Order (OURS): the ports that are furthest along first: Deadlocked, FFX, Kingdom Hearts, Azkaban; then the rest as each is finished.
- Check per port: Jak X -> that game -> back -> Jak X again, no black screen, no doubled sound, memory back to the hub's.

### Stage 3: games install inside the hub on demand
- The APK holds NO game data (so it stays small and installs anywhere). A tile that is not installed shows INSTALL.
- INSTALL streams that game's data pack to a staging file on disk (never into memory), checks its hash, unpacks beside the old
  folder, swaps it in, writes a marker, deletes the staging file. Free-space check first (about twice the pack).
  A broken download never touches a working game.
- WHERE THE PACKS COME FROM: **his own PC or his own storage, not GitHub.** See below.

## What will not be done, and what replaces it
- **Game data on GitHub (even a private repo): no.** His own rule for that repo says never game data in it, and the AI does not
  upload game files to an outside service. GitHub also limits a release file to 2 GB.
- Instead (does the same job for him): the PC serves the packs on his home network or over the cable
  (one button on the PC, "Phone packs"), or the packs sit on a USB stick / SD card / his own home server. New phone = install
  the one APK from his private GitHub (code + APK only, as today), then tap INSTALL per game while at home.
- Packing every game inside one APK: not done. Fact check of what he read: it does not cause a "memory leak"; what goes wrong is
  size (an install needs free space well above the APK's size, and one changed game means the whole giant file again).

## Open points to measure, not guess
- Whether two ports' native libraries clash on names when both sit in one APK (they load in different processes; check anyway).
- Each port's data size on the phone and the size of its pack.
- Hub memory while a game runs (the hub's page should let go of its pictures and music).

## Order against the other open work
His open orders tonight, oldest first: Jak X sound/movie (done, waiting for his ears), frame smoothing switch + 2K (built? see
HANDOFF), 2K OLED mode, the remade look (`REMADE-LOOK-PLAN.md`), this hub. Stage 1 of the hub is small and can go next to the others.

## State 2026-12-30 23:0x
Stage 1 done and on the S26. Stage 2 done for Azkaban (inside, old app removed); recipe and the folder-owner trap are in `HANDOFF.md`. His later words changed two things: no per-game launcher at all (button removed),
and old apps are removed as each game is proved inside. Settings pages for the moved games still have to be built into the hub.
