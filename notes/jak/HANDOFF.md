# Jak and Daxter (OpenGOAL) in THE OASiS: hand-off

Started 2026-11-20, 23:1x, on his word ("let's take a break from Mario ... let's learn from OpenGOAL Jak and Daxter, maybe we can keep the issue
from happening, maybe it will teach us more"; "it too should be allowed to render on the same tabletop and have the same features as the Mario
mods we did"). Approved since 2026-11-09 (memory jak-native-port-approved): OpenGOAL from its official GitHub, built with our changes.

## RIGHT NOW 0 (2026-12-30, 17:40): JAK X ON THE PHONE PORT (his order, verbatim)
"ohjhh sick time puase again lmmao opengoal finish jak 3 and add jak x combat racing to the opengoal lunacher now my lunacher is outdated on the s26 wich is free now i want to add jak x to my opengoal anorid port also like how they have for there lunahcer and alaso the mod docmipler and rebuilder stuff dont exist alot of stuff outisde the games are fine and one installed are done now so let p;auise and add jjak x combat racign from opengoal to my private opengaol andoird port on the s26 use there code to make it work and ill test with my own iso when i get off my usb storage"
READ AS (mine): (1) add Jak X Combat Racing to our Android port (`D:\jak-android`, app `com.oasis.jak`) from OpenGOAL's own code; (2) bring our launcher up to what theirs has now, Jak X entry included;
(3) the mod decompile / rebuild part of our app is missing (ModBuild.java is a stub): build it; (4) the three games already installed are fine, do not disturb them; (5) he tests with HIS OWN Jak X disc image
when he gets it off his USB storage. No disc image is ever downloaded.
LOOKED UP 17:42 (GitHub, open-goal): jak-project v0.4.0 (2026-12-26) "finish jak x decomp, boot fixes", v0.4.1 "Disable code decompilation for Jak X", v0.4.3 (2026-12-26) newest, jakx fixes; launcher v2.13.0
(2026-12-24) "add: support for jakx", v2.13.2 "jakx beta alerts" = it is a BETA upstream. Their README does not mention Jak X; expected disc: config folder `ntsc_v1`, serial NOT stated on the pages read.
OURS: `D:\jak-android\src` is a copy from about 2026-12-22 and already has `goal_src\jakx` (1134 files), `game\kernel\jakx`, `decompiler\config\jakx`: older than v0.4.0.
HIS SECOND MESSAGE (17:5x, with a picture of their launcher's Settings: tabs General / Versions / Decompiler / Mods / Backgrounds; kept `jak\his-reference\their-launcher-settings-1230.png`):
"and allow are lunacher to work so like there own on  anroid it can recive the update they pushout for pc but so my anroid port can get them also and you dont have to keep updating alot other also dont exist in the phone verison so i can download mods but cant decimoplie build or use alkl the other settingfs it should be able to recive pc updates and convert them to anroid freindly update"
READ AS (mine): (6) every settings tab their launcher has must exist and WORK in ours (General, Versions, Decompiler, Mods, Backgrounds); (7) the phone port takes OpenGOAL's PC releases by itself and turns them
into a phone update, so the AI is not needed for each one; (8) a downloaded mod must be decompiled / built / usable on the phone.
WHAT IS TRUE (not guessed): a release has two halves. The GOAL game code (`goal_src`) can be rebuilt ON the phone: OpenGOAL's compiler already runs on the S26 (RIGHT NOW 5: Jak 1 in 17 s).
The C++ engine cannot be built on the phone; it is our ARM library inside the APK. So "by itself" for the engine half = a job on HIS PC that takes their release, applies our Android changes, builds the APK and
puts it where the phone fetches it (his private GitHub Releases, as now). To design and prove; our Android changes to `src` must first exist as a patch set against a known upstream version (see the comparison below).
DONE 17:45-18:00 (nothing on the phone yet; the working source `D:\jak-android\src` and build `D:\jak-android\build` are UNTOUCHED):
- Their v0.4.3 is in `D:\jak-android\upstream\v0.4.3` (official GitHub, shallow clone, commit 6e5d189a).
- OUR BASE IS v0.3.9 (`jak\jak-project-0.3.9`): against it we changed 95 files of the engine source; they changed several hundred. Lists: `D:\jak-android\upstream\compare\`.
- NEW TOOL `D:\jak-android\tools\upmerge.py BASE OURS THEIRS OUT report`: carries our Android changes onto any newer release (three-way, line endings ignored). This is the first half of
  "take their PC updates by itself". Run for v0.4.3 -> `D:\jak-android\src-043`: 32 merged cleanly, 35 only ours, 24 we added, 7 CONFLICTS settled by hand (report `upstream\compare\UPMERGE-REPORT-043.txt`):
  game/CMakeLists.txt (our Kh*/OasisFeed sources + their MovieRenderer; our Android link block + their ffmpeg block), BucketRenderer.h (both includes), TextureAnimator.h (both members),
  Merc2.cpp (our KH pause check + their Jak X level name), GlowRenderer.cpp (THEIRS: they made the same depth-format fix we had for Android), OpenGLRenderer.cpp (our helpers + their
  draw_movie_captions; their new render() signature with our four first lines), Loader.cpp (their mipmaps + our collision-mesh drop; their hfrag line, same fix as ours).
- Their new video part (third-party/ffmpeg) has prebuilt libraries for Windows/Linux/Mac only; on Android its CMake says "building without video playback". So no films through it on the phone. OWED: see what Jak X uses it for.
- OUR GAME-CODE CHANGES are in `D:\jak-android\data\goal_src` (jak1: 5 files, jak2: 11 against v0.3.9; jak3 and jakx: none there): NOT merged yet. `data\out` holds jak1 and jak2 only on the PC.
- JAK X DISC (read in their `decompiler\extractor\extractor_util.cpp`): SCUS-97429 "Jak X: Combat Racing" NTSC-U v1 (730 files, config ntsc_v1) and v2 (731 files, "aka SCUS-97574", config name ntsc_v2);
  PAL SCES-53286 (config name pal). BUT only `decompiler\config\jakx\ntsc_v1` exists in v0.4.3: v2 and PAL are named and have no config folder. So his disc should be the US first release; to check when it is here.
- RUNNING (18:00): the Android engine from `src-043` in `D:\jak-android\build-043` (same settings as `build`: NDK 29, arm64-v8a, android-29, Release), log `upstream\compare\build-043.log`.
- He said 17:5x: "s26 is free should still resppond wirless debugging is still on".
HIS WORD 18:0x: "keep going push to phone even without iso ill test once i get my iso lol transfgered finihsed".
DONE 18:00-18:10:
- ENGINE BUILDS for Android from `src-043` (`build-043\game\libmain.so`). One fix needed: TextureAnimator.cpp, our "waiting" list used a loop index that v0.4.3 turned into a lambda (index now = place in the array).
- LAUNCHER: Jak X added to `D:\oasis-jak-android\app\src\main\assets\launcher.html` (side list, background, game page with their beta line, mods list, look settings, backgrounds text) and
  `custom_assets/jakx` in GameActivity. Pictures `jak-x.webp`, `background-jakx.webp` fetched from the official launcher's GitHub (open-goal/launcher, src/assets/images) into `ps2-android\mockups\jak-frames`;
  they must be copied to the phone's `files/launcher` like the others. Scene Selection NOT given to Jak X (no chapter list). Backups of every file before: `D:\jak-android\before-jakx\`.
- SIDE-BY-SIDE TEST APP (my choice, to keep his word "games ... installed are done" safe): build type "next" in app\build.gradle = id `com.oasis.jak.next`, name "Jak 0.4.3 TEST", libraries from
  `app\src\next-jni`. Script `D:\oasis-tools\android\build-jak-next.sh <n>`. Built: `D:\jak-android\j2w\jak-next-043-1.apk` (12.9 MB, 14 libraries). The working app 94 (`com.oasis.jak`) and its `jniLibs` are untouched.
  WHY beside and not over it: the games on the phone were compiled for the v0.3.9 engine; engine and game code must match, so putting the v0.4.3 engine over app 94 could break all three. NOT tested either way.
- NOT IN THE TEST APP YET: libcompiler / libdecomp / libZydis / libxdelta3 (the working app has them in jniLibs; the next script only builds "main"), `assets/sora.zip`, any game data.
- PHONE: NOT REACHED. `adb devices` empty, `adb mdns services` finds nothing (two tries). No note anywhere of this PC ever being paired for wireless debugging: all earlier work was over USB
  (S26 serial RFGL332KEHN). Needs: the cable, or the phone's wireless-debugging address and port (pairing with a code is his to do).
ON THE S26 since 18:00 (he plugged it in: "phone plugged in now"; serial RFGL332KEHN, battery 41 %):
- `jak-next-043-1.apk` installed as `com.oasis.jak.next` ("Jak 0.4.3 TEST"), BESIDE his `com.oasis.jak`, which was not touched. NOTE: his working app on the S26 reports versionCode 27
  (the PC's newest build is 94): that is the "outdated" launcher he means. Not updated: 94 over 27 was not asked and not tested.
- The 9 launcher pictures copied into the test app's `files/launcher` (through /data/local/tmp, removed after).
- SEEN (picture `jak\pictures\jak-next-043-launcher-jakx-s26.jpg`, taken only with our test app in front): the launcher opens, Jak X is in the side list with its logo, its page shows the
  official background, "Jak X: Combat Racing", "Not installed", INSTALL, the beta line. No crash line in logcat.
- WRONG in the picture: the header still says "Tooling v0.3.9" (a fixed text in launcher.html): must read the version the app was built from.
- NOT tested: pressing anything (INSTALL, settings, mods); starting a game (there is no game data in the test app); the engine library has never run on the phone.
HIS WORDS 18:0x: "in setting on the luancher alot of stuff doestn work yet say pc only on every settingf allmost make them all work how they should on pc but there own andoird verison
thuncher it self the ui is going beyond the screen cut off it should fill the scren but never be cut off"
DONE 18:02-18:08, test app build 3 on the S26 (`j2w\jak-next-043-3.apk`; backups of the files before: `D:\jak-android\before-settings\`):
- CUT-OFF, cause found and fixed: launcher.html was laid out in `vw` for 16:9; the S26 is 2340x1080, so everything came out 22 % too tall, and the side bar (6.6 % of the WIDTH, square buttons)
  hung "?" off the bottom. Every size is now `calc(var(--u)*N)`, `--u = min(1vw, 1.7778vh)`; the side bar is in the same unit and scrolls if ever too short. Seen on the phone: whole bar on screen.
- SETTINGS that now WORK (each read from the phone, seen or pressed where said):
  General: Installation Directory shows the real folder + Open (PRESSED: Android's Files app came to the front, `com.google.android.documentsui`; what it showed was NOT looked at: a test may not
  picture another app); Bypass Requirements Check; Hide Beta Alerts; Hide Game Titles (PRESSED on and off: title gone, seen); Hide Playtime; Reset Launcher Settings (press twice).
  Install page: requirements read from the phone (ABI, OpenGL ES version, free space), Recheck, Bypass. Header "Tooling" = the version the app was built from (v0.4.3 seen).
  Advanced menu: Play in Debug Mode (engine word `-debug`, as the PC launcher), Open Game Data Folder, Open Extracted Assets Folder; Backgrounds: Open Backgrounds folder.
  Play time: counted by GameActivity into `files/playtime/<game>.txt`, shown in the PC launcher's words.
- HOW "open folder" works on Android: new `FilesProvider.java` (a documents provider): the app's files folder is a place of its own in the system Files app, no storage permission.
  This is also how he can put his disc image or background videos into the app by himself.
- STILL GREY ("PC launcher only"), honest list: Change Locale, Download Locale Specific Font, Automatically keep games updated, Automatically uninstall old versions, the Versions table and
  "Always Use Newest", Check for the latest mod version, the five Decompiler rip switches, Download Default Background Videos, Open REPL, Decompile / Compile on the phone, Install via ISO.
- SEEN WRONG, not fixed: the header clock is the fixed text "12:00"; Jak 1's page says PLAY / "Played For 0 hours" in the test app although no game is installed there (the page's built-in default).
- NOT tested: Hide Beta / Hide Playtime / Bypass / Reset by pressing; Debug Mode and play time (no game in the test app); the three other Open buttons.
- Phone test helper: `D:\oasis-tools\android\nx.sh shot <name> | tap <x> <y>` (only while com.oasis.jak.next is in front).
SECOND BATCH 18:08-18:12, test app build 4 on the S26 (`j2w\jak-next-043-4.apk`; picture `jak\pictures\jak-next-043-4-home-and-versions-s26.jpg`):
- Header clock is the phone's time (seen 18:09). Jak 1's page says "Not installed" / INSTALL when its data is not in the app (seen).
- VERSIONS tab is real: `Mods.releases()` asks api.github.com for open-goal/jak-project's releases (nothing of his sent), kept in `files/launcher/releases.json` for when there is no network.
  Seen on the phone: v0.4.3 (Active) 2026-12-26, v0.4.2, v0.4.1, v0.4.0, v0.3.10, v0.3.9 2026-10-15 ... each with "release notes" (opens the phone's browser, only github.com/open-goal).
  A newer release reads "comes as an app update" (the engine is inside the app); "Always Use Newest" and "Automatically keep games updated" now switch the top-bar notice
  "Update: OpenGOAL vX" on and off. NOT tested: the notice itself (we are on the newest), "release notes", Refresh, no-network.
- BACKGROUND VIDEOS: `backgrounds/<game>.mp4` (their file names) plays silent and looping behind that game's page. NOT tested: there is no video on the phone.
- Still grey: Change Locale, Download Locale Specific Font, Automatically uninstall old versions (Android replaces the app itself: say so in the row), Check for the latest mod version,
  the five Decompiler switches, Download Default Background Videos, Open REPL, Decompile / Compile on the phone, Install via ISO.
HIS DISC IMAGE IS HERE 18:12: `C:\Users\dusti\Desktop\Jak X - Combat Racing.iso` (4,662,296,576 bytes; READ ONLY) ("jak x on my pc now lmao took a min haaha but got it off my slow ass usb").
- PC tools for it: OpenGOAL's OFFICIAL Windows release v0.4.3 downloaded to `D:\jak-android\upstream\win-v0.4.3\` (zip sha256 633a83ad...163a032 = the digest GitHub lists), unpacked in `x\`.
  Its extractor still has `--instruction-set arm64` (how Jak 3 was built for the phone, `tools\jak3-build.cmd`).
- RUNNING since 18:14: `D:\jak-android\tools\jakx-build.cmd` = extract --validate, decompile, compile for arm64; work folder `D:\jakx-data` (copy of that release's data folder);
  logs `D:\jak-android\jakx-logs\` (state.txt, 1-extract.log, 2-decompile.log, 3-compile.log). Not known yet: which pressing his disc is, whether it validates, whether Jak X compiles for arm64.
- THEN: copy `D:\jakx-data\out\jakx` (+ what the engine reads) into the test app `com.oasis.jak.next` on the S26 as the earlier games were (see RIGHT NOW 4 / sync scripts), start it, look.
JAK X BUILT FOR THE PHONE 18:13-18:15 (`jakx-logs\state.txt`: extract 0, decompile 0, compile 0):
- His disc: Serial SCUS-97429, "Uses Decompiler Config Version - ntsc_v2" (the SECOND US pressing; v0.4.3's release data does have it, my earlier note that only ntsc_v1 exists was read from the
  source tree's folder list and was WRONG for the release). Validated. Decompile 16 s (assets only: v0.4.1 "Disable code decompilation for Jak X"). Compile for arm64: "Successfully built all 3120 targets in 43.752s".
- He also installed Jak X in his PC launcher himself ("jak x installed to pc port now isntall to are phone port"). `E:\open goal` not touched by us.
- ES shaders for v0.4.3: `tools\es_shaders.py src-043\...\shaders shaders_es_043`: 98 files, 1 file with errors left (to name and fix).
HIS NEW ORDER 18:16: "also what ever open goal has left for jak 3 and jak x combat racing to take it out of beta finish that for me"
READ AS (mine): after Jak X runs on the phone, find from OpenGOAL's own tracker and source what is still open for Jak 3 and Jak X (their README: "Jak 3 has a good amount of work left"), list it,
then work it off in our tree. NOT started; nothing is known yet about how much that is. Never guessed: each item read from their issues / TODOs / the game itself.
HIS ORDER 18:2x: "copy over to the main luancher on anroid the working build i dont wanna start over on my saves"
READ AS (mine): no second app in the end. Everything that works (Jak X, the launcher that fits, the settings) goes into his MAIN app `com.oasis.jak`, and his saves there stay.
PLAN (mine, not built):
 1. Jak X must first be seen running in the test app (the copy is in flight).
 2. Two engines in ONE app: Jak 1 / II / 3 keep the engine they were compiled for (v0.3.9 libraries, as now); Jak X gets the v0.4.3 engine built with every library under a second name
    (CMake `CMAKE_SHARED_LIBRARY_SUFFIX=043.so` -> libmain043.so, libcommon043.so ...), loaded by GameActivity only when the game is jakx, with its own data folder `files/data043`
    (v0.4.3's shaders and assets differ from v0.3.9's). To check first: that the SDL Java classes in the app match both SDL libraries.
 3. Before the main app is touched: his saves and settings (`files/cfg`, and saves under `files/data`) pulled to the PC (`D:\jak-android\his-saves\`), md5 listed.
 4. Jak X's 5.4 GB moved on the phone itself from the test app's folder to the main app's (no second copy over the cable), then the test app removed ONLY on his word.
 Later, apart: Jak 1 / II / 3 recompiled for v0.4.3 so one engine is enough.
HIS WORD 18:21: "make sure at least i dont have to start over on each anroid opengoal copy the save over form the old then remove and install ino the new ones if that better rought"
READ AS (mine): he accepts the NEW app as the one to keep, as long as his saves come along; the old app may go once the new one has everything. (Replaces the two-engines-in-one-app plan above unless needed.)
DONE 18:22: his saves + settings pulled from `com.oasis.jak` (`files/cfg`, 17 files) to `D:\jak-android\his-saves\s26-1230-1822\` (cfg.tar + unpacked); Jak 1 and Jak II save files (bank0/bank1.bin) md5 the same
on phone and PC; Jak 3 has no save file there. The same 17 files copied into `com.oasis.jak.next/files/cfg`, md5 the same. NOT tested: that v0.4.3 loads these saves.
STILL NEEDED before the old app may be removed (never without his word): Jak X seen running; Jak 1 / II / 3 rebuilt for v0.4.3 with our changes and in the new app, each started and its save loaded;
compiler/decompiler libraries and sora.zip in the new app; everything else under the old app's `files` (mods, launcher pictures) carried over.
JAK X RUNS ON THE S26 18:27 (new app build 5, `j2w\jak-next-043-5.apk`; picture `jak\pictures\jakx-title-on-s26-043.jpg`): title screen "JAK X COMBAT RACING", garage behind it, menu "New Profile / Load Profile";
log: 60.0 pictures a second, work avg 15.9 ms, chip 6.1 ms, no crash line. Started muted over adb (`--es game jakx --ez mute true`). NOT tested: any button, a race, sound, movies (no ffmpeg on Android), saving.
- Copy to the phone: 5.4 GB in 356 s, every file's size the same as the PC's.
- FIRST START FAILED with an "SDL error" box (he saw it): SDL's Java half in the app was 3.4.10 (v0.3.9's), v0.4.3's libSDL3.so is 3.4.20, and SDL refuses a mismatch.
  FIX: SDL's Java files now live per engine: `app\src\sdl-039\org\libsdl` (moved out of src\main\java, unchanged stock files) and `app\src\next-java\org\libsdl` (v0.4.3's); build.gradle.kts picks one by task name.
  TO CHECK: the normal build (`build-jak.sh`) still builds after that move (not run yet).
HIS WORD 18:24: "yeah just move my saves to the test one and make the test the main apk and remove the old one"
NOT DONE YET, on purpose: the old app is the only place his Jak 1 / II / 3 are on the phone (built for the old engine). It goes when those three run in the new app with his saves. Saves are already in the new app and on the PC.
OLD APP REMOVED FROM THE S26 18:32 ON HIS WORD ("remove the old apps make sure save transfered frist"): `com.oasis.jak` uninstalled. Before it: saves compared (old app = new app = PC, md5);
the rest of the old app pulled to `D:\jak-android\his-saves\s26-1230-1822\old-app-rest.tar` (mods 726 MB, launcher pictures, log.txt, shared_prefs = launcher settings; 749,604,042 bytes, same as on the phone).
THE NEW APP `com.oasis.jak.next` IS NOW HIS ONLY JAK APP ON THE S26: Jak X + his Jak 1 / II saves; Jak 1 / II / 3 are NOT on the phone until rebuilt for v0.4.3.
OWED, in order: (1) Jak 1, II, 3 built for v0.4.3 with our goal_src changes and copied in, each save loaded; (2) mods + launcher settings put back from old-app-rest.tar; compiler/decompiler libs + sora.zip in the app;
(3) the app renamed from "Jak 0.4.3 TEST" to the main name (the package id stays com.oasis.jak.next: changing it would be a new app and lose the data).
BLACK BOXES IN JAK X's MENUS 18:35 (his words: "sdome of the ui pircutre icons arent showing alot of the art they should screenshot and look at the black box lot of ui like this not showing there art inisde").
SEEN (guarded picture, "Choose Event" page): the track preview frame is black; the rest of the page draws.
CAUSE (read, not guessed): Jak X's menu previews are videos: disc folder STR has 56 .IPU + 43 .M2V; v0.4.3 plays them with FFmpeg (`game\graphics\video\FFmpegVideoDecoder.cpp`, only when OPENGOAL_FFMPEG is defined);
`third-party\ffmpeg` (FFmpeg 9.1: avformat 63, avcodec 63, avutil 61) has prebuilt libraries for Windows/Linux/Mac only, so our Android engine was built "without video playback".
FIX IN HAND: FFmpeg 9.1 source from ffmpeg.org -> built for Android arm64 with the NDK (only what the decoder calls) -> third-party\ffmpeg gets an Android case -> engine rebuilt -> 3 more libs in the app.
HIS ORDER 18:36: "if it the build finish it and make complete so the rest game works fully and do the same for jak 3 and jak x use there opengoal site they have a spot that shows waht left i thjink"
READ AS (mine): finish what the Android build lacks so Jak X works fully; then read OpenGOAL's own progress page (site / tracker) for what is left on Jak 3 and Jak X and work that list.
VIDEO ON THE PHONE 18:39 (new app build 6, `j2w\jak-next-043-6.apk`): FFmpeg 9.1 built for Android arm64 by `tools\ffmpeg-android.sh` (MSYS2; source ffmpeg.org/releases/ffmpeg-9.1.tar.xz,
sha256 1a4d394a...8fde2433, their site had no checksum file to compare; static; decoders ipu, mpeg2video, mpeg1video; demuxers ipu, mpegvideo, mpegps; host helper compiler = MSYS2 mingw64 gcc).
Libraries in `src-043\third-party\ffmpeg\android-arm64\`; that folder's CMakeLists has an `if(ANDROID)` case (static, + m z); game\CMakeLists: the copy-after-build step skipped on Android.
SEEN on the S26: log "[fmv] playing .../iso/THX.M2V" then "INTRO.M2V", and the intro movie on screen (picture `jak\pictures\jakx-intro-movie-plays-s26.jpg`); before, the game went straight to the title.
NOT SEEN YET: the track preview on "Choose Event" (the box he reported; picture before: `jakx-black-preview-before-ffmpeg-s26.jpg`): needs him or guarded presses to get there. Movie sound not checked (muted test).
Log line at the first movie, three times: "[movie] OpenGL error 0x7FFFFFFF ... Packing allocations for resource" = a driver note printed as an error; to look at if the movie picture is wrong.
One engine build stopped with the compiler itself crashing (0xC0000005 in clang on main.cpp); the same build passed on the second run with nothing changed: taken as his processor's known fault.
HIS WORD 18:4x: "the art showing now that worked keep going on everthing esle now and no sound but not sure if that your test" -> the preview boxes are confirmed fixed by him.
No sound = my test: `--ez mute true` sets OASIS_JAK_MUTE for that one run (989snd/player.cpp); a start from the launcher has sound. NOT heard by me.
JAK 1 / II / 3 FOR v0.4.3, RUNNING since 18:45: `tools\jak123-043-build.cmd` (official v0.4.3 extractor: decompile from the disc folders extracted earlier, compile arm64) in `D:\jakx-data`
(now the ONE v0.4.3 build folder for all four games); state `jakx-logs\state123.txt`, logs `jakx-logs\<game>-decompile.log / -compile.log`.
Our game code in it: jak1 + jak2 = the 14 files upmerge.py merged in src-043\goal_src; jak3 = our 9 changed files (they lived only in E:\jak3-data\goal_src) merged by git merge-file onto v0.4.3,
0 conflicts (theirs had changed 3 of them: target-death, wasdef-manager, wasgun-manager), kept in `upstream\jak3-merged\`. decompiler config, custom_assets, game\assets: no difference ours vs release.
THEN: copy out\jak1, jak2, jak3 (iso + fr3) into the app as for jakx; start each; load his save; mods + prefs back from old-app-rest.tar; rename the app.
JAK 1 / II / 3 BUILT FOR v0.4.3 19:01-19:04 (`jakx-logs\state123.txt`: six "exit 0"): jak1 1318 targets in 19.6 s; jak2, jak3 compile exit 0. All four games' output in `D:\jakx-data\out`.
JAK 1 ON THE S26 WITH THE NEW ENGINE 19:05: copied (132 s, sizes = PC); title screen "PRESS START", 60.0 a second, no crash line (guarded picture looked at).
NOT CHECKED: his save loading. `adb shell input keyevent` (108 start, 20, 96) does not reach the game as a pad: the title stayed. Save files are in place (md5 = old app); he has to open Load Game, or a test start that loads a save is needed.
RUNNING 19:08: jak2 + jak3 copy to the phone (stream, sizes compared at the end).
READY, not installed: app name of the new app set to "Jak and Daxter Collection Edition" (`app\src\next\res\values\strings.xml`); goes in with the next build.
ALL FOUR GAMES ON THE S26 ON v0.4.3, 19:2x (app build 7, `j2w\jak-next-043-7.apk`, now named "Jak and Daxter Collection Edition"; package id still com.oasis.jak.next):
- jak2 + jak3 copied, every file's size = PC. Jak II: title "Press the Start Button", pace 68.3/s in the last 5 s read. Jak 3: its opening scene plays (Pecker), 60.0/s. No crash line for either.
  Pictures `jak\pictures\jak1-on-043-s26.jpg`, `jak2-jak3-on-043-s26.jpg`. Phone free space after: 22 GB.
- NOT checked on any of them: his saves loading, sound (muted starts), play past the first screen, our own additions (Sora, cheats, scenes) on the new engine.
STILL OWED: mods back (old-app-rest.tar: jak3/daxter-2, jak1/oasis-sora, bullet-hell, oasis-free-ride: built for v0.3.9, check before putting back); compiler/decompiler libs + sora.zip in the app; ModBuild;
launcher settings still grey; the PC update job; OpenGOAL's what-is-left list for Jak 3 / Jak X; the old `build-jak.sh` build after the SDL folder move (not run).
MOVIES FILL THE SCREEN 20:2x (app build 8, `j2w\jak-next-043-8.apk`): `OpenGLRenderer.cpp` movie branch, `#ifdef __ANDROID__`: the 16:9 movie is enlarged to cover the screen (S26: 9 % cut top and bottom), PC code kept in #else.
Seen by picture (intro logo, intro scene, a scene with a subtitle line: line not cut) and confirmed by him ("it now fit the screen"). The game itself was already true wide (aspect auto, game-size 2340x1080).
TRAP FOUND: build-jak-next.sh built the app with the OLD engine when ninja failed (clang crash 0xC0000005, twice today, same place "Assignment Tracking Analysis"): the script now reads the log, tries once more, else stops.
JAK X MEASURED at the title/attract movie, S26, muted, 20:3x: 60.0 a second, worst gap 18.2 ms, 0 frames over 20 ms; work avg 16.2 ms; chip 1.3 ms; battery temperature 35.9 C. Memory by part: being read (2nd run).
HIS ORDERS 20:2x-20:4x (verbatim):
 "when that is done finish and leave for for futher testing on my part it now fit the screen make sure it not laggyt and otpize ram uage to one gb and battery usage fopr jak x like the other 3 game we did"
 "keep doing that it work full screen but make sure it down to one gb of ram usage very low cpu vram usege what ever andoird does it laggy abit now should never lag also add 4k mod for each game and my phones is form of oled so support make the color and black support it has true black if a screen is black is it deosnt even seem like it on so it is so some form of oled screen"
 "well 2k then and frame smoothing for alll of four"
READ AS (mine): (a) Jak X gets what Jak 1/II/3 got for the phone: memory toward 1 GB, low CPU/GPU, battery, no lag: MEASURE first where it lags (he says "laggy abit" in play; my numbers are only the title);
 (b) a 2K picture mode (not 4K, after I said the screen is 2340x1080) for each of the four games, as an option; (c) OLED: true black + colour for his screen; (d) "frame smoothing" for all four:
 to settle from what the earlier phone work called it (frame pacing / in-between frames) before building. NOTHING of (a)-(d) built.
HIS WORDS 20:5x: "ask why it work why it doenst why it use so much usage then fix and  and leave note and keep the fixs never chase the same bug" (= his standing rule; notes go here);
 "the games all four when done should ablpe to push 1000 fps with no issues"
READ AS (mine): a HEADROOM target, measured, not a display rate: the S26 shows at most 120 a second and the games' own clocks tick 60 (higher needs their frame-rate code). 1000 a second = 1.0 ms of work a picture
 with the limiter off. Told him so. Today's Jak X title: chip 1.3 ms, "work" 16.2 ms (to split: how much of that is waiting). Measure with limiter and vsync off before claiming any number.
MEMORY BY PART: two readings came back empty (`dumpsys meminfo <package>` printed nothing); third run reads by pid + /proc/<pid>/status, Jak X then Jak 3, for comparison. No number yet.
DEV NOTE 21:0x: JAK X "CHOPPY YET SMOOTH" (his words: "watching the phjone test run it seems choppy yet smooth at the same time"; "all cutscenes mostly and the ui arent smmooth 60fps either gameplay part is fine at least so far i seen").
WHY (measured, not guessed):
- Jak X's cutscenes are MOVIE FILES, not drawn live: ffprobe on his disc's files: INTRO.M2V / THX.M2V = mpeg2video 640x448 at 30000/1001 = 29.97 pictures a second; menu previews *.IPU = 128x128 at 25 a second.
  The player (`game\kernel\jakx\kfmv.cpp` fmv_player_work) picks the movie picture by the clock, so on a 60-a-second screen every movie picture stays up for two screen pictures: motion at 30, screen at 60 = "choppy yet smooth".
  The phone is not losing pictures there: log during the intro = 60.0/s, worst gap 18.2 ms, 0 over 20 ms.
- NOT YET MEASURED: why the MENUS feel under 60 (log there says "game: 0 of 0": our game-thread counter saw no pictures; to find what paces Jak X's menus). Do not guess: count distinct pictures in a menu first.
WAY TO FIX THE MOVIES (not built): make in-between pictures ONCE on the PC (ffmpeg minterpolate to 59.94) and put those movie files in the phone's copy; the player is clock-driven and the decoder reads the file's own rate
 (FFmpegVideoDecoder.cpp lines 44-47), so no engine change should be needed. His disc files stay untouched; the originals stay in iso_data.
MEMORY, JAK X at the title/attract, S26 (dumpsys meminfo by pid from `dumpsys activity processes`; `pidof <package>` finds nothing once the engine runs): TOTAL PSS 710 MB = Native Heap 292 + Graphics 250 (GL 179 + EGL 60) + Unknown 133 + libs 14.
 Already under 1 GB there; a race is not measured. Jak 3's reading for comparison: running.
MEMORY, JAK 3 in its opening scene, same app, same run method (21:0x): TOTAL PSS 1291 MB = Native Heap 305 + GRAPHICS 819 + Unknown 142. Jak X at its title: 710 (Graphics 250).
 So the game heaps are alike (~300) and the difference is graphics memory: 819 vs 250. NOT known: what Jak 3 used on the old v0.3.9 app (no figure found in these notes), so not known whether v0.4.3 made it worse.
 NEXT for the 1 GB target: find what holds Jak 3's 819 MB of graphics memory (textures of the loaded levels? render targets at 2340x1080? texture animator?) by switching parts off in one run.
DEV NOTE 20:4x (phone clock): JAK X FIRST MOVIE "choppy" + "audio cracking" (his words: "i still see choppy ness in the frist boot cutscene well before the menu and audio cracking").
READ: the movie's clock is the game's own sound position (`kfmv.cpp` movie_time() calls the game's get_time; only when that is unknown does it use a timer). So sound trouble and movie stutter are ONE thing, not two.
MEASURED ONCE (muted run with OASIS_JAK_DUMP_AUDIO, 75 s from start to stop): the sound player's output file was 2,617,344 bytes = 13.6 s of 48 kHz stereo. Far less than the run. NOT YET KNOWN what that means:
 (a) the sound callback is really starved in Jak X, (b) the callback's "asleep" branch skips the file, or (c) THE GAME FROZE in that run: he watched it and said "it frooze in your test".
 A control (Jak 1, same switch, sizes at 20/40/60 s) was NOT run: he said stop. Do that control first next time, and read log.txt's last lines of the frozen run before anything else.
HIS WORD: "dont change anything that work it frooze in your test". Nothing was changed: the app on the S26 is still build 8 (movies fill the screen); the recording switch is a start option of the test only, saved nowhere.
RULE FROM THIS: no test runs on the S26 while he is watching/using it unless he asks; the next sound test is his go.
DEV NOTE (phone clock 20:5x-21:1x): JAK X "audio cracking": WHAT WAS RULED OUT, WHAT WAS FOUND, WHAT WAS CHANGED. Do not chase these again:
1. NOT a starved sound player: control run, Jak 1 and Jak X each produced 80 s of sound in 80 s (dump sizes at 20/40/60/80 s: 3.77/7.63/11.49/15.35 MB vs 3.75/7.61/11.47/15.33 MB).
   The earlier "13.6 s of sound in 75 s" was the ONE run he saw freeze; the freeze did not repeat (80 s run ended in the first scene, picture looked at). Freeze cause: unknown, parked.
2. NOT in the produced sound: Jak X's dump (left channel, 81 s, both movies): 0 % clipped, 0 jumps over 12000 between samples, no gaps inside sound (only at fades). Right channel not checked.
3. NOT our work being slow, on a resting phone: new log line "[OASiS] sound asks" (player.cpp, every 10 s): 5000 asks / 10 s, exactly 48000 frames/s, each ask 96 frames (2 ms), our Tick avg 0.05 max 0.4 ms.
4. FOUND: the stream ran with the phone's MINIMUM reserve = 96 frames = 2 ms (log "sound reserve: phone minimum 96 frames"), and even at rest waits of 4.5-7.5 ms happen (1 "late" per start).
   With 2 ms in reserve, any hold-up longer than that empties the output = a crackle. This is the same for all four games; he noticed it in Jak X's movie.
CHANGED (app build 10, `j2w\jak-next-043-10.apk`, on the S26): reserve 40 ms on Android (1920 frames), OURS, switch OASIS_JAK_SOUND_MS (0 = old behaviour). Cost: sound 40 ms later.
NOT PROVEN: that the crackle is gone. A muted test cannot hear it; HE LISTENS. If it still crackles with 40 ms: check the right channel of the dump, the +9 dB gain stage, and the movie's own sound track.
Backups: `before-settings\player.043.before-cbtiming.cpp`, `OpenGLRenderer.043.before-moviefill.cpp`. A leftover on the phone: `files/adump.raw` (15 MB test recording; its removal was refused by the safety check).
DEV NOTE (phone clock 21:2x-21:4x): JAK X MOVIE STUTTER: CAUSE FOUND AND FIXED BY MEASUREMENT. (His words: "i can see stutter when the jak x logo shows up during cutscene when it go to window before paning in".)
- The file is even: INTRO.M2V = 7274 progressive pictures at 29.97, no repeat flags, 156 doubles (ffprobe / mpdecimate on the PC). Decode is fast: slowest picture 2-10 ms.
- CAUSE: `kfmv.cpp` picks the movie picture by the GAME's clock (its sound position), and that clock stands still for a call, then jumps 35.2 ms (sometimes 39.1); a picture lasts 33.4 ms.
  New log line "[OASiS] movie cadence" (every 5 s: calls, new pictures per call 0/1/2/3+, clock step, slowest decode). BEFORE, first 45 s of INTRO: calls that jumped TWO pictures per 5 s = 1,5,0,1,5,0,0,3,0,0
  (= a picture skipped and another held for three screen pictures; 15 in 45 s). 
- FIX (movie_time()): between two steps of the game's clock, run on with our own timer from the moment it last stepped, at most 40 ms ahead, never backwards. The game's clock stays master.
  AFTER, same 45 s: 0,0,0,0,0,0,1,0,0,1 = 2 in 45 s; every 5 s window is 150 new / 150 repeat = the even 30-on-60 pattern. App build 12 (`j2w\jak-next-043-12.apk`) on the S26.
- This is OpenGOAL's own code and not Android-only: the PC has the same clock. Kept unconditional (not #ifdef).
- STILL TRUE AFTER THE FIX: the movies are 29.97 pictures a second on a 60 screen (each picture twice). Smoother than that needs 60-a-second copies of the movies (asked him, no answer yet).
- The two log lines ("sound asks", "movie cadence") are still in: cheap, every 5-10 s. Take them out when the sound/movie work is closed.
- NOT proven by eye or ear: he looks and listens (muted tests). Backup of the file before: `before-settings\kfmv.043.before-cadence.cpp`.
DEV NOTE (phone clock ~22:0x): FRAME SMOOTHING, 2K, REMADE LOOK: STATE WHEN HE TOOK HIS PHONE BACK. ON THE S26: STILL BUILD 12 (movie clock fix + 40 ms sound reserve + two log lines). Nothing newer installed.
His words: "go ahead start frame smoothing for each jak game"; "annd after frame smoothing bluild a 2k oled color mode for my phone for each game on top of frame smoothing";
 "that fine i just want to look new or remade even a bit like how they did project sandover but for the phones verison look up and figure how to make are own verison for phone all four games and never guess on where to put grass i dont wanna see grass in place it just dont beloong";
 "yes build on open goal pc port for now i need my phone but make sure it can also work on my phone also i need my phone for a bit install what done for now".
FRAME SMOOTHING = what the app already had as "EVEN FRAMES" (GameActivity asks the screen for 60; opengl.cpp lets the screen pace). MEASURED build 12, 42 s each, muted, pictures later than 20 ms per 300:
 ON (screen 60.0): Jak X 0 | Jak II 1-2 after loading | Jak 3 opening 11-23 (7-9 over 34 ms) | Jak 1 title 70-89 (!).  OFF (OASIS_JAK_HZ=0, screen 120): Jak X 0, Jak II 0, Jak 3 12-21, Jak 1 76, AND the game ran 66-67/s
 for part of every 10 s (limiter rule flipping) = too fast. So ON is right; OFF was broken.
 OPEN, NOT EXPLAINED: Jak 1 title 70-89 late with ON, though the same title measured 0 late at 80 s earlier tonight (build 8). Suspects, untested: phone capped after ~20 runs (memory phone-cpu-cap-check), or the 40 ms sound reserve.
 The A/B/A/B run for it (OASIS_JAK_SOUND_MS=0 vs default, after 2 min rest) was STOPPED when he needed the phone: run it first next time, before believing any Jak 1 number.
 ANSWERED by the stopped run's first runs (2 min rest first): Jak 1 with the 40 ms reserve AND with OASIS_JAK_SOUND_MS=0 show the SAME shape: windows 2 and 3 (about 30-45 s after start) 69-93 late, window 4 only 3-5.
 So it is NOT the sound reserve and not a capped phone: it is that stretch of Jak 1's start (title scene coming in), then it settles. What in that stretch costs the time: not measured yet.
WRITTEN, NOT BUILT, NOT ON THE PHONE (backups `before-settings\launcher.b12.html`, `GameActivity.b12.java`, `opengl.043.b12.cpp`):
 - launcher Settings row "Frame smoothing" On/Off (pref smooth; Off -> OASIS_JAK_HZ=0); opengl.cpp: with OASIS_JAK_HZ=0 the game's limiter always (fixes the 66/s).
 - Picture size gains "2K" (pref lines=1440): opengl.cpp OASIS_GAME_H now also ABOVE the screen's lines (<= 2160). Whether the engine shrinks a larger picture correctly on the phone: NOT tested.
2K OLED MODE, read so far: S26 screen is 1080 lines (2340x1080), so 2K = draw 1440, shrink. post_processing.frag keeps black at 0 (lift is a gamma) EXCEPT contrast "soft" (0.92 lifts black to 0.04): OLED mode must not use it.
 Whether each game sends true 0 black: to MEASURE from a png of the phone's picture, not assumed.
PROJECT SANDOVER (github bouzou4/project-sandover, README read by a helper 2026-12-30): fork of OpenGOAL, Jak 1 only, v0.9.0 public beta, ISC licence. Shadows from sun/moon/local lights, GTAO, light from glowing surfaces,
 PBR (normal + roughness per texture, fur, ice, metal), reworked water (foam, sun glint), distant levels in fog, sun/moon/stars, HDR, TAA + FSR/DLSS, VR. Data: "per-texture PBR maps, canopy maps and per-level lighting sidecars"
 made offline from the game's files. Needs OpenGL 4.3, Windows. README says NOTHING on grass, on renderer internals, on phones. Their code not read yet (reading to learn is allowed; write our own).
HIS DIRECTION NOW: build the remade look on the OpenGOAL PC port first (his PC install E:\open goal is READ-ONLY: use our own v0.4.3 PC build), made so it also runs on the phone (GLES 3.2, one cheap pass, 1 GB). Plan + mockup first.
 GRASS RULE (memory jak-remade-look-no-misplaced-grass): nothing added by guess; placement only from the game's own data.
DEV NOTE (PC clock 21:4x): REMADE LOOK STARTED. PLAN: `jak\REMADE-LOOK-PLAN.md` (read it first). His order: "start are own project sandover for each game epxact for the frist one there one all ready done just have to make it work on for the frist and and make other for the other 3 do mock up plans and check the best paths for each and make sure grasss doenst end up where it should i want grass add real water lighting stuff like that but never guess read files so you dont guess where grass should go".
- Jak 1 = Project Sandover itself; Jak II / 3 / X = our own passes in our v0.4.3 tree; PC first, written so ES 3.2 can run them.
- GRASS SOURCE (read): every collision triangle has a pat word with a material; `grass` is in all four games' `engine/collide/pat-h.gc`. Our extractor keeps it (`decompiler/level_extractor/extract_collide_frags.cpp` extract_pats, `f.pat`)
  and `common/custom_data/Tfrag3Data.h` has pat in the collision data, so the .fr3 files we already built should hold it (to confirm by reading one). Sandover adds NO grass.
- DOWNLOADED (allowed project download, checked): `D:\jak-android\upstream\sandover\sandover-v0.9.0-windows.zip` 418,235,093 bytes, sha256 7ed7b0e1...70a4cd3b = GitHub's digest; unpacked in `x\` (9172 files, 798 MB):
  gk.exe, goalc.exe, extractor.exe, data\sandover (8240 files), install.ps1 (READ, NOT RUN: asks for a Jak 1 .iso, runs its extractor, then starts gk.exe; writes a shortcut).
  NOT RUN YET. Before running: Smart App Control is ON (his setting; their exes are outside builds), test-window rules (2K screen, below-normal, muted), and it wants an .iso file, we have the extracted folder.
  Mod list address for his own launcher (his three clicks, if he prefers): https://raw.githubusercontent.com/bouzou4/project-sandover/master/sandover/release/mod-source.json
- NEXT: (1) read pat from one .fr3 per game and draw top-down grass maps (pictures for him); (2) run Sandover from `x\` with our Jak 1 data; (3) mockups; (4) sun shadows as first own pass.
- Also still queued: app build 16 (smoothing switch + 2K) waits for the PC heavy-job lock; result goes to `j2w\jak-next-043-13-NOT-TESTED.apk`.
DEV NOTE (PC clock 22:3x): ONE PHONE APP FOR EVERY PORT. PLAN: `jak\ONE-APP-PLAN.md`; his own mockup: `jak\pictures\HIS-MOCKUP-one-app-hub-2026-12-30.webp`.
His words: "made a mock up my self this time lmao how did i do but i wanna build all are apk ports into open instead of each having there luancher and apk i wann build them into the open goal it side like this";
 "we can reodo it so all the game auto install inside opengoal as a master luincher for each game instead of having 15 icons lol minus wreckfest that was a mistake that a game i ddnt mean to put on there lol".
 (The long advice he pasted with it is another AI's text: weighed in the plan, not orders.)
Three stages: 1 hub page starting the existing apps; 2 real merge, one port at a time, each engine its own library + own process, saves copied and compared before any old app goes; 3 data packs install on demand.
NOT DONE ON PURPOSE: game data on GitHub (his own repo rule + the AI never uploads game files); packs come from his PC / own storage instead. Told him.
Nothing built. The app build 16 (smoothing switch + 2K) was cut off when the app restarted; restarted 22:3x, result `j2w\jak-next-043-13-NOT-TESTED.apk`.
DEV NOTE (PC clock 22:4x): THE HUB, STAGE 1 WRITTEN (his "Start the hub"). Not on the phone; he has it.
- `launcher.html`: nav.hub = two-column scrolling tiles (`#tiles`, labels under tiles) + Settings/Help pinned in a row; page `#p-port` (the tapped port's own icon and name, PLAY, "Open its own launcher"); script block "hub".
- `LauncherActivity.java` Bridge: `ports()` (only installed ones of ffx, deadlocked, azkaban, kh, gow, sly3, sotc, okami, hp5, gta3, simpsons, tak; label + icon from the app itself), `openPort(pkg, own)`
  (own = its launch intent; else `<pkg>.GameActivity`, the screen the tests start). `AndroidManifest.xml`: `<queries>` for those packages. Backups `before-settings\*.before-hub.*`.
- CHECKED in the PC browser with stand-in tiles marked TEST (`jak\hub-preview\index.html`, 1170x540): 17 tiles, two columns, list scrolls (477 of 452 px), Settings/Help inside the screen, no sideways overflow;
  tapping a port tile lights only that tile, opens its page, PLAY calls openPort(pkg,false); tapping Jak II after it goes back to Jak II's page.
- NOT CHECKED (needs the phone): real icons/labels, that each port's GameActivity starts cleanly without its own launcher first (FFX and Deadlocked also have a TitleActivity), coming back to the hub after a game.
- KNOWN: the Jak 1 painted backdrop stays behind a port's page (no backdrop of its own yet).
- The one queued build (16) now holds: smoothing switch + 2K + hub. Result `j2w\jak-next-043-13-NOT-TESTED.apk`.
DEV NOTE (PC clock 23:0x): THE ONE APP. HUB ON THE S26 (build 17, `j2w\jak-next-043-17.apk`), AZKABAN MOVED INSIDE AND ITS OLD APP REMOVED. 11 ports still run from their old apps.
His words tonight: "Start the hub"; "Phone is free and put all the icon i have in the mock doint use test lol"; "and then when that works rmeoved the old copys of the phone but grab all there savee for each game we mashing them into opengoal it self i am not using 15apks lol htat why i merged it like this they all run inide oopengoal like changing disc";
 "we no longer need the pre lunacher for each game any more sesne it all threw opengoal now"; "if each games now run in opengoal delate the old apks and leage opengoal only this how we port are games from now on"; "delate them as they no longer need then".
RULE READ FROM THAT: a port's old app is removed ONLY after that game runs inside the hub (proved), its data/settings/saves are copied and checksummed, and its old APK is kept on the PC. Never before: until then the game lives in the old app.
TESTED ON THE S26 (muted, guarded pictures):
 - hub page with real icons + his mockup's short tile names; no "own launcher" button; a tile's page says "Runs inside this app" or that it still runs from its old app.
 - 2K (OASIS_GAME_H=1440) Jak X: picture right, 60.0/s, 0 late, chip 1.7 ms (1.3 at Full). Frame smoothing off (OASIS_JAK_HZ=0) Jak II: screen 120, 60.0/s, 0 late (was 66/s before the limiter fix).
   NOT tested: the launcher rows themselves being tapped (smooth, Picture size 2K), 2K in Jak 1/II/3, memory at 2K.
 - AZKABAN INSIDE: process `com.oasis.jak.next:azkaban`, 493 MB PSS in its opening film, picture right; starts from its tile + PLAY; started again after the old app was uninstalled: runs.
   Starting Jak X while Azkaban ran: only the Jak process remained, Jak X 60.0/s. One game at a time holds.
SAVES BACKUP (all 12 ports, before anything was removed): `D:\oasis-backup\phone-saves\s26-20261230\<port>\` = cards.tar + cards\ (memory card + dated copies, folders kept; md5 list = phone, all 12 YES) + shared_prefs.tar.
 azkaban, kh, tak had NO card file (only a .lock). `azkaban\old-app-azkaban.apk` = the removed app.
HOW A PORT MOVES INSIDE (done for Azkaban; repeat per port):
 1. code: copy its GameActivity/Port/Settings/TouchPad/Heat .kt to `D:\oasis-jak-android\app\src\ports\java\com\oasis\<id>\`; Settings.dir -> `getExternalFilesDir/ports/<id>`, ee-live -> `filesDir/ports/<id>/ee-live`.
    library: its `liboasis*.so` to `app\src\ports-jni\arm64-v8a\` (NOT next-jni: the build script empties that). Wired in build.gradle.kts (sourceSet next). Kotlin compiles with the built-in compiler.
 2. `app\src\next\AndroidManifest.xml`: its GameActivity with `android:process=":<id>"`.
 3. icon: its `ic_launcher.png` to `app\src\next\assets\ports\<id>.png`; LauncherActivity `INSIDE_NAME[n]` = its old label. openPort starts the inside copy when the class exists.
 4. data on the phone: `adb exec-out "cd <old Android/data files> && tar cf - ..." | adb exec-in run-as com.oasis.jak.next sh -c 'cd <hub Android/data files>/ports/<id> && tar xf -'` (2.3 GB in 123 s), md5 list compared (read the copy WITH run-as).
    TRAP FOUND: a folder made by plain `adb shell mkdir` under the hub's Android/data is owned by shell and the app cannot enter it ("port ended with 1", folder exists=false). Every folder there must be made with run-as.
    settings: `run-as <old> cat shared_prefs/<id>.xml | run-as hub cat > shared_prefs/<id>.xml`.
 5. test from the hub, keep the old APK on the PC, then `adb uninstall <old package>`; test again.
OPEN FOR AZKABAN: its settings pages were in its old launcher; the hub has none yet (his choices were carried over but cannot be changed). Its Load/Memory card pages too.
OPEN: FFX and Deadlocked have a TitleActivity and data packages (`com.oasis.ffx.data2`, `...deadlocked.data2`, `okami.data2`, `sly3.data2`): read what they hold before moving those. Free space on the phone: 19-20 GB.
NEXT: phone reachable -> install jak-next-043-1.apk, copy the launcher pictures, see the launcher open with the Jak X page (no game to start yet). Then: v0.4.3 game code for Jak 1 / II / 3 with our changes
(`data\goal_src`: jak1 5 files, jak2 11) so they can move to the new engine; compiler + decompiler libraries in the test app; their settings tabs; the update job on the PC; Jak X itself when his disc image is here.

## RIGHT NOW 15 (2026-12-25, 23:52): all three village bosses beaten as Sora on the PC; Kingdom Hearts in both sandboxes
- S8 has build 94 (clean code, `*kh-all-skills*` still #t): last robot and ordinary play run, no crash. Start point `jungle-tower` is the hall ABOVE the Dark Plant; only the PC test build (`bosstest.py plant`) puts Sora in front of him.
- PC copy `D:\oasis-jak-pc` = the clean build. The sandbox half of the mod is in `SORA-EVERYWHERE.md` (part 5 = Birth by Sleep, generators and their ORDER).
- NEXT: parade comparison after the last repack, Dark Plant on the S8, enemy levels in play, KH2's rare menus (plan + mock-up first), then Sora into Jak II.

## RIGHT NOW 14 (2026-12-25, 19:40): Sora in Jak on the S8 AND the PC; poses are KH2's own; bosses being built
- **PC blue-screened 19:18 during a PC run** (0x1E). He was told and answered "use both s8 and pc keep working": PC runs go on, ONE at a time. After a crash look for compiled files full of zeros (`pcsora\out\jak1`): delete obj and the CGO/DGO there, run pct.sh.
- **PC version:** `j2w\pct.sh` then `j2w\pcwin.sh` fill `D:\oasis-jak-pc` (his icon "Sora in Jak", own saves in `user`); `j2w\pcgk.cmd` builds gk.exe; test = `j2w\pctest.ps1` (muted, his 2K screen). After parade/boss tests rebuild it clean.
- **Build 93 on the S8** (19:28): fingers normal again (a new skeleton had run with old bodies: `j2w\bodies.sh` now stops that), no jagged shadow patches (`:sort 1`), KH2's change-over between movements (`kh-mix!`, `hold`), walk/run keep the stride. S26 has an older one and is HIS.
- **Poses = KH2's own program:** `E:\kh2-work\truth.py`. Compare in the real game: `parade.py on 100 <99+count> <form>`, build, run, `paradecheck.py <log> <form>`; `j2w\formpar.sh` does all forms. `parade.py off` BEFORE any other build.
- **Bosses:** plan `BOSSES.md`; code `levels\kh_boss\kh-boss.gc` (compiled after the boss files, linked in GAME.CGO), hooks put into sora.gc and party.gc by `E:\kh2-work\ed-boss.py`; KH2's enemy gauge = `KhUi::enemy`.
- **Still TEST in the code:** `[kh]`/`[party]` lines, `*kh-all-skills*` #t.

## RIGHT NOW 13 (2026-12-25, 17:00): Sora in Jak, built into the main game, tested on the S8
- Build and test (all on the PC, seconds): `j2w\pct.sh` compile; `night\code.sh` scripts only onto the S8; `FULL=1 night\nxt.sh <n>` whole app; `night\f86.sh <tag> keys|wisdom|limit` one filmed test. In `PLAY=` a button that is a digit needs a letter or dot first: `120.1` = R1, `120x2` = L1 + X (`1201` is a pause of 1201 ms).
- MASTER SOURCE is `D:\jak-android\mods-own\sora\data\goal_src\jak1` (sora.gc, party.gc, kh-foe.gc, kh-shadow.gc, oasis-menu.gc), no longer the ed-*.py chain.
- Adding a form: `formlist.py` row, `one87/formpack` (body), `swinggen3.py`, `formtab.py`, `retab.py write`, names in pcart/pcpack/pcsync/skelcheck, game.gp, game.gd, def-actor, `sora-form-art`, KH_LIGHTS = rows of `*kh-form-ev*` / 4.
- Solver rule found today (rig.py): a turn constraint copies the turn only, never the helper's size. `foecheck.py <object>` checks a new monster's movements before it is packed.
- Lock-on: `kh-lock-step` in sora.gc, marks = sets 1 and 23 of zz0field.2dd 'fiel' (dk::LockOn 0x14017bc60, size 0x14017c630). Range 650 / 2000 = OURS. L1 shortcuts Cure, Thunder, Fire, Blizzard = OURS until the Customize page is built.
- S26 is his: do not touch. S8 save md5 must stay 8cea808e456f787af1fe17ff64636ba1.

## RIGHT NOW 12 (2026-12-25, 06:35): Sora in Jak, his order "everything", overnight
- Done on the S26 since RIGHT NOW 11: roll and glide in a fight, treasure chests small and big with KH2's own item screen, Guard, Counterguard, all ability swings, KH2's spark, push, stagger and hit sounds (SORA-MOVES.md, last three sections).
- Files: sora.gc is made by `E:\kh2-work\ed-hit.py` then `ed-snd.py` out of `sora-guard2-good.gc`; engine KhPax/KhFx/KhUi + `game/sound/khsnd.h`; phone needs `khfx/KEY_10.mag` and `khfx/se500.snd` (made in E:\kh2-work\khpax). S8 is his: S26 and S21 only.
- NEXT, his word 06:27: Donald and Goofy, summons, magic, "everthing", then play the whole mod and prove it. Plan and mockup first for each.
- Must go before he gets it as finished: `[kh]` log lines, `*kh-all-skills*` #t, `kh-chest-tell`.

## RIGHT NOW 11 (2026-12-25 04:50): Sora's KH2 abilities are in; the chests are next
- **On the S26 (app 63, mod `oasis-sora`):** abilities by level (sword path), Combo Plus, High Jump, Dodge Roll, Aerial Dodge, Glide; all from KH2's own code, numbers and movements. Source `D:\jak-android\mods-own\sora\data\goal_src\jak1\levels\sora\sora.gc`, good copy `E:\kh2-work\sora-0500-abilities-good.gc`. Model `E:\kh2-work\jak\sora.glb` (43 movements before the riding ones, `pack.py`).
- **To try higher levels:** `python E:\kh2-work\abtest.py <level> <five form levels, commas>` puts in a TEST line, without arguments takes it out. It is out now.
- **Everything read, what was proven, what was not:** end of `SORA-MOVES.md` ("Abilities", "Treasure chests").
- **Next:** KH2's chests (read, not built), then the ability swings of ptya set 1, Guard, bonuses, then Drive Forms. Try the roll and glide in a real fight and off ledges, as a casual player would.
- **His word:** the S8 Active is his; test on the S26 and S21 only.

## RIGHT NOW 10 (2026-12-25, 03:50): SORA, all six spells work (level 1, on the ground)
- S26 has app 63 + Sora with Fire, Blizzard, Thunder, Cure, Magnet, Reflect (source copy `E:\kh2-work\sora-0350-reflect-good.gc`; engine files `KhPax.cpp`, `KhFx.cpp`, `KhUi.cpp`). His saves unchanged (md5 03:43). S21 still app 50; the S8 Active is his: hands off.
- How each was read and what is ours: end of `SORA-MOVES.md`. Test in one line: `night\khtry.sh` (FPS and LINES_ settable); send menu presses as one `f` burst, single `k` presses drift.
- Owed for magic: spell sounds, casts in the air and as finisher, levels 2 and 3, Magnet's ripple, speed with and without effects.
- NEXT, his order "everything": abilities (0x140401730) and chests, then Drive Forms, summons, Donald and Goofy, the other members, the rest of the screens. `[kh]` log lines must go before he gets it as finished.

## RIGHT NOW 9 (2026-12-25, 02:20): SORA, Cure works
- S26 has app 57 + Sora with Cure (source copy `E:\kh2-work\sora-0215-cure-good.gc`): Magic list, cast, KH2's effect, heal (5 HP to 20), MP refill in 50 s, all seen on the phone. His saves unchanged (md5). S21 still app 50, S8 is his.
- NEXT: the missing effect programs, then Fire, Blizzard, Thunder, Magnet, Reflect (list at the end of `SORA-MOVES.md`); spell sounds; save sphere effects 2 and 0 with the same player.
- Not tested: the pink MP bar after dying during a refill with the fixed build (same fix as the row highlight, which is seen working); speed with and without the effects; Cure while riding.
- `build-jak.sh` said nothing and built nothing when MSYS_NO_PATHCONV was set; it now clears it and prints NOT BUILT.

## RIGHT NOW 8 (2026-12-25, 01:37): SORA, combat done, magic begun
- On the S26 (app 55, clean build, copy of the source `E:\kh2-work\sora-0130-good.gc`): KH2's combo, damage both ways, Sora's 20 HP, enemy HP, EXP, levels, LEVEL UP! box, his data saved beside Jak's slots. Tested by log and picture.
- NEXT: a player for KH2's PAX effects in the engine (beside KhUi.cpp), then Cure whole, then the other spells. Spell scripts: `E:\kh2-work\bdx.py`. Facts: end of `jak\SORA-MOVES.md`.
- Still owed: abilities, chests, trail and hit effect of the Keyblade, sounds, blows that throw him. `[kh]` log lines must go before he gets it as finished. S8 Active is his: hands off.

## RIGHT NOW 7 (2026-12-24, 23:52): SORA IN JAK 1 (mod `oasis-sora`, only on the S26)
- Read `jak\SORA-MOVES.md` (rules, addresses, traps, test commands) and `jak\SORA-MASTER-LIST.md` (his orders). Source `D:\jak-android\mods-own\sora\data\goal_src\jak1\levels\sora\sora.gc`; models and tools in `E:\kh2-work`.
- Works on the S26: his model, KH2's movement, Keyblade in/out, KH2's drops. save point, riding, KH2's gauges + command menu, hit and death moves (00:50, app 54; all in SORA-MOVES.md). Next: combos, EXP, levels, abilities, chests; then magic, forms, summons; then Donald, Goofy, the others; the rest of KH2's screens. `[kh]` log lines are test only: take out before shipping.
- Build: `night\sorabuild.sh`; models `soraart2.sh` on the phone; install `run-as com.oasis.jak sh .../sorains.sh`; test `night\sorasteps.sh`. The S8 Active is in his own use: do not touch it.

## RIGHT NOW 6 (2026-12-24, 22:40): HIS MOUNT MOD "OASiS Free Ride", then Sora (`jak\SORA.md`)
- Source `D:\jak-android\mods-own\free-ride\data\goal_src\jak1` (main file `levels\free_ride\free-ride.gc`). R3 calls the ride you use now, L3 opens CALL A RIDE (up / down pick, right calls), circle gets on,
  triangle gets off anywhere, also in the air, over the sea and in Fire Canyon. A ride stays where it was left. The zoomer's gas is X. Build and install on the S26: `night\ridebuild.sh`, then
  `night\ridesteps.sh <start> <tag> "<steps>"` (it installs by itself; never call ins.sh by hand). Test lines are out since 22:35.
- PROVEN by picture on the S26 (about 670 to 750 MB): Sandover, Rock Village, Fire Canyon, sea, both rides, calling the flut flut while swimming, riding inside a hut, Samos talking to Jak on the zoomer.
  NOT proven: riding through a warp gate, Misty to Sandover border, dying on a ride, off the map, that Fire Canyon / Mountain Pass / Lava Tube can still be finished with it.
- Causes found: a `define`d name keeps 32 bits, a handle has 64 (keep handles in an object); riding animations sit in `eichar-racer+0` / `eichar-flut+0` and must be linked once (`link-art!`);
  `:texture-level 2` for the rides' skeletons; ride models in GAME.fr3 with `OASIS_COMMON_ART="MIS.DGO:racer-ag,SWA.DGO:flut-saddle-ag"` and `"common_tpages": [1119]` (the gauge's pictures).
- It is only on the S26, in its own mod folder with its own saves. Not in the app's mod list yet.

## RIGHT NOW 5 (2026-12-24, 21:45): MODS ON THE PHONE

- His orders tonight: the JakMods list (https://jakmods.dev/mods.json, internet for the Jak app only), download -> install by itself -> download deleted, SEVERAL mods at once; "Free Ride" (zoomer and flut flut anywhere, get off and park anywhere, glitches never crash, textures stay); then "OASiS Jak: Trilogy Sandbox" (a pasted plan he sent): Jak II / 3 vehicles and guns in Jak 1, spawn menu, parked vehicles that stay. Its first milestones: ONE Jak II vehicle driving right in Jak 1, then ONE Jak II gun fired with the normal buttons (the menu only gives it). His own words for it (21:4x): "a gtav stytle mod to spawn veichles but the gun get add called out in jak 1 like jak 2 and same for the jet baoard and all ohter mech veichles in jak 2 and 3". Study first: the list's jetboard-legacy (Hat-Kid/og-j1-board) puts the board in Jak 1 already. NOT started; needs Free Ride's parking first.
- PROVEN: OpenGOAL's compiler on the S26 builds Jak 1 (1318 steps, 17 s) and Bullet Hell (1328 steps, 10.5 s). NOT yet proven: playing what the phone built (96 of 1067 files differ from the PC's in registers/order).
- App 52: Mods.java page, ModBuild.java still a STUB, GameActivity starts --es mod <id> in files/mods/<game>/<id> with its own cfg; the debug port is closed on Android (runtime.cpp).
- Stacking: tools\modstack.py (nearest OpenGOAL release, only the mod's own changes, three-way). Plan for the phone: the same in Java, with the old OpenGOAL goal_src versions packed in the app.
- Mod sources: jak-android\mods-own\free-ride (a helper writes it), test compile folders in the S26's /data/local/tmp/oasis-goalc.

## RIGHT NOW 4 (2026-12-24, 00:07)

**News 09:15 (24 Dec):** factory-assault's crash fixed (level.gc multiplier 1.375 in Jak 3 too; proven S26 + S8). The win test now prints "room left" per level. Order from him: Jak 3 on all three at once,
then Jak II, then Jak 1. `PHONES="S26 S21 S8" GAME=jak3 win-chain.sh 1-62`. S21/S8 drain on the PC's USB: win3.sh skips them under 10 %. After the memory change, missions 1-48 want a rerun on all three.

**News 01:01 (24 Dec):**
- GAME FAULT FIXED: `target-continue` (target-death.gc, Jak 3 AND Jak II) answered 'change-mode with an unset parameter = "no" on the phones: at wascityb-gungame-reset (start/retry of the
  gun course) the gun stayed idle under Jak, no shot, no way out. Now `#t`. Proven on the S26 before/after. S21/S8 don't have it yet (`sync-code.sh S21|S8 jak3|jak2`). `target-turret.gc` = original again.
- Win test: S26 1-39 won. mine-boss = prebot-2 gets 'skip three times (his stage = 1 + broken blockers); films in areas loaded on the way (volcanox, ctyport, hiphog) are loaded by the test.
  A film's wait: `*oasis-film-step*` in scene.gc plus the four sound slots in the log (step 10 = its sound stream isn't free/ready).
- Run it: `j2w\win-chain.sh <from-to> ...` detached, log `win3-run.log`, results `win-jak3.txt`, then `win-check.py jak3`. Stop: `j2w\win3.stop`.

His order (23:17): Jak 3 beatable on all three phones at the same time, then Jak 1 and Jak II, by the scene selector; no lag; same boot time on all.

- **Mission test ("win test")**: start name `oasiswin-<mission>` (pc/pckernel.gc of each game). The game itself declares the mission won, then logs which steps are open.
  `tools: D:\oasis-tools\android\win3.sh <game> <from> <to>` (all connected phones at once, a missing phone is skipped and comes back by itself; stop file `j2w\win3.stop`),
  `win-check.py <game>` = is every mission won and does it open the next. Results `j2w\win-<game>.txt`. It proves the story chain, NOT that a mission can be won by hand.
  - Traps already solved: the message must go to the managers of the mission's own open steps (not `*task-manager*`); a manager waiting for its mission to begin hears nothing
    (third try puts it into "complete"); a turret mission must take Jak out of the turret first; the next film can hide the result.
  - Jak 3: missions 1-12, 14 and 16 won on the S26; 13-62 running since 00:06. S21/S8 did 1-9 / 1-6, then their cables dropped (23:37, 23:51).
  - Jak 1: `oasiswin-village1-hut`: 101 of 101 cells taken, gates 20/45/72/100 reached (S26). Jak II: built and on the S26, not run.
- **S8 speed (Jak 3 arena, 2220x1080, nothing left out)**: chip 22.8 -> 18.2 ms. Cause: 16x anisotropic filtering on every texture; now 2x + half-precision colours + bones by
  mapping on Adreno 5xx (switches OASIS_ANISO, OASIS_SHADER=2, OASIS_MERC_FIX). Built but UNTESTED on the S8: OASIS_TRADE=1 (swap the last picture instead of copying it,
  BlitDisplays.cpp / FramebufferCopier::trade_now), OASIS_PASS=1 for Jak II/3, OASIS_BETWEEN (no gain). Tried without gain: OASIS_NOERR, solid leaves.
  `j2w\jak-s8.apk` (23:53) is newer than what is on the S8. S26/S21 app 34 built (`j2w\jak-34.apk`), not installed.
- Compile scripts echo a wrong exit code in the shell: read the last line of `jakN-logs\4-compile.log`.
- Boot: 3 s fixed splash wait taken out on all; S8 about level with the S21, S26 1.5 s quicker.

## RIGHT NOW 3 (2026-12-23, 23:15)
- Jak 3 starts and plays on all three phones. Next steps, in order: install j2w\jak-31.apk (S26, S21) and j2w\jak-s8.apk (S8); sync-code.sh for jak1, jak2, jak3 on S26 + S21 (oasis-lag-ratio); resume walk3.sh jak3 9 62; S8 4-8; then jak2, jak1. Look at every sheet (walk-sheet.sh). Black pictures at arena-fight-1 (S21 start, S8 end) not explained yet.
- "Opened and moves work" is what the walk proves; no mission has been played to its end by a test yet.
- S8 speed in Jak 3 (26-31/s): chip 22-29 ms (geometry and about nine interruptions of the main picture by off-screen pictures, OASIS_PASSES), drawing thread 25-30 ms (OASIS_GLTIME=1 lists each kind of call). Warp.cpp no longer copies the screen when nothing is drawn from it (all phones).
- Copies over the cable: the last file came out short; phone-copy2.sh and sync-code.sh pad the end.

## RIGHT NOW 2 (2026-12-23, 22:50): three games, three phones (S26 RFGL332KEHN, S21 R5CRB169PXY, S8 Active 9889953633564f434a)

- Two engine builds from ONE source (D:\jak-android\src): D:\jak-android\build (S26/S21; `build-jak.sh <n>` packages) and E:\jak-build-s8 (ARMv8.0 for the S8; `s8-build.sh`, app j2w\jak-s8.apk). Never package both at the same time.
- S8-only defaults (`!defined(__ARM_FEATURE_ATOMICS)` or Adreno 5xx): glFlush after the eyes, fast cores, strips -> triangles at level load. Reasons beside the code, marked [OASiS]. All OASIS_* switches are for tests and off by default.
- Jak 3: data E:\jak3-data (tools\jak3-build.cmd whole, tools\jak3-compile.cmd after an edit). Copy to a phone: `D:\ratchet-port\phone-copy.sh <phone> jak3:en jak3:all` (only what is missing; sizes compared; after a recompile the .CGO/.DGO files must be sent again: same size is not same file).
- Limiter (pipelines\opengl.cpp): see CHAT-LOG 22:3x. Do not make it permanent again.
- What a scene SHOULD look like: C:\oasis-jak-pc\ref.ps1 -Scene <start point> (PC engine, silent copy).
- Same test on all: trio.sh; one phone filmed: film.sh.

## RIGHT NOW (2026-12-23, 20:05): SCENE SELECTION for the phone app (his DVD-chapter idea and his specification: whole content, honest statuses)

- Lists come only from the games' code and text: `D:\jak-android\tools\chapters.py` -> chapters.json; `inventory.py` -> everything the code holds; `coverage.py` -> COVERAGE.md + chapter-status.json (goes to files/launcher on the phone). After a change of chapters.json its text must be put into launcher.html again (`var CHAP`).
- Jak II start names (oasis-start.txt, pc/pckernel.gc + pc/progress/progress-static-pc.gc, in BOTH src and data): a mission name, `step-<node name>`, `cut-<scene name>`, or a continue point. Compile: tools\jak2-compile.cmd (17 s). Send app + new files to both phones: tools\both-phones.sh (skips a phone where Jak is open).
- Walk: `D:\oasis-tools\android\jak-chapters.sh <S26|S21> <jak1|jak2> <seconds> <from> <to> [story|steps|cuts|areas]`: picture to shots\ch, result to j2w\chapters-<game>.txt. Look at every picture, then write its name into j2w\render-ok.txt.
- 20:20: the empty city is fixed (level.gc DEBUG_LEVEL_HEAP_MULT 1.375, OpenGOAL issue 4424; CHAT-LOG 20:12). Before chasing any ARM fault look in open-goal/jak-project issues and pulls for "arm64" / "Apple Silicon" first. App 27 is on the S21, 26 on the S26.
- NEXT: install 27 on the S26; walk all 756 entries (about 25 s each); pictures -> ch-<game>-<name>.webp in files/launcher; fix what fails.
- OWED: Jak 1's 163 cutscenes (belong to the characters: play-anim! by current-task/current-status) and its 115 tasks; the 27 Jak II steps and the missions without a start point; "after the mission" starts; opening the list from inside the game (L3+R3); the harmless abort on exit (msaa_samples rubbish in make_fbo).

## ANDROID PORT (started 2026-12-23 night, his words: "start jak and then finish the rest ... i am exiticted for jak on arodird as a native port and
moc up the per luancher ... semiler to kh1 but own style keeping jak dev art style"; "for jak the idea is making are own open goal andoiord port and
they handle most of the work"; private, never released)

STUDIED, nothing built (source read: jak-project-0.3.9 in this folder):
- GAME CODE ON ARM IS ALREADY IN THE SOURCE: the GOAL compiler has an ARM64 code generator (goalc\emitter\IGenARM64.cpp, 3,301 lines; x86's is
  2,460), chosen with goalc's instruction-set option ("x86" or "arm64", goalc\main.cpp lines 45-81), and the engine has its ARM kernel routines
  (game\kernel\asm_funcs_arm64.s, picked by game\CMakeLists.txt lines 2-19 when the processor is arm64/aarch64). So no emulation and no
  translation layer is needed: the game's own code can be compiled for the phone's processor. NOT yet checked: whether that generator is complete
  enough to run Jak 1 (18 TODO/not-reached marks in the file), and whether goalc on the PC can emit arm64 objects (cross-compile) or must run on ARM.
- PROVEN 2026-12-23 22:4x: JAK 1'S WHOLE GAME CODE COMPILES FOR ARM ON THE PC. Folder D:\jak-android\data (pristine goal_src, custom_assets,
  game\assets, decompiler\config from this source; iso_data + decompiler_out COPIED from his E:\open goal\active\jak1\data, which is untouched).
  Command (from D:\jak-android): D:\jak-project\out\build\Release\bin\goalc.exe --game jak1 --instruction-set arm64 --proj-path D:\jak-android\data -c (mi)
  Result: out\jak1\obj 1,039 files (his x86 install: 1,039), out\jak1\iso 320 files (his: 322; KERNEL.CGO, ENGINE.CGO, GAME.CGO present).
  The 2 missing are the custom "test-zone" level, the only thing that failed (logs D:\jak-android\mi-arm64*.log); not part of the game.
  NOT proven: that the ARM code RUNS (needs the engine on ARM).
- AVX (his question): phones have no AVX. The source already carries third-party\sse2neon and an ARM branch in CMakeLists.txt (line 145,
  written for Apple Silicon); 10 files use _mm_ calls (vu.h 34, background_common.cpp 79, Merc2.cpp 11, OceanMid_PS2.cpp 1, SkyBlendCPU.cpp 38,
  jak1 generic_merc.cpp 5, TFrag3Data.cpp 15, crc32.h 2; simd_util.h is the switch). Our Android build must take that ARM branch.
- Jak 2 and 3 (his word): the launcher and app take them too once he dumps those discs; the source has all three.
- GRAPHICS IS THE REAL WORK: the renderer is desktop OpenGL (shaders "#version 410 core", 92 shader files in game\graphics\opengl_renderer\shaders;
  ImGui started with "#version 410"/"430", game\graphics\pipelines\opengl.cpp lines 304-306; loader glad). The phone has OpenGL ES 3.2 / Vulkan.
  Desktop-only calls counted so far: glPolygonMode (4 places), GL_PRIMITIVE_RESTART (8; ES has the FIXED_INDEX form only). Each shader needs an ES
  header and precision lines; every desktop-only call needs an ES path.
- 11 engine files use PC processor intrinsics (immintrin/_mm_): each needs an ARM path (or the sse2neon header approach, to be decided on reading them).
- The phone app itself as for the other four: own app (com.oasis.jak), own launcher in Jak's art style, data pack built on the PC from his disc
  (OpenGOAL already extracts and rebuilds the game data on the PC: the phone needs only the built out\ files, not the disc image), no INTERNET.
- ENGINE FOR ANDROID, STATE 2026-12-23 23:xx: source copy D:\jak-android\src (pristine 0.3.9 + our Android edits, each marked "OASiS Android"), build
  dir D:\jak-android\build (NDK 29, arm64-v8a, android-29, Ninja; target "runtime"). Edits so far: CMakeLists.txt (no libcurl/discord-rpc on
  ANDROID; OASIS_SIMD_FLAG = -march=armv8.2-a+crc in place of -mavx), game\CMakeLists.txt (android_net_stubs.cpp; asm_funcs_arm64_android.S =
  the Apple-spelt asm file with ; -> // and no leading underscores; GLESv3/EGL/log/android), game\runtime.cpp (MAP_32BIT branch),
  common\util\os.cpp (no sysctlbyname), common\cross_os_debug\xdbg.cpp (no x86 ptrace registers), third-party\imgui\CMakeLists.txt (ES3).
  **BUILD 6 (2026-12-23 23:5x): THE WHOLE ENGINE LINKS FOR THE PHONE.** D:\jak-android\build\game\gk, 89.8 MB, ELF64 AArch64, needs only
  Android's own libraries plus the ones built beside it (libSDL3, libimgui, libcommon, ...). Also changed on the way: common\CMakeLists.txt (no
  stdc++fs), game\CMakeLists.txt (no separate pthread), the asm file keeps its leading underscores (the C++ side asks for "_stack_call_arm64").
  Command: D:\oasis-tools\android\sdk\cmake\3.31.6\bin\ninja.exe -C D:\jak-android\build gk   (logs D:\jak-android\build1..6.log)
  NEXT: it is a command-line program, not an app, and has NEVER RUN. To do: build it as the app's library (SDL's Android activity), put the ARM
  game data (D:\jak-android\data\out) on the phone, first start, then the desktop-OpenGL renderer -> OpenGL ES.
- **FIRST RUNS ON THE PHONE (2026-12-22 20:0x phone clock), no picture, as a bare program from /data/local/tmp/jak** (gk + lib\*.so stripped from
  D:\jak-android\stage; data\out\jak1\iso + fr3 (fr3 copied from his install), data\game\assets, data\goal_src\user; 1.5 GB). Command (adb shell):
  cd /data/local/tmp/jak && LD_LIBRARY_PATH=/data/local/tmp/jak/lib HOME=/data/local/tmp/jak/cfg timeout 60 ./gk -v --no-display --game jak1
  --proj-path /data/local/tmp/jak/data --config-path /data/local/tmp/jak/cfg -- -boot -fakeiso > run3.log 2>&1 < /dev/null
  Run 1: stopped at "Your CPU does not support AVX" (fixed: game\main.cpp skips that check on Android; os.cpp says NEON true). Run 2: missing
  data/goal_src/user (pushed). **Run 3: the ARM GOAL code RUNS: KERNEL.CGO, all 346 objects of GAME.CGO, the title level (369 "link finish"),
  "(play :use-vis 0 :init-game 0) has been called!", then SIGSEGV after 4 s in GOAL code: pc = game base + 0x15B9574, a write to base+0xFFFFFFFF+2
  (x0 = 0xffffffff: a -1 used as a pointer).** Also seen: "Cubeb init failed" (no sound for a bare program), and the game's own printed strings
  come out as garbage bytes ("NOTICE: loaded title-vis, <garbage>", "[FAKEISO] failed to find <garbage>", "Error loading subtitle"): look at
  that first, a wrong string/argument path on ARM may be the same cause as the crash. Engine was rebuilt with -DANDROID_STL=c++_shared (build 7/8).
  **RUN 4 (build 9, 2026-12-22 20:2x phone clock): PASS for "the game code runs". Cause of run 3's garbage and crash: plain "char" is UNSIGNED
  on Android's ARM (signed on x86 and Apple ARM); fix = -fsigned-char in src\CMakeLists.txt (OASIS_SIMD_FLAG).** With it: text prints clean
  ("NOTICE: loaded title-vis, 193216 bytes"), subtitles and common text load, "Load music village1", "GAMEPLAY: enter title", village1 (VI1.DGO,
  55 objects) loads, the intro stream NDINTRO.STR is read, and the game kept running the full 40 s until the test's own timeout (exit 124).
  NOT proven: anything drawn (no display), sound ("Cubeb init failed"), speed. Log on the phone: /data/local/tmp/jak/run4.log.
  NEXT: the app (SDL activity; gk's main as the app library), then the renderer on OpenGL ES.
- **THE APP (2026-12-22 20:1x phone clock): com.oasis.jak "Jak and Daxter Collection Edition", project D:\oasis-jak-android, build script
  D:\oasis-tools\android\build-jak.sh N** (ninja target "main" = libmain.so: game\android_main.cpp SDL_main -> the engine's main as gk_main; every
  .so + libc++_shared stripped into jniLibs; Gradle). GameActivity.java extends SDL's SDLActivity (SDL's Java copied from third-party\SDL\android-project),
  passes -v --game jak1 --proj-path <files>/data --config-path <files>/cfg -- -boot -fakeiso; engine log -> files/log.txt (OASIS_JAK_LOG);
  test switches: --ez mute true (OASIS_JAK_MUTE, player.cpp), --ez nodisplay true, --es env "A=1;B=2". No INTERNET permission.
  DATA lives in /data/data/com.oasis.jak/files/data and must be copied AS THE APP (adb shell "cd /data/local/tmp/jak && tar cf - data | run-as
  com.oasis.jak tar xf - -C files"): he tapped the first build and it closed because data pushed by the shell user gave "Permission denied ... data/log".
  ICON: he rejected my own drawing ("i dont like the icon"); now the PC port's own three window icons (game\assets\jak1|2|3\app256.png: orange,
  purple, blue) composed on dark blue: D:\oasis-jak-android\icon\jak-432-v3.png (copy: ps2-android\mockups\jak-app-icon-v3.png). His verdict open.
  **App run 1 (build 2): the engine starts inside the app and loads the game; display fails as expected: "Could not initialize OpenGL / GLES
  library ... OpenGOAL requires OpenGL 4.3", then SIGSEGV (fault addr 0x141d0, EE thread) because there is no display. Also "Cubeb init failed"
  inside the app too: the sound library has no Android backend built in yet.** Log copy: D:\jak-android\app-run1.log.
  NEXT: (1) OpenGL ES 3.2 context + ES loader + shaders (game\graphics\pipelines\opengl.cpp:128-143, 239; 92 shader files), (2) cubeb's Android
  backend (AAudio/OpenSL), (3) a clear on-screen message instead of closing, (4) the launcher in front (approved mock-up v2 + music + his notes).
  The test copy in /data/local/tmp/jak (1.5 GB) is still on the phone: delete it when the app copy is proven.
- **FIRST PICTURE ON THE PHONE (app build 7, run g4, 2026-12-22 20:23 phone clock): the TITLE SCREEN draws** (logo, PRESS START, sky, flying
  birds/objects; ran the whole 35 s test). Picture: ps2-android\jak-first-picture-on-phone.png. How: OpenGL ES 3.2 context (opengl.cpp),
  game\graphics\android_gles_shim.cpp (fetches the 117 used gl calls by name, stands in for the 8 ES lacks), and the 92 shader files converted
  on the PC by OUR tool D:\jak-android\tools\es_shaders.py (GLSL 4.10 -> GLSL ES 3.20, every change checked by the NDK's glslc; hand fixes
  listed in its FIXES with reasons; output D:\jak-android\shaders_es, pushed to files/data/game/graphics/opengl_renderer/shaders).
  WRONG IN THAT PICTURE: (1) level geometry is BLACK silhouettes: log "texture resource is NULL, no level was specifed" in tfrag buckets = the
  time-of-day colour texture (was 1D, now 2D one texel high) is not reaching the shader; also "client array pointers are not allowed for a non
  zero vertex array object" and "program used to locate the uniform is not a program object" at [end] (ImGui/debug draw?). (2) Android's
  status and navigation bars are showing: the game screen is not immersive yet. (3) "noperspective" dropped from sky shaders: compare the sky.
  Test command: bash D:\oasis-tools\android\jak-run.sh <label> <seconds> [install]  (checks the phone is free, cools, muted, picture, log, closes).
  **RUN g5 (app build 8): THE WORLD DRAWS IN FULL COLOUR, FULL SCREEN** (sheet ps2-android\jak-run-g5-sheet.png: Sandover huts, palms, sea,
  sky at several times of day behind the logo; no Android bars). Fixes, each from the phone's own log: GL_UNSIGNED_INT_8_8_8_8 with no data ->
  UNSIGNED_BYTE in the shim (the black scenery), mip framebuffers on attachment 0 (opengl_utils.cpp), ImGui "#version 300 es", SDL_WINDOW_FULLSCREEN.
  The only GL messages left are the driver's own notes "Packing allocations for resource" (severity note, not errors).
  OPEN: (1) the boot logos: at 5 s the picture is Daxter alone on black, at 9 s all black, then the title: the Sony / Naughty Dog logo art is not
  drawn (he saw it too: "the nuagty dog intro got skipped"). Compare with a PC run frame by frame; find which bucket draws the logos.
  (2) sound: "Cubeb init failed". (3) controller/touch untested. (4) sky without "noperspective": compare. (5) speed/heat unmeasured.
  **SOUND (app build 10, run g7): the stream opens** ("cubeb_init = 0, backend = aaudio", no "Cubeb init failed"). Cause: cubeb's own pick
  on Android was opensl, whose get_min_latency returns -4 (not supported); player.cpp now asks for "aaudio" by name first. Tested muted only:
  NOT HEARD yet. HIS REPORTS after trying build 8 himself: boot intro/logos not shown; "some asset and map take a moment to pop in or dont at
  all ecxist or load yet". HIS RULE for this port: "fallow open goal own guide on how they did to make it work for are andoird verison as 1,1
  to as posibsle" = their source and build, Android-only changes marked, PC behaviour is the reference.
  **BOOT INTRO: PASS (run g8, build 10, a picture every 2 s; sheet ps2-android\jak-run-g8-boot-sheet.png vs the PC's D:\jak-android\pc-boot-sheet.png,
  made by jak\tools\jak-boot-shots.ps1):** "Sony Computer Entertainment America presents", Daxter alone on black (that IS how it starts on PC
  too), the Naughty Dog logo sliding in with Jak and the red stamp, then the logo burst and the title. Nothing is skipped; my earlier pictures
  at 5 s and 9 s simply fell between events, and what he saw was the all-black build. Still open from his play: scenery popping in late or
  missing ("some asset and map take a moment to pop in or dont at all ecxist or load yet"): measure against the PC at the same camera cuts.
  **INPUT (build 11, run c3): PASS by keyboard.** START at "PRESS START" opens the game's own menu (NEW GAME, LOAD GAME, OPTIONS, SECRETS,
  QUIT GAME, BACK in the Precursor frame), D-pad down moves the cursor (sheet ps2-android\jak-run-c3-menu-sheet.png). keyboard_enabled is true
  by default on Android (settings.h). Tests press keys ONLY through D:\oasis-tools\android\jkey.sh (refuses unless the Jak game screen is in
  front; ENTER 66 = START, SPACE 62 = X, arrows = D-pad, WASD = stick). A test's "input gamepad" presses are NOT seen (not a real device).
  NOT TESTED: his real Xbox pad (it was not connected to the phone; the engine handles pads plugging in: SDL_EVENT_GAMEPAD_ADDED).
  NOT BUILT: on-screen touch controls.
  **NEW GAME PLAYS (build 11, run p1, D:\oasis-tools\android\jak-play.sh: START, NEW GAME, CONTINUE WITHOUT SAVING, 100 s):** the opening
  film runs on the phone: credits on the purple sky, Jak's close-up, the boat to Misty Island, Gol and Maia (sheet
  ps2-android\jak-run-p1-opening-sheet.png). MEASURED at 100 s: drawing thread 52 % of one core, EE 7 %, IOP 7 %, sound 4 %; battery
  31.6 -> 32.3 C over the run. OPEN from this run: (1) the picture is 16:9 in the middle with black bars left and right, and a darker
  strip shows inside each edge of the picture: set the game's aspect to the screen's (its own display settings) and find what draws the strip.
  (2) log: "[ocean-near] ... less than 3 vertices" repeated each frame (a draw call with under 3 vertices; ES reports it, desktop GL does not).
  (3) real play after the film (walking in Sandover), pop-in, saving, his Xbox pad: not tested.
  TOOL SWITCH (build 12): OASIS_JAK_DUMP_AUDIO=<file> writes the game's own sound output (raw s16 stereo 48 kHz) to a file.
  **HIS ASKS 2026-12-22 night (queue, in his order):** (a) "make it sure it the screen cutscenes and gameplay" = fill the screen in films too:
  DONE in the phone's game code (main.gc letterbox, *oasis-film-fill* #t; OpenGOAL forces 16:9 side bars in films on purpose), test p2.
  (b) "it seem a little slow ... lagging a bit maybe or seems slow in trasntions or loading": MEASURE (jak-play.sh now prints frame pacing
  from SurfaceFlinger); loading = time each level load takes in the log vs the PC. (c) "make sure open goal own mod support work for us as
  well so i cna use stuff like project sandover and other mods": OpenGOAL mods are forks of the source (their own goal_src, custom levels,
  sometimes C++ changes) plus texture packs. For the phone each mod = its GOAL code compiled with --instruction-set arm64 + its data, as a
  second game folder the launcher's Mods tab lists; texture packs = files in data\texture_replacements. NOT STARTED; study how their launcher
  installs a mod (launcher-study) first. He told an OpenGOAL developer openly about the private phone build; waiting for their answer.
  SOUND PROVEN (run m1): the game's own output written by OASIS_JAK_DUMP_AUDIO is real audio (76 s, mean -31.9 dB, peak -13.7 dB).
  LAUNCHER MUSIC: D:\jak-android\launcher-files\music.ogg (50 s of that recording from 26 s in = the title screen's own music) is in
  files/launcher on the phone; the launcher playing it is NOT checked yet (needs his ears or an unmuted moment).
  **BUILD 13 (installed 2026-12-22 21:02), run p6 WITH SOUND (his word: Jak phone tests play sound; JAK_MUTE="--ez mute true" for a silent one):**
  - FILMS FILL THE SCREEN: PASS (sheet shots\jak-p2-sheet.png). Left: lighter/darker vertical strips in the purple credit sky at the old
    4:3 and 16:9 edges (a full-screen layer of the film not as wide as the picture).
  - PACE, the game's own log line "[OASiS] pace" every 300 frames (opengl.cpp, after the swap): 60.0/s with worst gap 17 ms in 17 of 25
    windows through title, menu and the opening film; first window (boot) 43.7/s; hitches of 31-107 ms, 1 to 3 per window, in 8 windows,
    and two windows with 34 and 40 frames over 20 ms (level and film-part loads). So it is NOT slow overall; the lag he feels is at loads
    and transitions. Next: time the loads against the PC, look at the two bad windows in the log (what loaded then).
  - VOLUME: output gain +9 dB by default (player.cpp; from the measured -13.7 dB peak; OASIS_JAK_GAIN=<percent>, 100 = PC level). His report
    before it: "even at full vulome it seems kinda quit ... the auido is fine". His verdict on the louder build: open.
  - "failed to find SAISB STR" (79 lines): that file is not in his PC install either (same on PC); not ours.
  - COMMONJ.SBK is in his PC install's out\jak1\iso and not in D:\jak-android\data\out\jak1\iso (Japanese common sounds): copy it.
  - Android's "dumpsys SurfaceFlinger --latency" gives no rows for our surface on Android 17 (tried twice): do not use it.
  - HE IS PLAYTESTING build 13 himself ("it seems playable now ready to test for a few level"). After his play read files/log.txt
    (pace lines, errors) BEFORE starting any test (a test start overwrites it). Untested by me: his Xbox pad, saving, play after the film.
  **MODS ON THE PHONE: STUDY (2026-12-22, from OpenGOAL's launcher source, src-tauri/src/commands/features/mods.rs and
  schemas/mod-source/v1/types.ts; nothing built):**
  - HOW THEIR LAUNCHER DOES IT: a mod is a whole release of a fork (its own gk, goalc, extractor and data), downloaded per platform from a
    "mod source" JSON (ModInfo: displayName, description, authors, tags, supportedGames, versions[] with assets per platform, cover and
    thumbnail art, externalLink; texturePacks use the same type) and unpacked to <install>\features\<game>\mods\<source>\<mod>, with
    _metadata.json beside it. It then runs THE MOD'S OWN programs from that folder: extractor <iso_data\game> --folder --decompile --game
    <game>, then --folder --compile, then gk -v --game <game> --config-path <...\mods\<source>\_settings\<mod>> -- -boot -fakeiso.
    Each mod therefore has its own settings and saves folder (the _settings one), apart from the plain game's.
  - WHAT THAT MEANS FOR THE PHONE: the mods' programs are x86 PC programs, so a mod cannot be dropped in as it is. Per mod, on the PC:
    its SOURCE (the forks are public), its decompile step on his own iso_data (makes its levels and art), its GOAL code compiled with
    --instruction-set arm64, and, if the fork changed the C++ engine, that fork's engine built with our Android edits (a second libmain).
    On the phone: files\mods\<mod>\data + files\mods\<mod>\cfg (own settings and saves, as theirs), started by GameActivity with
    --proj-path / --config-path pointing there; the launcher's Mods tab lists what is in files\mods and shows _metadata.json.
  - NOT KNOWN YET (look up, do not guess): whether Project Sandover changes C++, which OpenGOAL version it is based on, and whether its
    goalc has the arm64 back end. First mod to try: Project Sandover (his pick). Texture packs: how the launcher installs them is not in
    those two files; the engine reads data\texture_replacements.
  **HE FINISHED GEYSER ROCK ON THE PHONE (build 13, 2026-12-22 ~21:10): "i finihsed gysyer rock good job it seem allmost beatable".**
  From the log of the session he was still in (copy D:\jak-android\app-his1.log, read only, 6 minutes): his Xbox pad was found ("Found 1
  controllers") and plays; the game SAVED (files\cfg\OpenGOAL\jak1\saves\BASCUS-97124AYBABTU!\bank0.bin, bank1.bin); pace: 61 of 70
  five-second windows at 60/s, 6 at 55-59, 3 under 55 (slowest 43.6), 23 windows with a frame over 34 ms, worst gap 87 ms, 1,862 of
  21,000 frames over 20 ms. TO FIX NEXT (when he is done; never while he plays):
  (1) "[ocean-near] ... less than 3 vertices" 31,926 times = every frame: a draw call with under 3 vertices; ES reports it and the engine
      logs each one (work and a 39,000-line log). Skip such draws in android_gles_shim.cpp, then look at why ocean-near sends them.
  (2) "ERROR: sp-launch-particles called during processing, and queue is full" 3,390 times: check whether the PC prints it in the same place.
  (3) the hitch windows: match their times to loads in the log.
  (4) "Failed to find texture ... sky-direct" once; "loader stall on art sage-intro-sequence-e" 3.
  **FRAME DROPS ON SENTINEL BEACH (his report while playing build 13: "there some frame droping in the arena i am in"), from the log read
  during his play (D:\jak-android\app-his3.log):** 60.0/s with 17 ms gaps for minutes, then from the moment "GAMEPLAY: enter beach" 54.6-56/s
  with 70-80 of every 300 frames over 20 ms. In those same seconds the log has ~165 "[ocean-near] less than 3 vertices" errors per second
  and nothing else; before them, none. Phone not hot (34.4 C) and not capped; drawing thread 69 % of a core. So the suspect is the error
  path itself (driver report + a log line written per empty ocean bucket, about 3 a frame). BUILD 14 (built, NOT installed: he is playing)
  skips triangle draws with under 3 vertices in android_gles_shim.cpp (sh_draw_elements / sh_draw_arrays). CHECK after install: the beach
  at 60/s with zero such lines; if it still drops, the ocean drawing itself is next.
  READ-ONLY LOG WATCH while he plays: D:\oasis-tools\android\jak-watch.sh <label> (his word: "watch the log well i play it").
  **CAMERA STUTTER (his words while playing build 13: "it feel more like a camera stutter when moving around not really lag but lag at the
  same time").** Measured: the game hands over 60 pictures a second evenly (17 ms gaps) but the screen runs at 120 Hz while the game is up
  (dumpsys display: mActiveRenderFrameRate=120.00002), so pictures can land 1, 2 or 3 refreshes apart. BUILD 15 (built, NOT installed):
  GameActivity asks for preferredRefreshRate 60 for its window (OASIS_JAK_HZ=<rate>, 0 = off). CHECK after install: dumpsys display shows
  the render rate at 60 while the game runs, and his eyes on a camera pan. If the request is not honoured: SDL_GL_SetSwapInterval(2) at 120 Hz.
  Build 15 also holds build 14's fix (no triangle draws under 3 vertices).
  **BUILDS 15 AND 16 (2026-12-22 ~21:30), he had closed the game; his saves+settings backed up first to D:\jak-android\his-saves\<time>\cfg.tar.**
  - Build 15, run p7: ocean "less than 3 vertices" lines 0 (PASS). The 60 Hz window request was NOT honoured (mActiveRenderFrameRate stayed
    120.00002 while the game ran). His word after it: "that much better".
  - Build 16, run p8: swap interval = screen rate / game rate inside the game (opengl.cpp, log line "[OASiS] swap interval"); pace still
    60.0/s with 17 ms gaps in most windows. BUT THE LOG SAYS THE INTERVAL WAS REFUSED ("Unable to set the EGL swap interval": Android's
    EGL takes 0 or 1 only), so build 16 changes nothing for the stutter. BUILD 17: GameActivity also picks the screen's own 60 Hz mode if
    listed (preferredDisplayModeId) and calls Surface.setFrameRate(60, FIXED_SOURCE, ALWAYS) on the game surface. Camera pan: HIS eyes, open.
  - BUILD 17, run p9 (installed 2026-12-22 21:23): SCREEN AT THE GAME'S RATE: PASS. "mActiveRenderFrameRate=60.00001" while the game ran
    (120.00002 in builds 13-16); the screen lists two modes, 1080x2340@120 and @60, the 60 one was asked by id; pace 60.0/s, 17 ms gaps.
    After the game closed the screen was read again (see CHAT-LOG). Camera pan by eye: his to say. Beach at 60/s on build 16: not yet seen
    (needs his save loaded; do it on a backed-up save, restore after).
  - NEXT, his order 2026-12-22 21:2x: "make sure it beatable and make are own cheat and stuff for and scene slecttor like we did other
    games we ported". The game's own parts to build on: pc\pc-cheats.gc (18 cheats: eco-green/red/blue/yellow, invinc, sidekick-blue,
    tunes, sky, mirror, big-head, small-head, big-fist, no-tex, hard-rats, hero-mode, huge-head, big-head-npc, oh-my-goodness) and the 76
    continue points in engine\level\level-info.gc ("training-start" ... "finalboss-fight"; (start 'play (get-continue-by-name *game-info*
    name))). Way in from the launcher: a new kernel function for the game code to read a start switch (kmachine.cpp make_func_symbol_func
    + define-extern), off unless the launcher sets it. Cheats off by default; never on against his real save in a test.
  **QUEUED BY HIM 2026-12-22 ~21:25 (after the work in hand; "keep working other stuff"):** (1) "make sure other opengoal mods can work on
  my open goal port this should help project sand over work" = the mod path in the study above must be general (any OpenGOAL mod), not
  one made for Project Sandover. (2) "the anroid ray tracing can be made for my phone only" = THE "NO RAY TRACING ON THE PHONE" RULE IS
  LIFTED by him for a later, phone-only feature (off by default, measured, never under 60/s: features-never-tank-fps). His other AI's
  note (material, not orders): one shared layer for all ports fed colour + depth + camera matrices (screen-space reflections, ambient
  occlusion, temporal accumulation), true hardware rays later only if the phone's Vulkan lists VK_KHR_ray_query (NOT CHECKED). Nothing built.
  **SCENE SELECTOR + CHEATS, FIRST HALF (builds 18-19, 2026-12-22 ~21:35):**
  - WORKS: "am start ... --es scene beach-start" starts the game straight on Sentinel Beach, no save loaded (sheet shots\jak-s3-sheet.png;
    log "[OASiS] start file: continue beach-start cheats on #x0 off #x0"). Test script D:\oasis-tools\android\jak-scene.sh <label>
    <continue name> <seconds> [cheat bits] (copies pc-settings.gc before, puts it back after).
  - HOW: GameActivity writes cfg\OpenGOAL\jak1\settings\oasis-start.txt on EVERY start ("<continue or -> <cheats on> <cheats off>");
    pc\pckernel.gc oasis-start-read (called at the end of that file, at load) reads it; engine\game\game-info.gc initialize! uses the
    name once in place of "title-start". FIRST TRY CRASHED THE GAME AT BOOT ON HIS PHONE for a few minutes (read done inside initialize!:
    alloc_heap_object <- memset, wild address); fixed by reading at load time; plain start proven again (run g9).
  - NOT DONE: cheats_on bits never tested; the launcher's own menu for scenes and cheats (names for the 76 continues, 18 cheats, our own
    additions); controller navigation in it.
  **CHOPPY IN PLACES: CAUSE MEASURED (build 19, "[OASiS] frame" log line), FIX BUILT, NOT YET ON THE PHONE (build 20).** His words on build
  17: "it still cxhooppy frame moving in some places of the enitre game not laggyt just choopy". Sentinel Beach on builds 18/19 (ocean
  errors gone, screen at 60): still 54.5/s, 75 of 300 frames over 20 ms. Per frame there: work (game + drawing calls) 6.0 ms, the game's
  limiter sleep 4-6 ms, swap 6-9 ms average and up to 27; in light places swap 0.6 ms. The limiter sleeps BEFORE the swap and a tile-based
  phone graphics chip does its work at the swap, so it starts late and misses the refresh. BUILD 20: when vsync is on and the screen's
  rate is within 1.5 of the game's, no limiter sleep (opengl.cpp, oasis_screen_paces). Built 21:36; the phone was in his hands (a popup
  in front), so NOT installed. NEXT: install when free, bash jak-scene.sh s5 beach-start 50, want 60.0/s and swap near 0-10 ms steady.
  If the beach still misses: the graphics chip's own time (resolution 2340x1080, msaa, which bucket) is next.
  **BUILD 21 (installed 2026-12-22 ~21:45): SENTINEL BEACH AT 60.0/s, PASS (run s6).** Every window after the load: 300 frames in 5.00 s,
  0 frames over 34 ms (builds 13-20: 54-57/s, 6-27 over 34 ms in each window), limiter sleep 0.0 ms, swap 0.7 ms. Build 20 had the same
  idea but never switched on (it asked SDL for the screen's rate; SDL kept saying 120 after Android gave the window 60). Build 21 measures:
  limiter off, 60 frames timed, back on only if they come faster than 90 % of the game's frame time (opengl.cpp, oasis_limiter_needed).
  Left: gaps at the swap call wander 17-21 ms (1-3 frames a window just over 20 ms); whether that is seen on screen is HIS eyes.
  HIS ORDER 2026-12-22 ~21:45: "if finihsh jak start port my other 8 iso and finish the work on the other games".
  JAK LEFT, in order: launcher menus for scenes + cheats (and test a cheat bit), launcher tabs with real functions + controller navigation +
  check the menu music plays, mods (general path, Project Sandover first), play further than the beach (beatable), Jak II/3 on his dumps,
  delete /data/local/tmp/jak and jakl test copies (1.5 GB), COMMONJ.SBK copy, phone-only ray tracing later.
  **JAK II ON THE PHONE: BOOTS TO ITS TITLE AT 60.0/s (2026-12-22 ~21:50, run j2a, sheet shots\jak-j2a-sheet.png).** His disc file
  C:\Users\dusti\Desktop\Jak II.iso (4,410,671,104 bytes, read only; NTSC-U SCUS-97265, validated). HIS WORDS: "it goes into the main
  opengoal luncher how they do it for andorid though so we dont have to keep makeing a new luancher everytime it shuld jist read my iso
  like the open goal on pc does".
  - HOW (as OpenGOAL's PC launcher does it, its own extractor.exe v0.3.9): D:\jak-android\tools\jak2-build.cmd = --extract --validate,
    then --folder --decompile, then --folder --compile --instruction-set arm64, all with --proj-path D:\jak-android\data --game jak2.
    Logs D:\jak-android\jak2-logs. "Successfully built all 2683 targets"; 300 of 300 sampled .o files hold ARM64 code.
  - ON THE PHONE: data\out\jak2\fr3 (626 MB) + data\out\jak2\iso (4.2 GB, 605 files) pushed and tar-copied into files/data/out/jak2.
    Same app, same engine build 21: "am start ... --es game jak2". The launcher's installed("jak2") tests for that folder, so its Jak II
    slot is live with no new app build (NOT yet looked at in the launcher by picture).
  - SEEN: Dolby screen, Haven City fly-over, Jak II logo, "Press the Start Button"; no crash in 55 s.
  - NOT TESTED: START / new game / the opening film / play / saving / sound by ear / Jak 1's 60 Hz and film-fill edits in Jak II's code
    (pckernel edits were Jak 1 only: scene selector and film fill are NOT in Jak II).
  - LOG ERRORS TO CHASE: "[particles] OpenGL error ... unable to convert formats between the source and destination buffers" every
    frame at the title (a blit between unlike formats, ES is stricter than desktop GL); "Packing allocations for resource" = driver chatter.
  - The phone cannot yet do extract/decompile/compile itself: PC does it, adb copies. Jak 3 the same way when his dump arrives.
  **JAK II, BUILD 23 (installed 2026-12-22 ~21:55): MENU, NEW GAME AND THE OPENING FILM WORK (runs j2e, j2f, j2g; sheet
  shots\jak-j2g-sheet.png).** START (after "Press the Start Button" shows, ~50 s from launch) opens New Game / Load Game / Options / Quit
  Game; New Game asks "Select file to save to" (4 Empty + "Continue without saving"); tests go down x4 and confirm that, so NO save is
  written (files/cfg/OpenGOAL/jak2 holds only settings). Opening film plays at 60.0/s: Sony line, Jak, Samos, the rift gate.
  Test script: D:\oasis-tools\android\jak-steps.sh <label> <game> <end s> "<s>:<keys> <s>:- ..." (keys through jkey.sh, picture 2 s
  after each step, sheet at the end).
  - Build 22: GlowRenderer.cpp probe depth texture keeps DEPTH24_STENCIL8 on resize (ES copies depth only between equal formats; the
    "[particles] unable to convert formats" error every frame is gone, 0 lines).
  - Build 23: android_gles_shim.cpp internal format GL_RED -> GL_R8 (ES has no unsized GL_RED; "pixel buffer format is not compatible
    with level format" + "unable to generate levels", 28 in 44 s, now 0). These are TextureAnimator's noise textures (clouds, fog).
  - Left in the log: "[tex-lcom-sky-pre] Forcing deferred update, non-matching SubResIdx" (driver performance note), "Multiple textures
    named common-white" (also on PC? not compared), "MIPS2C Function (method 33 sky-work) is registered multiple times" (engine's own).
  - JAK II NOT DONE: the film is pillarboxed (Jak 1's film-fill edit is not in jak2's main.gc); play after the opening; saving; sound by
    ear; Jak II slot looked at inside the launcher; scene selector/cheats for Jak II; long play for heat.
  **HE PLAYED JAK II ON BUILD 23 (2026-12-22 ~22:05, his controller, log copy D:\jak-android\app-his-now.log): "jak 2 seems playable
  now". HIS REPORTS: (1) "light are showing threw walls where they shouldnt be" + "make sure one note that light dont shin threw wall";
  (2) Jak II must fill his screen everywhere: "cutscenes and gameplay and boot stuff no black bars allow anywhere in the game".**
  - LIGHTS THROUGH WALLS: CAUSE FOUND IN THE CODE, FIX IN BUILD 24 (built 22:06, NOT INSTALLED while he played, NOT YET SEEN FIXED).
    GlowRenderer::probe_and_copy_new binds the scene-depth copy (probe_fbo_depth_tex) with GL_LINEAR and glow_depth_copy.frag reads it.
    On OpenGL ES a depth texture read with LINEAR filtering is incomplete and returns 0, so no wall was ever in front of a light. Build
    24 uses GL_NEAREST there on Android. CHECK STILL OWED: a picture of a light behind a wall, before/after (needs a spot in Haven City).
  - FILL: jak2 engine\game\main.gc has *oasis-film-fill* (same edit as Jak 1); recompiled 22:07 (D:\jak-android\tools\jak2-compile.cmd,
    91 files changed, the first try failed with "Access is denied" from a cmd quoting mistake and pushed nothing). NOT ON THE PHONE YET.
    Boot screens and gameplay bars: not looked at yet.
  - D:\oasis-tools\android\jak2-deliver.sh <label>: waits for a free phone, pushes files newer than jak2-logs\marker, installs the
    current build, replays boot + opening with pictures.
  **BUILD 25 (built 2026-12-22 22:10): lights fix + launcher pages.** BEFORE picture of the light bleed, taken on his ask in the prison
  room where a new game starts: D:\oasis-tools\android\shots\jak2-lightbleed-his.png (yellow-green sparkles all over the floor and over
  Jak). AFTER picture owed from the same room (new game, after the opening film).
  - launcher.html: Features menu gets "Scene Select" (76 continue points of level-info.gc minus title-start, grouped by level code) and
    "Cheats" (18 pc-cheats bits in order; capitals = the game's own menu text 1090-1097, others the code's names). Play and every scene
    go through Android.start(game, scene, on, off); the on-set is kept in the app's preferences; OFF bits are only sent once he has
    used the Cheats page. Jak II / Jak 3 pages become "Installed / Play" when data\out\<game>\iso exists (before build 25 they were
    hard-wired "Not installed": my earlier note that the slot was already live was WRONG; he played Jak II in a test copy I had started).
  - NOT TESTED: the two pages on the phone, any cheat bit ON, Jak II started from the launcher.
  **BUILD 25 IS ON HIS PHONE (22:11:57, md5 checked) WITH JAK II'S FILM-FILL FILES; HE PLAYED JAK II ON IT: "i think that did the trcik"
  (the lights through walls). His eyes = the verdict; my own AFTER picture in the prison room is still owed, as are: Jak II boot screens
  and gameplay checked for bars, film fill by picture, the launcher's Scene Select / Cheats pages by picture, a cheat bit ON.**
  **LIGHTS THROUGH WALLS: FIXED, PROVEN BY PICTURE (build 25, same prison room, taken on his ask):**
  ps2-android\jak2-lightbleed-before-after.png (top build 23: sparkles all over the floor and over Jak; bottom build 25: none; the
  real ceiling lamps, wall lights and green steam are still there).
  **MY MISTAKE, 2026-12-22 22:12-22:20: TWO TESTS PRESSED KEYS INTO HIS PLAY AND CLOSED THE GAME UNDER HIM.** (1) A waiting script I
  believed dead (it had printed an adb error) was alive: it installed build 25, started Jak II as a test, he picked up his controller
  and played in it; its START / X / D-pad presses went into his play and it force-stopped the game at its end. (2) Run j2j: he took the
  controller again (pictures show him running and climbing in the prison escape); same presses, same close. No save of his was changed
  (bank0.bin 22:04, bank1.bin 22:10, both older than the tests; backup D:\jak-android\his-saves\<time>-jak2\cfg.tar).
  GUARDS NOW IN EVERY JAK TEST SCRIPT: phone-lock.sh (one phone test at a time) and his-pad.sh (a controller connected to the game =
  he may be playing: jkey.sh presses nothing, no script closes the game). So key-driven tests only run when his pad is off.
  - Jak II seen in j2j while he played: prison escape gameplay, subtitles ("Computer: Alert: Prison escape in progress."), the jump
    tutorial prompt, full screen with no bars in gameplay. Film fill and boot screens: still not checked by a clean run.
  **HIS OWN MOD IDEA (2026-12-22 ~22:25, "my own mod idead"): beat Jak 1 riding the Zoomer or the Flut Flut anywhere.** Queued, nothing
  built; study first (his other AI's outline is material, not checked). What the game's own code says so far: mounting is
  (send-event *target* 'change-mode 'racing <racer>) / 'flut <flutflut> (racer.gc:179, flutflut.gc:157, target-handler.gc:425); the
  racer and flut code and art (racer-ag, eichar-racer+0-ag, flut-saddle-ag, eichar-flut+0-ag, target-racer, target-flut) are built as
  shared lists in game.gp:462-506 and packed only into the levels that use them (see dgos\*.gd), which is why a mount cannot exist in
  other levels today. Plan when built: put those lists into the always-loaded files (memory cost to measure on the phone), a launcher
  cheat row to call a mount under Jak, then each place that forces Jak on foot, one at a time, each tested. Off by default; saves safe.
- **LAUNCHER IN THE APP (his word: "the luncher should go in frist")**: LauncherActivity.java (WebView, assets/launcher.html = mock-up v2 +
  a bridge script; pictures from files/launcher via Android.frame(); Play -> GameActivity; music = files/launcher/music.ogg if present, not yet
  made). Opens on the phone (picture ps2-android\jak-launcher-on-phone-1.png). To do: controller navigation, real state for every tab,
  Forbidden Jungle picture, music file, install/decompile/compile jobs (PC side pushes over the cable; nothing phone-triggered on the PC).
- APP NAME AND ICON (his words 2026-12-23 night): "name the app name the game it self jak and dexter collection edtion"; "give the app a simleir
  custom icon fit the game". So the app is "Jak and Daxter Collection Edition" (one app for Jak 1, II and 3) with its own icon in the game's style.
  Build 1: 574 failed (all "-mavx" + the asm spelling). Build 2: 4 failed of 590. Build 3: see CHAT-LOG. COMPILING IS NOT RUNNING: the renderer
  still calls desktop OpenGL through glad; that conversion and the app (SDL activity, data, controls) are all still to do.
- LAUNCHER (his words: "andorid style open goal lunacher ... keep all of open goal taba and features working dont missing anything"; then "dont
  skip on the art desgin ... fresehr cleancer smiler style color amaiton life"; then "also play game music in the luncher also gfve jak one an art
  page for front use fordbin jungle image for the jak 1 ... and use image for jak 2 a 3 for that same feel"): mock-ups in
  ps2-android\mockups\jak-opengoal-launcher-mock-v1.html (plain) and -v2.html (art, motion). Every screen/label comes from OpenGOAL's launcher
  source (studied copies in D:\jak-android\launcher-study; its en-US.json lists every feature). Pictures in mockups\jak-frames are the launcher's
  own (mock-up only). TO DO for v3: a real FORBIDDEN JUNGLE picture for Jak 1 (take it from his own game: a debug run that starts at the jungle,
  jak\tools\jak-test.ps1 is the test runner), matching pictures for Jak II / 3, and the game's own music playing in the launcher (rip it from his
  data with the decompiler's "Rip Music" on a copy; in the app it plays from files beside the app).
- ORDER: (1) launcher mock-up for him; (2) goalc arm64 build of Jak 1's game code on the PC; (3) engine built with the Android NDK (SDL, sound,
  ES renderer); (4) first boot on the phone; (5) controls, saves, settings, heat.

## RIGHT NOW (2026-11-21, 01:1x)

**JAK IN MINECRAFT'S WORLD, INSTALLED 2026-11-21 02:3x (he was at 98% weekly usage: stopped there).** JakLive.moveBody: WATER (in water: half speed, slow
sink, jump swims up; works, JAK WATER "in water true"), DAMAGE on Jak 1's 3 hits (lava/fire/magma/cactus/campfire/berry bush by touch with a hop out, Enemy
mobs within reach with knock-back, falls over 3.5 blocks, the void), counted in Minecraft and mirrored onto `(-> *target* fact health)` (jak.bin "RGJH" ->
kmachine.cpp `pc_ringgate_jak_health` -> pckernel.gc); out of hits = back at the spot, full (works: lava 2 hits, zombie the last, "Jak was beaten by Zombie").
STICK TURNED BY MINECRAFT'S VIEW (JakControl; game camera forward = minus the depth row of the camera matrix): PROVEN jakworld3 (Steve looking west: W -6.0 x,
D -6.2 z), installed. LEDGE GRAB (JakLive.ledge: blocked across in the air, a block top 0.9-1.9 above his feet with room above: hang; jump climbs, moving away
lets go): PROVEN jakworld3 (3-high stone wall: caught its edge after 13 ticks, Space: on top at 3.0), installed. NOT DONE: his game animation doesn't swim or
hang (the game thinks he's on dry ground in his box). HIS RULE (2026-11-21 02:4x): "a lot of Jak animations work by default, shouldn't need to code them,
even all Jak abilities; all we're doing is helping Jak talk to Minecraft". So NOT hand-made animation: tell his game what Minecraft has where he is (water:
a water volume at his held spot while his Minecraft body is in water; a ledge: the game's own edge-grab finds edges in its collision, so give it one there),
and the game plays its own swim/grab/everything itself. Study first how Jak 1 finds water (water-vol / water-control) and edges (target edge-grab collision
queries) before building.
DAXTER "STUCK IN THE AIR" (his 02:4x, watching the tests): not yet seen why. Candidates: (1) his free moves are his RIDING ones (jump 18, jump-loop 22 hold a
clinging-in-the-air pose; Minecraft places him by his lowest point, so the pose can look like hanging in the air even on the ground); (2) in Jak's own game
window his free root is at Jak's height while the riding moves hold him at shoulder height: he floats there. Same rule applies: rather than playing riding
moves, find how the game itself puts Daxter down on his own (cutscenes that do it) and use that.
FIXED AND INSTALLED 03:0x (test jakdax10): free he plays only his on-foot moves (free-jog/run looping; standing and in the air = the first frame of free-walk /
free-run held: a negative move number = held frame, sidekick.gc `(ja :num! (identity 0.0))`), and JakControl reads keys as HELD (physically down via
InputConstants.isKeyDown, or set down by a test, 2 ticks' grace): taking the keys off Steve each tick (setDown(false)) had made them flicker, Daxter flicking
between running and standing. jakdax10 pictures: on the floor, running away from the camera ~0.2 blocks a tick, not in the air. Still to watch: the follow
camera framing (Jak fills the "landed" picture), and the test's samples still caught standing frames at the screenshot ticks (test timing; real keys hold).
HE WATCHED IT (02:5x, before the fix): "he didn't really play the animation ... kinda should, kinda not ... glitchy and stuck in the air and he never moved". So Daxter free is
NOT working to his eye, whatever the log says (the log's body moved; the test's W run went straight into the glass wall, -2.7 to -5.6 in 40 ticks, so he stood
there in his stance; his moves switch between riding poses). Next time: (1) test Daxter in the open, away from walls, with pictures every few ticks of a run;
(2) his moves from how the game puts him on his own feet, not his riding set; (3) check his drawing follows his Minecraft body each tick (not only on new game
frames). Do not call Daxter done until a run of pictures shows him running on the ground.

**DAXTER WORKS, INSTALLED 2026-11-21 02:22 (test jakdax8 passed):** Z (not K: Iris's shaders toggle; not H: Ring Gate's hero follow; Z and M are the only
free letters in his game) and he jumps off Jak's shoulder in an arc (riding spot 1.9 up, rises to 2.4, lands 1.1 blocks out), free in his game (root reported,
no freeze), drawn on his own Minecraft body (lowest point 0.00 from his feet, in the air and landed), Z near Jak hops back on (riding again in the game), off
again, W: runs on his own until a wall. Pictures ring-gate\shots\jakdax8 (dax-*). Two bugs found on the way, both fixed: (1) the game froze the frame he was
freed: `cspace<-transformq!` was given the root object, not `(-> self root trans)` (found with step markers, `pc-ringgate-mark`, kept in kmachine.cpp for next
time); (2) daxter.bin freshness by file time never read "fresh": now by Minecraft's sequence number (90 frames). LEFT: his facing not checked by eye (he looks
sideways in one picture); his moves are his riding ones on the ground (free-run etc. picked by speed); the follow camera sat right behind Jak in one picture.

**DAXTER OFF JAK'S SHOULDER + SPLIT CONTROLS + FOLLOW CAMERA: BUILT 2026-11-21 02:0x (details):** Jak 1 has Daxter on his own feet in its data
(sidekick-ag free-run 171 / free-jog 172 / free-walk 173, never played by the game) besides his riding moves (stance 5, jump 18, jump-land 19, jump-loop 22).
- GOAL (D:\jak-data\...\engine\target\sidekick.gc, compiled): `ringgate-daxter-free` stops copying Jak's animation, gives him his own root (cspace<-transformq!,
  as free-standing characters) a metre beside Jak's held spot, faces/plays what Minecraft says (`pc-ringgate-daxter`, from RINGGATE_DIR\daxter.bin "RGDX":
  mode, move, facing in 65536-a-turn units; stale > 1 s = riding), reports his root (`pc-ringgate-daxter-at` -> Merc2.cpp, jakposes.bin flags bit 1, 16
  bytes after Jak's 32). `ringgate-daxter-ride` puts the riding root back.
- Ring Gate: JakLive `daxterKey` (K: jump off from where he sits on the shoulder, an arc under Minecraft gravity; K near Jak (3 blocks): hop back on, a 12-tick
  arc), `daxTick` (his body 0.5 x 0.9, WASD by Steve's view, Space jump, Ctrl run; moves picked from speed/air/landing), his drawing carried by his root
  across and his lowest point up/down. JakControl: J Jak / K Daxter, one at a time, Steve still; FOLLOW CAMERA (CameraMixin: 4 blocks behind the steered
  one's head along the mouse; third person meanwhile). Test: the jak=out watch test now ends with DAXTER lines and dax-* pictures.
- Unknowns to check in the pictures: his facing (atan2(x,z) assumed = the game's +z forward), his riding moves' height when free (placed by his lowest point).

**JAK ON GAME WORLDS, PROVEN AND INSTALLED 03:21 (test jakmario1, Mario 64 full size + our Jak):** landed on Mario's ground (2.8 blocks down), walked 11 blocks
on it, kept his ground 3 minutes while Steve flew elsewhere (NearGround now keeps ground round Jak and Daxter too, not only Steve); fell only after the game
was closed (its world gone). Same collision as any game's world in Minecraft (GameCollision), so the same for Zelda, KH3 and the rest. Also installed:
game-world ledges (gameLedge), fall damage from 10 blocks, camera like Jak's own (5 out, over him, mouse orbits, glides, turns to his game camera when the
mouse is still: the controller's right stick), Daxter's on-foot moves, held keys.

**QUEUED, HIS ASK (04:2x): AUTO ASSET GENERATION FOR BOTH GAMES, "bridge everything":** anything of Mario's or Jak's world into Steve's hotbar and back (Mario's
stars, coins; Jak's power cells, scout fly boxes, orbs, eco; and mobs of those games picked up and brought to Minecraft). Mario has the road already (Game
Things: ring-gate itemGroup game_things, MarioInHand/rg_bridge.c spawn commands, mario-64\FEATURES.md); Jak needs: the models from the .fr3 as items (JakLevel
merc models drawn as item models), pick-up by Steve = the game object hidden/collected in his game (GOAL: process killed or entity-perm marked), place =
spawned in his game at the place (GOAL process-spawn by type) or as a Minecraft thing in the overworld. Pickups are Minecraft-only (his earlier decision).

**NEXT, HIS ASK (03:5x): "when Steve picks up Jak with his hand, like how we can pick up Mario and throw, and he walks around on Steve's hand: same for Jak".**
Copy MarioInHand (ring-gate; mario-64\FEATURES.md rows 44-48, 65): use with an empty hand looking at Jak = picked up (his game: target-grab/grabbed state,
wriggling, via go-process as ringgate-jak-pose does), carried in front of Steve, put down where Steve looks; hold use = throw power (Minecraft's trident
swing), his Minecraft body thrown with that speed, his game's own falling/landing moves (pose 3), fall damage by landing speed; walk along Steve's arm (the
hand as a moving floor for his body); the Xbox keys PadForRingGate has. Same for Daxter.

**HE SAW THE LEDGE GRAB (03:4x): "that wasn't a ledge grab, that was a wall double jump ... a ledge grab: Jak hangs off the ledge".** Right: the
Minecraft-side hang (JakLive.ledge) moves his body to the edge and up, but his game draws his jump pose. Not to be patched; it's the first proof of the
collision piece below: Jak's game must see the ledge and run its own target-edge-grab (hanging by his hands, eichar-edge-grab-stance0/1, pull-up).

**THE RULE FOR JAK OUT (his 2026-11-21 03:3x): "I want anything Jak can trigger with his movements in his game to work as they do in Minecraft."** So the
next big piece, before any more one-off moves: MINECRAFT'S BLOCKS AS JAK'S OWN COLLISION. Each frame, the Minecraft blocks round his Minecraft body (and a
game world's surfaces there: GameCollision) go to his game as collision triangles at his held spot, and the box lets him move (no more holding x/z): then
his game's own logic does everything by itself, with its own animations: ledge grabs (target-edge-grab needs *edge-grab-info* from real collision; faking it
was the wrong road), swimming (water volumes), walls, slopes, falls, deaths. Minecraft's body then simply follows his game position (trans, as the feet
already do). FOUND (03:2x): the way in. engine\collide\collide-cache.gc: every collision query fills *collide-cache* (num-tris / tris: collide-cache-tri = 3 vertex +
pat surface + prim-index; prims: collide-cache-prim with first-tri / num-tris / prim) from the level (fill-from-background) and from water
(`fill-from-water`, lines 157-212: appends 2 tris + 1 prim pointing at *collide-shape-prim-water*). The same pattern = `fill-from-minecraft`: the
triangles of the Minecraft blocks round him (written by Ring Gate each tick, read by a kmachine function into a GOAL buffer, at his held spot's
coordinates), pat ground (or wall), a prim pointing at the background prim; called from fill-using-bounding-box / -y-probe / -line-sphere next to
fill-from-water. Limits: 461 tris and 100 prims in the cache: only the blocks near him, faces between air and solid. Then remove the x/z hold.
Study further: how Jak 1 fills *collide-cache* (collide-cache fill-using-*, the background collide-frag meshes in each level's bsp) and whether
OpenGOAL's C++ side can take a mesh of ours per frame (game\mips2c collide functions, the pc port's collision code); also what must stay out (his level's own
collision under his held spot: switch it off there, or hold him far from it).
The hand-made bits now in JakLive (Minecraft-side ledge hang, water, the hop out of lava) stay until this works, then go.

**HIS ASKS 2026-11-21 03:2x (not started; his usage was out), in his words and what they need:**
1. "Jak should be playable fully with an Xbox controller while in Minecraft, and have his own view": simplest true path: his game reads the controller itself
   (OpenGOAL's "ignore background controller" setting off in D:\jak-play\config, since its window is hidden), the box sends the steps to Minecraft as now;
   and Minecraft's follow camera takes Jak's GAME camera's direction (JakLive.gameForward + its height) instead of Steve's mouse: "his own view".
2. "a button to go back from Steve or Jak, so I can test parkour builds as I move Jak around": J switches now; give it a controller button too, and Steve
   free to build while Jak stands.
3. "Daxter's idle animation doesn't play after he stops, his animations all round look glitchy and stiff": the held first frame (free-walk) is stiff; find
   the game's own idle for Daxter on foot (cutscene/ambient anims, or loop free-walk slowly), and blend between moves (the game's ja blend, not a cut).
4. "their shadows don't look good in Minecraft": Jak and Daxter's shadow in Minecraft (Minecraft's own entity shadow under the body, or the game's
   shadow model drawn on Minecraft's ground) looked bad: look at a picture of it first.
DONE 03:2x (installed if cam1 passed): Jak lands and walks on a game's world (GameCollision: Sandover test, 19 blocks; Mario's floor is the same kind),
fall damage only from 10 blocks (his own jumps no longer hurt), follow camera like Jak's (5 out, over him, orbits with the mouse, glides between ticks, swings
behind him as he runs).

**JAK IN THE REMOTE (2026-11-21 03:0x, his "I can't start the game through the Minecraft remote"):** GameLibrary.pcPorts lists "Jak and Daxter (OpenGOAL)"
(our gk + D:\jak-data) in the remote's decompiled list (console "N64", shown as DECOMPILED GAMES); IMPORT HERE = JakWorld.startFromRemote (starts gk as
play-jak.cmd does, then Jak and Daxter come out beside Steve). Test token jak=remote. TESTED jakremote1: Minecraft started our Jak, its frames arrived, Jak
listed; started normally the game sits on its title/save menus, and its window was hidden meanwhile: fixed (JakLive.beat only while Jak himself is in the
frames), INSTALLED 03:02 without a rerun of that one change. He loads his save in Jak's window, then Jak comes out in Minecraft.
NEXT, HIS ASKS (03:0x): "all the world render part of the list like every other game, and have the game render on the table": (1) from the remote, Jak's
WORLD too: the level he's in, read from his game (GOAL: the loaded level names) and placed as /jak <level> does, following him when it changes; (2) Jak on
the GAME TABLE like Mario (GameTable/ShipFeed take the feed games; Jak's kept world + live poses need the table's slice and scale). Neither started.

**QUEUED (his 2026-11-21 01:3x "fun brain blast"): JAK ENTERS MARIO'S WORLD WHILE MARIO RUNS** ("if jak could enter mario while mario was running at the same
time, since they're very low power games, I have the power for it"). Mostly there: Jak out walks in any Minecraft world, and Mario's world can stand full size in
Minecraft at once. And then any game's world ("imagine jak standing in sora's world", same night): KH3 comes in through the same feed, so the same piece puts Jak
in Sora's world; KH3 + Jak is the real load test (KH3 is the heavy one). BOTH WAYS (03:1x): "Mario and Jak side by side, Mario can enter Jak's world and Jak
Mario's": Mario out in Minecraft as Jak is (the same box idea in our Mario 64 port: held in his game, his body in Minecraft) and walking on Jak's placed level. Missing: JakLive.moveBody collides with Minecraft blocks only (mc.level.noCollision); Ring Gate's game worlds aren't blocks; Steve walks on them
through GameCollision. Give Jak's body the same check (GameCollision.topAt and the walls), then both live side by side. Both feeds at once untested (two RINGGATE
folders: Mario's Travel.dataDir, Jak's D:\jak-test\ringgate; GameAudio plays one ring at a time: Jak's while JakLive.live()).

**JAK OUT, HELD SAFE IN HIS GAME (the invisible box), MOVING ONLY IN MINECRAFT: test box2 00:46 passed, INSTALLED 00:47.** Our GOAL
(D:\jak-data\goal_src\jak1\pc\pckernel.gc `ringgate-jak-out`, called from update-cheats) holds Jak at the spot (x, z) and invulnerable while
RINGGATE_DIR\jak-out.on exists (Ring Gate writes it on `/jak out`, deletes on `/jak in`). box2: W held 3 s, Jak moved 0.0 blocks in his game;
his Minecraft body walked 6.4 blocks, stood on a stone floor, stopped at a glass wall (picture ring-gate\shots\jakbox2). Fell out of the
world (void) = back at the spot. **Our gk must run on D:\jak-data** (`--proj-path D:\jak-data`: jak-test.ps1 with -Gk does, play-jak.cmd does).

**His report after playing it (01:0x): "jak feet dont show also movement still look ghostly ... the invisible box makes foot steps not match".**
Causes: (1) the model was carried by its middle (swings with the arms) minus a guessed 0.9 m: feet in the ground, sliding; (2) his speed
(jakvel.bin) was read 20 times a second and steps were lost. FIXED, test box4 (00:59) passed, INSTALLED 00:59: lowest drawn point 0.03 blocks from his body's feet (JAK FEET), held 0.0 in his game, body
6.5 blocks to the wall, only Jak and Daxter drawn out (box3 also drew 2 other shared models 23 blocks under him), sound playing through
Minecraft, window hidden (gk log "hide: ... hidden (cloaked)"). NOT seen by him yet; sound only proven by logs (tests muted). Built:
- pckernel.gc adds up every step the game takes him from the spot (*ringgate-walked*) before putting him back, and sends his feet (control
  trans) and walked (walked y = transv y) through `pc-ringgate-jak` (2 args now; kernel-defs `(function object object none)`); kmachine.cpp
  hands them to Merc2.cpp `ringgate_note_jak`, which writes them into jakposes.bin with the same frame's poses (header flags bit 0, 32 bytes
  after the perspective). jakvel.bin is gone. JakLive moves the body by each frame's step (no step lost) and carries the drawing by his feet.
- **Lighting 1:1:** each model's own lights (VuLights, 112 bytes) now follow its bones in jakposes.bin (meta[1] = 1); JakLive lights each
  corner exactly as merc2.vert (normal turned by the bones' R, 3 directions, 3 colours, ambient; x vertex colour x 2). JakLevel keeps merc
  normals (MERC_STRIDE 15). Background (tfrag/tie) still uses the brightest time-of-day palette: live time of day is next.
- **Sound into Minecraft:** game\sound\ringgate_audio.cpp (in the sound library) copies 989snd's output (player.cpp sound_callback, 48 kHz
  stereo) into RINGGATE_DIR\audio.bin, the same ring as Mario/PS2/SoH; quiet in the game while Minecraft's heartbeat moves. GameAudio plays
  Jak's ring while JakLive.live(), placed at Jak (1.5 blocks each side).
- **Window hidden:** game\ringgate_hide.cpp (runtime library), the shared steam-gate\src\hidewindow.inl, called from opengl.cpp after the
  window is made: cloaked while RINGGATE_DIR\jak-shown.beat is under 3 s old (JakLive touches it every second while Jak is in Minecraft) and
  a Minecraft runs. Gamepad in the background: OpenGOAL's own "ignore background controller" setting decides; not checked.

**Our own `.fr3` reader works** (`jak\tools\JakLevel.java`, standalone; run:
`java -cp lib\aircompressor-0.27.jar JakLevel.java <level.fr3> [picture.png]`). Village 1, read in 0.5 s: 667 textures (RGBA), 1,363,319 scenery
triangles (tfrag 3 detail levels, tie 4 detail levels, shrub), 74,936 collision triangles in 8 surface kinds (pat & 63: 0, 1, 2, 8, 9, 10, 15,
16), every triangle's texture inside the level. Collision box x -208..274, y -23..103, z -193..236 m: the picture of it from above is Sandover
(huts, walkways, beach, windmill): the reading is right. The scenery's box is 14 km wide because of the backdrop's rings (horizon, far
mountains), kilometres out: placed by the collision's box, not the scenery's.
- File format learnt: 8-byte unpacked size, then one zstd frame (compress.cpp); inside, Serializer's raw little-endian layout (sizes in the
  reader's comments). Lib: `jak\tools\lib\aircompressor-0.27.jar` (Maven Central, SHA-1 matches, Defender clean): pure Java, no native code.
- Detail levels: tfrag geom 0..2 and tie geom 0..3 are the same scenery at lower detail: take geom 0 only (finest).
- Merc (character models) not read yet: after the collision in the file.

**SANDOVER IS IN MINECRAFT (test jak1, 23:08):** `/jak village1` (ring-gate `JakWorld` + `JakLevel`, aircompressor bundled jar-in-jar) puts the
level down where Steve stands as a kept world (ImportedWorlds, walkable): 535,527 triangles (finest detail only) in 257 pieces, 667 textures
(written to the trip's tex folder as <hash>.rgba), 6,922 far-backdrop triangles left out (over 300 blocks past the collision), ground 481 x 429
blocks, 1 m = 1 block, built in 0.7 s. Pictures `ring-gate\shots\jak1`: huts, roofs, palms, cliffs, beach, bridges, all textured. Test:
`tools\watch-ship.ps1 -Jak village1 -Name jakN -Seconds 60` (no game runs; noon; 6 pictures).
To do next on it: (1) vertex colours = the game's baked light and time of day (PackedTimeOfDay per tree, colour_index per vertex: skipped
so far, all white: everything flat-lit); (2) some grass patches flat green: look up close (colours or see-through edges); (3) MIRRORED OR NOT:
Jak's axes vs Minecraft's, check by a landmark before building on it; (4) collision from the level's own collision mesh with its surface
kinds (now: from the drawn pieces, ImportedWorlds.addCollision); (5) the far backdrop as a sky ring; (6) on the game table.

**JAK AND DAXTER LIVE IN MINECRAFT (2026-11-21 00:12, test jaklive1, INSTALLED 00:13):** our gk writes `jakposes.bin` each frame (Merc2.cpp
`ringgate_note_pose` / `ringgate_note_perspective` / `ringgate_flush_poses`, called from OpenGLRenderer::render after the buckets): "RGJK",
seq, count; camera_matrix, camera_pos, merc perspective; per model name[64], bones, 128-byte ShaderMercMat each. Ring Gate `JakLive` (client
tick) reads it, poses each named model from the .fr3 (JakLevel.merc; GAME.fr3 holds Jak/Daxter) exactly as merc2.vert, undoes the camera
(world = C^-1 * -(P * corner)), places it where /jak put the level, and LiveRenderer draws it (JAK_SCENE, all moving). Result: 19 models
posed every frame, 0 missing (Jak eichar-lod0, Daxter sidekick-lod0, rope bridges, windmill, boat, crates ...); the picture
(`ring-gate\shots\jaklive1`): Jak with Daxter on his shoulder ON THE PATH in Minecraft's Sandover, where the game had him: the camera
reverse is right first time. For him: `/jak village1` in Minecraft, then `jak\tools\play-jak.cmd` (our gk on its own settings/save copy
D:\jak-play\config, sound on, RINGGATE_DIR D:\jak-test\ringgate). LEFT: some grass tufts flat yellow-green (merc texture/alpha), Jak's level
changes (the .fr3 read is only the one /jak placed), Steve controlling Jak from Minecraft, collision for Jak from Minecraft blocks.

**OUR JAK IS BUILT AND RUNS (2026-11-21 00:0x):** `jak\tools\build-gk.cmd` builds `D:\jak-project\out\build\Release\bin\gk.exe` (14.2 MB)
and `goalc.exe` (27.6 MB), the same sizes as the official v0.3.9. WORKING SOURCE: `D:\jak-project` (a copy of jak-project-0.3.9: the projects
folder's spaces broke the configure). Toolchain: VS Build Tools 2022 (MSVC, CMake, Ninja) + LLVM 19.1.7 portable `D:\oasis-tools\llvm`
(GitHub release, SHA-256 B4557B4F...57F0, Defender clean) + NASM 2.16.03 `D:\oasis-tools\nasm` (nasm.us, SHA-256 3EE47822...26E6). Preset
Release-windows-clang-static; its build folder is out\build\Release. Test: `jak-test.ps1 -Debug -Gk D:\jak-project\out\build\Release\bin\gk.exe
-Name x` on his game data: boots into Sandover with Jak and Daxter, "Unknown Revision" in the corner (no git = ours). His install untouched.
NEXT: the Ring Gate feed in our gk, DESIGNED 2026-11-21 00:1x from the source: Jak's characters are posed ON THE CARD (Merc2: bone
matrices + the shader), so the feed sends POSES, not triangles. Hook: `D:\jak-project\game\graphics\opengl_renderer\foreground\Merc2.cpp`
`handle_pc_model`, right after `skel_matrix_buffer` is filled (~line 523): record {model name, bone count, the MercMat bones, the effect
enable mask} for every model drawn; at the frame's end write them with the camera and the level names to `<RINGGATE_DIR>\jakposes.bin`.
Ring Gate: JakLevel reads the merc models too (after the collision: MercModelGroup, models by name, vertices with up to 3 bone weights,
draws with texture and mode) and poses each named model with its bones (as merc2.vert does), each frame. MEASURED (merc2.vert, 00:2x): the bones
carry the CAMERA: `vtx_pos = sum_i -bones[mats[i]].X * p * weights[i]` is camera space, then `perspective_matrix`. So a pose's world place =
inverse(world->camera) * vtx_pos, with the frame's camera from `SharedRenderState` (BucketRenderer.h: `camera_matrix[4]`, `camera_pos`):
write those too, check by Jak's feet landing on the level's collision. Static scenery stays from the .fr3 (done).
BUILD ORDER (decided): (1) gk: the hook writes `jakposes.bin` ("RGJK": seq odd while writing; camera_matrix 16 floats, camera_pos 4; per model:
name[64], bone count, the ShaderMercMat bones raw) to `%RINGGATE_DIR%` each frame, written whole to a .tmp and renamed (atomic);
(2) JakLevel reads MercModelGroup (layout in TFrag3Data.cpp: MercModel{name, effects{all_draws[MercDraw: mode u32, tex s32, eye u8, first
u32, count u32, tris u32, no_strip bool, each field on its own, 22 bytes], mod{...}, envmap...}, max_draws, max_bones, st_vif_add,
xyz_scale, st_magic}, then indices u32, vertices MercVertex 64 bytes); (3) a JakFeed in Ring Gate (a real trip: GameLibrary entry for our gk,
Travel starts it with RINGGATE_DIR, LiveFeed active): static from the .fr3 as kept pieces, the poses as moving pieces each frame through
WorldLock.publishExact, so the table, remote, debugger and collision work as for Mario; (4) cutscenes come free (their actors are merc poses).

**THE REAL GAME RUNS UNDER TEST (2026-11-21 00:2x): `jak\tools\jak-test.ps1 -Debug -Name x`**: his gk.exe on a COPY of his settings
(`--config-path D:\jak-test\config`; his own never opened: hash and dates checked), the launcher's own args (`-v --proj-path ... --game jak1
-- -boot -fakeiso`, plus `-debug`), volumes 0 in the copy, pictures of its window only (PrintWindow) every 10 s, closed after. Debug mode boots
STRAIGHT INTO PLAY in Sandover: Jak and Daxter by the huts, debug toolbar on top (`D:\jak-test\shots\debug1`). The window came up full
screen on the test screen (main, allowed) though the copy said windowed: display settings may live elsewhere too: look before the next run.
Compared with /jak village1: textures and light match; the game also has its sky, sea and far mountains (our left-out backdrop).
NEXT: build our gk from source (jak-project-0.3.9) with the Ring Gate feed: Jak, enemies, orbs, camera, level name each frame.

**ALL 26 LEVEL FILES READ CLEANLY (23:39, installed):** `/jak <name>` with village1, village2, village3, beach, jungle, jungleb, misty, swamp,
sunken, sunkenb, rolling, ogre, snow, firecanyon, lavatube, maincave, darkcave, robocave, training, intro, citadel, finalboss (and the tiny
demo, title, test-zone). GAME.fr3 is shared textures only: says so. Biggest: lavatube 3.2M triangles (all detail levels), ogre 2.4M.
**JAK'S OWN LIGHT 1:1, INSTALLED 23:37** (test jak6light): each tree's PackedTimeOfDay read (JakLevel.colours), the brightest of the 8 palettes
(daytime; the game blends by the hour: later), doubled from PS2's 128 to 255, per corner (tfrag colour_index, tie color_indices, shrub group
colour; shrub's own rgba base not applied yet). Cliffs shaded, the sea floor dark blue under the shallows: it looks like Jak now.
**INSTALLED to his Minecraft 2026-11-20 23:32** (with the table, the debugger, the remote fixes; old jar in ring-gate\build\previous-jars).
**His next idea (23:3x): a RESOURCE PACK, not a shader pack**, that holds the decompiled games' textures and assets (Jak's from the .fr3,
Mario's) so they load as a normal Minecraft resource pack and can be enhanced (sharper, remade) and still work in the game's render.
Plan it: textures written as pack PNGs under assets/ringgate/textures/<game>/..., Ring Gate looks there first, the cache after.
The stretched lines are still there with each stored buffer's own index buffer (test jak5own): not the cause either; kept (harmless).

**Then**: Ring Gate side (a JakFeed beside ShipFeed): the level's geom-0 scenery as pieces at the gate (metres -> blocks at the remote's size),
its textures into Ring Gate's texture cache, the collision mesh into GameCollision with surface kinds; on the table (the slice round the hero)
and full size. Then our build of gk for what moves.

## What's here

- **His install** (the OpenGOAL launcher, he installed it himself 2026-11-20 22:40): `E:\open goal\active\bin\gk.exe` (the game), `goalc.exe`
  (the GOAL compiler), `extractor.exe`; version **v0.3.9**, Jak 1 only. Data extracted from his own disc: `E:\open goal\active\jak1\data`.
  **The level files: `E:\open goal\active\jak1\data\out\jak1\fr3\*.fr3`, 26 levels, 201 MB** (village1 ... citadel, finalboss).
  His settings: `%APPDATA%\OpenGOAL\jak1\settings` (pc-settings.gc, display, input). His saves: a test never writes them (below).
- **The source of that exact version**: `jak\jak-project-0.3.9` (official GitHub archive of tag v0.3.9, 134.2 MB, SHA-256
  B47202C876DFF0F67626E83747A87D4A6EFDD6D2E16139B95DAF34E940EF7178, Defender: no threats). Not built yet. No git on this PC.

## His decisions (2026-11-20 23:1x, asked)

- **Repairs**: a REPAIR button on the Game Remote fixes the current place. (He first wrote "if Jak triggers a map change it repairs";
  asked, he picked only the button. Damage stays otherwise. Say it back to him once built.)
- **Pickups**: what Steve takes (power cells, orbs, scout flies) stays in Minecraft only; Jak's game doesn't count it.
- **People and TNT**: enemies die as in the game; story people (Samos, Keira, the Mayor, ...) are hurt or knocked over and come back.
- **Jak's saves**: ALWAYS copies, his own trips too: his real Jak save is never touched from Minecraft.

## VR (his 2026-11-21 00:0x): "I even want the skybox, sound and everything, everything in Minecraft for THE OASiS VR side; there can't be any
issues ... if there's missing or weird lighting I might get sick, or others might get sick trying to see their games in VR". So for every game:
skybox, 3D sound, light 1:1, nothing missing, NO stretched lines or flicker (Ring Gate's open bug is a VR-sickness bug). Check in VR before
calling any game done.

**Change Jak itself (his 2026-11-21 00:3x): "Jak has been fully decompiled, it also has a built-in decompiler, so we can make Jak do
anything; we can even add custom levels or new levels or features, so we can make Jak fit our needs, to work one to one."** The game logic
is GOAL source (`jak-project-0.3.9\goal_src\jak1`), rebuilt by goalc; OpenGOAL also builds custom levels (from Blender, its custom-levels
tooling). So the feed, breakable collision, placed items as real game objects and Steve's hooks go INTO the game's own code (memory
source-games-change-the-game), and new levels/features where 1:1 needs them. Our build kept apart from his install (his stays as it is).

**REVERSE THE STREAM (his 2026-11-21 00:4x): "Jak should also be able to exit his world on Steve's hand and enter Minecraft, work in the
Minecraft overworld as if he existed there: punch trees, kill mobs, all that, parkour around Minecraft as if he was in his world still ...
Minecraft takes Jak to Minecraft."** So our build of Jak gets, while he's "out": Minecraft's blocks round him as his collision (a moving
window of the world sent to the game each frame, as surfaces his own physics use: ground, walls, ledges for parkour, water), mobs as targets
his attacks hit; and gives back: his punch/kick/spin hitting a block (break it, as Steve would) or a mob (Minecraft damage, knock-back).
Minecraft draws him live in the overworld (his merc model posed by the game). Built after the live feed (step 2) and carrying (step 3).

**FIRST, BEFORE ANY MORE "OUT" WORK (his 2026-11-21 00:4x): "that's not good: when Jak moves in Minecraft it risks killing Jak in the actual
game, because it still moves him."** Right: out in Minecraft, his game self runs through his own level (cliffs, water, enemies). FIX (GOAL side,
our build): while out (a flag Ring Gate writes, e.g. RINGGATE_DIR\jak-out.on), the game's Jak is HELD SAFE: invincible, his position put back
to one safe spot on solid ground every frame (or a flat test floor), his speed and inputs still driving his ANIMATIONS only; Minecraft's body
(design above) decides where he really is. Until then, steering him "out" walks him in his own world too (play-jak.cmd uses a save COPY: nothing
real is lost).
**STEERING JAK FROM MINECRAFT WORKS, INSTALLED (test jaksteer1, 00:36):** J switches Steve/Jak (JakControl); steering Jak, Minecraft's keys
don't move Steve and are written as `D:\jak-test\ringgate\input.bin` ("RGIN") every tick; our gk's `input_manager.cpp ringgate_pad` reads it as
controller 1 while its sequence keeps changing (half a second, then his own controller is back). WASD stick, Space X (jump), left click Circle
(punch), right click Square (spin), Shift R1 (crouch). Measured: W held 3 s = Jak ran 27.2 blocks in his game and in Minecraft (and down 2.7
on his own ground). Not yet: the stick is world-fixed, not turned by Minecraft's view; no follow camera on Jak (Steve's view stays).
**`/jak out` WORKS, INSTALLED (test jakout2, 00:30):** Jak (with Daxter) drawn once, at 0, 0.9, 0 from the spot, the origin fixed at his first
place out; picture `ring-gate\shots\jakout2`: Jak and Daxter standing in the overworld by Steve. jakout1 was the TEST's mistake (it read Jak's
place in the first frame, before the origin was set). He moves in Minecraft as far as he moves in his game; Minecraft's blocks don't stop him yet.
(older note, now solved:) **`/jak out` BUILT, NOT WORKING, NOT INSTALLED (test jakout1, 00:24):** JakLive.comeOut / JakWorld.comeOut: the shared models (GAME.fr3) posed
by the spot east of Steve, Jak's first place out as the origin (outOrigin, from eichar's middle). Posed: 4-6 models a frame (15 others are
level models, not in GAME.fr3: right). WRONG: they stood far off (Steve put at the spot + jakAt saw only two small things in the distance;
jakAt came out at 60, -20, -182 from the spot, not about 0, 0.9, 0). Look first: is there more than one eichar-lod0 a frame (the middle of
both)? is outOrigin set from the first frame's metres before the origin is applied (it should)? log outOrigin and jakAt each 10 s.
The installed jar (00:13) doesn't have /jak out.

**JAK'S MINECRAFT BODY (his 2026-11-21 00:3x: "make sure Jak can ledge grab Minecraft blocks, also swim in Minecraft water and get hurt by
Minecraft mobs or lava: anything that can hurt Steve hurts Jak"; with the parkour-map dream above). DESIGN, not built: when out, Jak is a real
Minecraft LivingEntity (our own entity type, server side, no AI), steered by the player's keys while he's the one steered (split controls);
Minecraft's own rules then give him block collision, gravity, falling into caves, FALL DAMAGE, swimming, lava, fire, mobs hitting him, dying,
exactly as Steve. The game gives only his ANIMATIONS: our gk gets the same moves (run, jump, swim, spin, punch) so it plays them, and JakLive
draws his pose at the entity's place and turn (not at his game place). LEDGE GRAB on top (Minecraft has none): the body touching a block's top
edge at hand height while falling hangs there, and the game plays Jak's ledge animation; up or drop by the keys. His punch/spin = Steve's attack
on mobs/blocks in reach. Build order: entity + steering + follow camera; animations from the game; ledge grab; attacks; Daxter as a second body.

**DAXTER PLAYABLE (his 2026-11-21 00:4x): "make Daxter playable off Jak's shoulder too, in the Minecraft overworld as well, and the same in
Jak's worlds."** Daxter (sidekick-lod0) gets down from Jak's shoulder as a character of his own the player can steer (the split controls:
Steve, Jak or Daxter, one at a time), with his own moves, in Jak's levels and out in the overworld. (He says Daxter has a fully playable model
in Jak 3 and the Daxter game, but he doesn't have those discs now: Jak 1's own Daxter art first; never download a game.) Game side: a Daxter process in our gk
driven by the controls (his animations exist in the game's art), GOAL changes. HE REALLY JUMPS OFF (his 00:5x: "he should actually just jump
off Jak's shoulder instead of just appearing magically on the other side"): a real jump from the shoulder to the ground (an arc, his jump
animation), and back up the same way; in Jak's world and in Minecraft alike. Never a pop-in.
CONTROLS (his 00:5x): steering Daxter disables Jak's controls, and the other way round; and the same for Steve: while Jak or Daxter is
steered, Steve doesn't move, and the view becomes a FOLLOW CAMERA on whoever is steered (behind them, as the game's camera follows Jak).

**HIS DREAM (2026-11-21 00:3x): "Jak can even fall into caverns, all that; if he misses a ledge and falls off a cliff, Jak should take fall
damage in Minecraft, so I should be able to build a parkour map in Minecraft for Jak to play on: that was my dream idea."** So "Jak out"
(`/jak out`, posed in the overworld since 00:3x) next gets Minecraft's blocks as his REAL ground inside our gk (his own collision, GOAL side:
a box of blocks round him sent each frame), his falls measured by his own game (fall damage as the game does it, or Minecraft's rules when he's out).

**(his 00:5x, the same thought, more of it)**: whatever Steve builds is solid for Jak, in Jak's world or the overworld. FIRST TEST of it: place one
Minecraft block in Jak's world and see how Jak reacts (bumps, stands on it, jumps on it) (Ring Gate's BlocksForGame did this for Mario; for
Jak in his own code). If Steve takes Jak out by mistake, nothing crashes: Jak is in Minecraft, at normal size, moving alongside Steve.
CONTROLS SPLIT: only one of them moves at a time; a key switches whom the player steers; the other waits.

**Cutscenes (his 2026-11-21 00:1x): "cutscenes in Jak are fully 3D, so they also need to render"**: they're real-time, in the world (actors,
camera): they come through the live game feed like play does, never as a video.

## THE BAR (his 23:3x): "make the game fully render, work 100% through Steve: Steve should be able to beat the game himself"

## What he wants (his words, 2026-11-20 23:1x)

Jak on the game table and full size (void world, normal world), with everything Mario has (picked up and carried on Steve's arm, thrown,
hotbar, 3D sound, HUD and menus, the remote's picture, sun and sky). And: "make Jak's world fully damageable by TNT: if you blow up a path it
should stop Jak from moving forward ... I decided to blow up a bridge to watch it crumble; add voxel physics to Jak itself, the ground effect and
splash damage blocks when using TNT ... anything Jak can [do], Steve can: NPCs, TNT effect, everything; Minecraft can even use eco and
auto-generate assets so Steve can mine up a scout fly box, for example, or pick up a power cell or orb; Steve should be able to break anything
Jak can break and pick up/use anything Jak uses".

## What the source teaches (read 23:1x)

- OpenGOAL's renderer (`game\graphics\opengl_renderer`) keeps the static world on the card, uploaded ONCE per level from the `.fr3` file
  (`background\TFragment`, `Tie3`, `Shrub`, `Hfrag`), drawn as triangle strips with a restart index; only what moves (`foreground\Merc2`,
  characters, posed by bone matrices each frame) changes per frame. Static and moving never share a buffer.
- **A `.fr3` file is a whole level** (`common\custom_data\Tfrag3Data.h`, `tfrag3::Level`, version 43): tfrag/tie/shrub trees with their
  vertices in world space (game units: 4096 = 1 m) and draws (texture, draw mode), every texture as RGBA8888, the **collision mesh with
  each triangle's surface type** (`CollisionMesh::Vertex.pat`), and the merc models. So Ring Gate can read Jak's world whole, complete
  from every side (his "fully made maps"), with real collision and surface types (ground, wall, water, lava: what TNT may break), and
  no geometry worked back from the camera at all. That avoids the whole class of stretched-triangle bug Mario's road has for scenery.
- `CollideMeshRenderer` draws the game's own collision: the data is there on PC.
- `goalc.exe` compiles GOAL, the game's own language (`goal_src`): game logic (collision use, pickups, NPCs, saves) can be changed in the
  game itself, as Mario's C was (memory source-games-change-the-game).

## Plan (in order; each step measured, the master debugger on every run)

1. **Read `.fr3` in Ring Gate** (Java: its Serializer format, `TFrag3Data.cpp`): one level's tfrag/tie/shrub + textures into ShipFeed's
   pieces at a place, collision from `CollisionMesh` with its surface types. Village 1 first. On the table and full size.
2. **Game-side feed (our build of gk)**: which level is loaded, Jak's place, the camera, and what moves (merc draws with their bones, or
   the posed vertices) each frame, written as Ring Gate's feed files (as Mario's gfx_ringgate.c does).
3. **The Mario features**, each measured on Jak: carry/throw (bridge into the game's process-drawable for Jak), hotbar, 3D sound,
   HUD/menus/remote picture, sun/sky.
4. **TNT and voxel destruction**: Ring Gate breaks the pieces in a blast's reach into falling blocks (Minecraft physics), and tells the game
   which collision triangles are gone (a mask the game's collision checks: GOAL side), so Jak really can't cross a blown bridge; the
   REPAIR button clears the mask and the broken pieces. Damage data beside the save, never in it.
5. **Steve uses Jak's things**: eco as Minecraft effects, power cells/orbs/scout-fly boxes as items made from their own models.
5b. **Auto-made assets** (his 23:4x "don't forget auto-generating assets, whatever Minecraft picks up, and some things depending on what
   Minecraft can mine up with silk touch"): every thing of Jak's world Steve takes becomes a Minecraft item made from the game's own model and
   texture (the merc model / tie prototype in the .fr3, rendered as the item). SILK TOUCH mines a thing whole (a scout-fly box, a crate, a
   lamp, a piece of scenery) as an item Steve can place again; without it, it breaks as the game breaks it (a crate spills its orbs, a wall
   falls to rubble blocks).
   **Placed again, it's REAL in Jak's game, and as many as he likes** (his 23:5x: "if Steve replaces a scout fly box after breaking one he can
   place a new or extra of any assets he might break, boss, mob or anything"): a placed scout-fly box is one Jak can break open, a crate has
   its orbs, an enemy or a boss item spawns that enemy fighting (the game's own process, started by our build: GOAL side), extras included.
   The item CLONES ITSELF in the hotbar (his 23:5x "it should clone itself in Steve's hotbar so he can place a new one in the world and put them
   in new places for Jak to reach"): placing doesn't use it up, like a creative block, so he builds Jak new routes and challenges.
6. **Jak's vehicles and minigames for Steve** (his 23:2x "Minecraft can also use the speed boat and play the minigames in game Jak"): the
   Zoomer, the boat to Misty Island, and the minigames (fishing, Zoomer races, the cannons, ...), from Minecraft's controls.

**Destruction, his 23:2x: "fully destructible environment: if I blow up a path just right it should collapse; every single part of Jak's
world should fall apart and crumble like a real explosion would do to something".** So step 4 is STRUCTURAL, not only holes: every piece of
the level (tfrag/tie/shrub, from the .fr3) cut into blocks with what holds it up (a support graph to the ground); TNT breaks blocks in its
reach (splash, by distance), then every cluster no longer joined to solid ground falls and crumbles (Minecraft falling blocks / debris),
the game's collision losing what fell. As Teardown does with voxels; to be studied before it's built (how it finds unsupported clusters
fast, how far a frame can go).
