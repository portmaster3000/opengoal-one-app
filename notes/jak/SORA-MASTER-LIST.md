<!-- Pasted by him 2026-12-24 22:40 with his words: "but built into jak one and 2 3". Names in it are "from memory" (it says so): check each against his files and the source. -->
KH2 Sora in Jak 1: Master List

Goal: KH2 Sora, Donald and Goofy visit Jak's world. Everything Sora kills gives EXP, he levels and unlocks abilities as in KH2, and he can use eco on top of his own powers.

0. Assumptions and ground rules
Host game: Jak and Daxter: The Precursor Legacy, built from the OpenGOAL decompilation (the moddable PC version). If the project uses a different base, sections 3 and 4 change the most.
KH2 data is read with the OpenKH toolkit. Final Mix has extra content (Limit Form, Dodge Roll, more abilities); items marked FM exist only there.
File and table names below are from memory. Confirm each against the OpenKH docs and the OpenGOAL source before relying on it.
Use your own copies of both games and keep extracted KH2 assets private. If the mod is ever shared, share it as a patch that needs the player's own copies.
1. Grab from KH2: assets
Models and textures
[ ] Sora, base KH2 outfit
[ ] Sora form outfits: Valor, Wisdom, Master, Final, Anti, Limit (FM)
[ ] Donald
[ ] Goofy
[ ] Keyblades: Kingdom Key first, then every other one wanted
[ ] Second Keyblade models for Valor, Master, Final
[ ] Donald's staves and Goofy's shields
[ ] Face textures and expression sets for all three
Animations (per character, per form)
[ ] Idle, walk, run, turn, stop
[ ] Jump, double jump (forms), fall, land, ledge handling
[ ] Ground combo chain and every finisher
[ ] Air combo chain and every finisher
[ ] Guard, guard hit, Counterguard
[ ] Dodge Roll (FM), High Jump, Quick Run, Aerial Dodge, Glide
[ ] Each ability's own animation (Slapshot, Slide Dash, Guard Break, Explosion, Finishing Leap, Upper Slash, Horizontal Slash, Retaliating Slash, Aerial Sweep, Aerial Spiral, Aerial Finish, Aerial Recovery)
[ ] Magic casts: Fire, Blizzard, Thunder, Cure, Magnet, Reflect  (all six work at level 1 from the ground on the S26, 2026-12-25 03:50; owed: air and finisher casts, levels 2 and 3, sounds, Magnet's ripple)
[ ] Drive transformation and revert
[ ] Form movesets: Valor, Wisdom (skating and shooting), Master, Final (floating Keyblades), Anti, Limit (FM)
[ ] Hit reactions: light, heavy, launch, knockdown, get-up, death
[ ] Item use, level-up pose, victory and idle fidgets
[ ] Donald and Goofy: movement, attacks, spells, hit reactions, follow behavior, team Limit animations
[ ] Trinity Limit
Effects
[ ] Keyblade swing trails
[ ] Hit sparks and finisher bursts
[ ] Each spell's particles, all three tiers
[ ] Drive transformation flash and form auras
[ ] HP, MP, Drive and munny orb visuals
[ ] Level-up and ability-learned effects
Audio
[ ] Sora battle voice clips (attack, hurt, spell names, form shouts)
[ ] Donald and Goofy voice clips
[ ] Keyblade swing, hit and guard sounds
[ ] Spell sounds
[ ] Orb pickup, level-up, menu and command sounds
[ ] Optional: battle and field music
HUD and menus
[ ] Command menu (Attack, Magic, Items, Drive)
[ ] HP and MP rings with portraits for all party members
[ ] Drive gauge and form timer
[ ] Lock-on reticle
[ ] Reaction Command prompt
[ ] EXP and level-up popup, "obtained" popups
[ ] Pause menu screens: status, abilities, equipment, items
2. Grab from KH2: data tables

Mostly in 00battle.bin and 03system.bin.

[ ] LVUP: per-level EXP needed, stat gains, and ability learned for Sword, Shield and Staff paths
[ ] PLRP: starting player stats and slots
[ ] BONS: bonus rewards (HP, MP, Drive, slots, abilities) to remap onto Jak events
[ ] FMLV: form level requirements and what each level grants
[ ] ATKP: attack parameters (power, element, hit behavior) for every move
[ ] MAGC: magic costs and behavior
[ ] LIMT: Limit data
[ ] SUMN: summon data (optional)
[ ] PRZT: orb and item drop tables
[ ] ENMP and LVPM: enemy HP and level scaling, as the template for Jak enemies
[ ] ITEM: items, equipment and Keyblade stats with their abilities
[ ] CMD: command menu entries
[ ] Ability list with AP costs
[ ] MP recharge timing and Drive gauge gain rates
3. Systems to rebuild in Jak's engine
[ ] Player controller that swaps Jak's moves for Sora's state machine
[ ] Combo system: chains, finishers, ability-driven branches
[ ] Lock-on targeting and a lock-on camera mode
[ ] Stats: HP, MP with recharge, Strength, Magic, Defense, AP
[ ] EXP and level-up, reading the LVUP table
[ ] Ability menu with AP equipping
[ ] Drive gauge, form switching, form timers, form levels, growth abilities passed back to base Sora
[ ] Magic with tiers
[ ] Party AI for Donald and Goofy, including removing them during Drive Forms
[ ] Guest party member: Jak and Daxter
[ ] Orb drops and pickup
[ ] Items and quick-use
[ ] Save data for all of the above, added to Jak's save file
[ ] Reaction Commands (optional, build last)
4. Jak side: what to hook into
[ ] Enemy death event: award EXP, roll orb drops, count toward form levels
[ ] Enemy health: give each enemy type real HP so combos matter
[ ] Enemy hit reactions: stagger, launch, knockback
[ ] Jak's health: replace the three-hit system with Sora's HP bar
[ ] Death and respawn: keep Jak's checkpoint respawn, restore HP and MP
[ ] Eco vents, eco pickups and eco timers (see section 6)
[ ] Power cells, Precursor orbs, scout flies: keep as the world's collectibles and fire unlock events from them
[ ] Bosses: Dark Eco Plant, Klaww, Gol and Maia's robot, each given HP phases
[ ] Zoomer, Flut Flut and fishing sections: decide what the party does during them
[ ] Cutscenes: Sora, Donald and Goofy added as visitors, or left out of scenes
[ ] Level geometry check with High Jump, Aerial Dodge and Glide so nothing breaks
5. Enemy EXP: everything Sora kills

Starter tiers to tune. Type names follow the OpenGOAL source as best I recall.

Tier	EXP idea	Enemies
Small	Low	Lurker crab, lurker puppy, jungle snake, swamp rat, swamp bat, baby spider, snow bunny, lurker worm
Standard	Medium	Babak (basic lurker), hopper, bone armor lurker, kermit (swamp frog), puffer, driller lurker, gnawer
Heavy	High	Bully, double lurker, yeti, quicksand lurker, balloon lurker, ram, citadel bunny
Mini-boss	Very high	Mother spider, Misty Island ambush wave
Boss	Large bonus plus reward	Dark Eco Plant, Klaww, Precursor Robot
[ ] Add a small EXP bonus per power cell, since Jak 1 has fewer enemies than KH2
[ ] Scale enemy HP and EXP by area so later hubs keep up with Sora's level
[ ] Decide respawn rules so EXP can be farmed but not abused
6. Eco on top of Sora's powers
Eco	Jak's effect	With Sora
Green	Heals	Restores HP, and a little MP when HP is full
Blue	Speed, pulls in orbs, powers machines	Keeps its world functions, speeds MP recharge and stacks with Quick Run
Red	Stronger melee	Strength boost on every Keyblade hit, bigger finishers
Yellow	Ranged shots	Free ranged Keyblade shots, or Fire at no MP cost, while it lasts
Dark	Damage	Hurts as normal; optional chance to push Sora toward Anti Form
[ ] Eco timers shown on the HUD beside the Drive gauge
[ ] Decide whether eco and Drive Forms can be active together (suggested: yes, since stacking is the fun)
[ ] Optional: collecting eco fills a little Drive gauge
7. Unlock schedule in Jak's world
KH2 source	Jak 1 source
Level-up abilities	Unchanged, from EXP
Boss bonuses	Dark Eco Plant, Klaww, Precursor Robot
Story bonuses	Power cell milestones: 10, 25, 50, 72, 101
Valor Form levels	Hits landed
Wisdom Form levels	Lurkers defeated
Master Form levels	Precursor orbs collected
Final Form levels	Dark eco enemies and bosses defeated
Magic and tier upgrades	One per hub: Sandover, Rock Village, Volcanic Crater, Citadel
Keyblades	Hub main cells, all scout flies in a level, boss clears
Munny	Precursor orbs
8. Suggested build order
Sora's model in the world with Jak's existing moves
Sora's movement and basic ground combo
Enemy HP, hit reactions, EXP and level-up
HUD and command menu
Abilities and AP
Magic
Eco interactions
Donald and Goofy
Drive Forms and growth abilities
Unlock schedule, bosses, guest Jak, polish
9. Test checklist
[ ] Every enemy type dies to combos and awards EXP
[ ] Level-ups grant the right stats and abilities for the chosen path
[ ] Each form transforms, times out and levels correctly
[ ] Growth abilities do not let Sora skip triggers that break progression
[ ] Each eco type applies, stacks and expires correctly
[ ] Saving and loading keeps level, abilities, forms and items
[ ] All three bosses are beatable and not trivial
[ ] Vehicle sections start and end cleanly with the party

## His words when he sent this list again (2026-12-24, about 23:25)
"fallow this build osra with his power amiantion flying athing he has from his game to jak as if swuare built him into the gaem wit no bug like he visit from kindom heart lmao"
= follow the list and its build order (section 8), with his powers, animations and flying (Glide, High Jump, Aerial Dodge), no bugs, as if Square built the visit.
One change to step 1 on his earlier words: he is not shown on Jak's movements again; step 1 and 2 go in together.

## His words, 2026-12-24 about 23:40
"dolamd goffy must come along for all of to work as intend how he should in his game to how he does in jak ann the ememies and boes for sora can be the heartless that sora levels from but are jus jak monester and stuff so anything should be able to level and make sense when leveling up fallow countitlty when making the mods addding sora fully outside his sort into jak as if hes was built into jak"
- Donald and Goofy are REQUIRED, not optional: party, attacks, spells, limits, away during Drive Forms, as in KH2.
- Jak's own monsters and bosses take the part of the Heartless: same monsters and looks, EXP, HP and drops like Heartless. EVERY enemy and boss gives EXP that fits its strength; no enemy may give nothing.
- Continuity: he is a visitor from outside his own story. Nothing in Jak's story breaks or contradicts it, and KH2's own order of learning (levels, forms, abilities) is kept.

## His words, 2026-12-24 about 23:50 (after seeing the KH2 moves film)
"there alot of bug in the amintation and somtimes he doesnt stand if donland and goofy dont exist he can use his forms and make veryone playable in kingom heart all the people chaarhter that have a key blade make them also playable in jak"
- The film had real faults (first seen: stance and combo ends with the shoe soles turned up). No move counts until feet, knees, arms are checked by number AND by eye against KH2.
- Forms must work when Donald and Goofy are not there (off, or away).
- Every Keyblade wielder in his KH copies becomes a playable character in Jak: which ones his files hold is to be read from the files, not from memory.

## His words, 2026-12-24 about 22:50-23:22 (these are rules)
- "sora doesnt allways have his key blade out arms wrong and stance is wtong and is way to fast still usign jak egine take his own egine from my copy of kh2 and port evertthing about him to opengoal"
- "dont swtich use there own code reveervere enginer the game and pull  his actully code out" / "never imitation we making the real thing"
- "evething ffrom his game code even the save sphere goes into jak use the actully game code" (he allows touching the KH2 folder; not needed: we work on a copy)
- "his model all fugged lmao he not even in his shoes right lmao" -> fixed 23:20 (see SORA-MOVES.md)
- "it strechtedf ... reverse engienr and grab his code so it work like as good as garry mod link orcirna did ... port the hero in a smiler fanish for sora like we did every other hero and use the list i gave accounr for evething no mistakes no lag no mbug gltiches everhint shoul work how he does in game form everthing munny drop treuasure drop in jak now from sora side only tkae evething from sora kh2 outside sorty line and put in jak lol but make sesne"
  -> Munny, prizes and treasure drops come from KH2's own tables and code; Sora's side only, none of KH2's story; it must make sense in Jak.
- Pasted plan he adopted: no imitations; note the KH2 address for each port; one scale for body, speed, jump, hits; order = sleeves, movement, save sphere, zoomer, flut flut; finish and picture one before the next; Jak keeps the mount's physics, only the rider changes; KH2's Light Cycle pose as the riding base; Donald and Goofy hidden while riding.

## His order, 2026-12-25 about 00:22 (his words)
"ewven all sora summons ui forms and party member there skill magic evething must work in jak keep working over night in the same way even all of ui everthing i mean everthing lol"
So ALL of these, from KH2's own code and data (never an imitation), working in Jak:
- UI: HP/MP/Drive gauges, command menu (Attack, Magic, Items, Drive/Summon, shortcuts), reaction commands, party gauges, enemy HP, munny/prize and level-up messages, the whole START menu (items, abilities, customize, party, status, journal), save menu.
- Forms: Valor, Wisdom, Master, Final, Anti (Limit is only there if his files hold it), form levels and growth abilities.
- Summons: Chicken Little, Genie, Stitch, Peter Pan, with their gauges and limits.
- Party: Donald, Goofy and every world party member, with their own skills, magic and Limits.
- Magic: Fire, Blizzard, Thunder, Cure, Magnet, Reflect, all levels.
Order chosen by me: gauges + command menu, combos/EXP/levels/abilities/chests, magic, forms, summons, Donald and Goofy, the other members, menus.

- 2026-12-25 04:50: abilities by level, High Jump, Dodge Roll, Aerial Dodge, Glide done at level 1 on the S26; Quick Run, Guard and the ability swings not yet.

## His words, 2026-12-25 morning (all in force)
- 06:16 "attacking amtiomtion dont seem like they land then monster diees" -> spark, push, stagger, sounds (built, app 66/67).
- 06:24 "treating sora like he visit jak as if they made it world in jak 1": the rule for everything.
- 06:27 "when you think it done play the mod and make sure donalnd and goofty work and his summons and magic everthing".
- 06:36 "small bugs when sora fall off a ledge or jump it seem like there ssomthning wong with his amtniations"; check ALL drive forms, magic, summons; their CUTSCENES (transformation, summon scenes) play in Jak; everything Sora does in KH2;
  killing monsters AND BOSSES levels him as in his game; "you diedicde how the level sysem should work for sora and the gang"; a GTA V style MOD MENU in Jak to spawn Sora or anyone else we make.
- 06:41 "if sora has a smin amation which i think he does give it to him in jak also so when sawming it doesnt look odd": KH2's human Sora has none (P_LM100 is the merman); KH1 FM in the same Steam collection has him swimming: use those.
- 06:36 swimming must not glitch between the KH1 and KH2 body: mockup first; "his jhumnping amation seems wonrgt andhes feet are broken cant see when standing still" = feet not to be seen when he stands still, and the jump looks wrong. Everything as if Jak were one of his worlds.

## 2026-12-25 morning, his words
"keep working ovren night they should be able to beat jak 1 2 3 put themn in all 3 lmao": Sora and the gang in all three games, and each game must be BEATABLE with them. Test = the scene list of each game played as Sora (every task that needs Jak's own moves, eco, rides, guns, Dark/Light Jak, the board, vehicles must have a way for Sora).

## 2026-12-25 08:0x, his words
"also bring sora own boss and emmies to jak lmao allow baisc hertless that would spawn during free roam to span for sora and allow it tl be turned off and sepoirth in kh2 one of the hardest fight in kh2 make him fughtable in jak and use him to figure  how sora can work and beat jak 2 and 3 1"
- KH2 Heartless (own models, movements, blows, thinking from their .bdx, HP and EXP from enmp/lvup, drops from przt) appear near Sora in free roam; menu switch off/on; never in cutscenes, on rides, in water, near a task.
- KH2 bosses; Sephiroth whole (own model, moves, script, desperation move, own HP and strength) somewhere he can be fought again.
- What Sora needs to stand up to him = the measure for Jak 2 and 3.
- PLAN AND MOCKUP FIRST.

## 2026-12-25 08:2x, his words
"add all keyblades to jak 1 2 3 and his duell keyblade forms for drives allow him tol hold two look up kiungdom heartswhen putting it jak never guess uise it own files"
- Every Keyblade of KH2: model, pictures, strength, magic, ability, name and words from KH2's files; chosen in a menu; Jak 1, II and 3.
- Valor, Master and Final hold a second one, chosen on its own, as in KH2.

## 2026-12-25 08:31, his words
"and yes emmies drop stop for sora in jak and put chest from sora world in place it made sesne prop anythinh likr iy was a kingodm heart desttsation is hte idea lmao and let sora own pause menu work ui menu outsidede his combat one workj and check all summon and speiceal comabat abitklys and make sure everyione playable from each world is in jak  1 2 3 and chest and p[orts where it make sense and let eco power sora and freidns how they power so he can break metal box andscot fly crates let the keyblade be able to break anything box type in jak worlds 1 2 3 and also lot drop beidsde hp and munny his enitre loot table i am p[uting all of sora beside his sortty into jak games all off sora pwoeer ana teams memebaers from other worelds even his menu and everhting else"
- [ ] Keyblade breaks EVERY box type (wood, metal, scout fly, dark eco ...) in Jak 1, II, 3
- [ ] Eco powers Sora, Donald and Goofy as it powers Jak (blue, yellow, red, green)
- [ ] KH2's entire drop table (przt: HP, MP, munny, drive orbs, items) from every enemy
- [ ] Sora's own pause menu (KH2's main menu: items, abilities, customize, party, status, journal), not only the battle menu
- [ ] KH2 chests, props, save points and world portals where they make sense, as if it were a Kingdom Hearts world
- [ ] Every world's party member playable, Jak 1, II, 3
- [ ] Every summon and every special combat ability checked in the game
- Only Sora's story stays out.

## 2026-12-25 08:37, his idea: JAK AS A KINGDOM HEARTS WORLD
"and what funny cause i have soruce code i can mash his actulllu game into jak it self and see if cann mmake the world part his 8 or 9 in sora in game lol  and that means sora coulkd walk up to save sphere in jak and then baord the gummi and playu his gaem lol like hiow we merge other ps2 games and cuase we reiversedf engier kh2 we can now make jak 1 2 3 a playable world in kindom hearts by mergiung games and allow them to run each games like how we run gtames in gtmod lol"
- [ ] Save sphere in Jak -> "board the gummi" -> KH2's world map -> KH2 itself runs; Jak 1, II, 3 stand on that map as worlds and lead back
- Known: we have KH2's program taken apart (addresses, tables, files), NOT its source code. KH2 PC is an x86 program: it does not run on the phone as it is. His PS2 KH2 disc through the recompiler is the road to look at for the phone.
- One game live at a time, handing over Sora's level, EXP, munny, Keyblades, forms. Plan + mockup first, after Sora is finished in Jak 1.

### 2026-12-25 08:41, more on it
"YOU WANT SORA TO PLAY THROUGH THE ACTUAL ENTIRE JAK TRILOGY AS PART OF HIS KINGDOM HEARTS ADVENTURE! i want toe merge there sorce code so decmpile my kh2 copy i wont upload and mesh them torggerther so sora can leave jak 1 2 3 lmao and go back to his game inside jak and then back to jak but build icon in his map pic gui menu and add them to the roster foir his world travel menu desgin art style for jak 1 2 3 world as if they where made by kindom hearts art time and then add sora game inside jakk and merge and allow sora to move beweteen them liek a nromal world"
- [ ] Three new worlds on KH2's world map: globe icon, name plate, picture, in KH2's own art style (mockup first)
- [ ] Sora travels both ways as to any world; his level, items, Keyblades, forms go along

### 2026-12-25 08:42, his order on the same thing
"YOU WANT SORA TO PLAY THROUGH THE ACTUAL ENTIRE JAK TRILOGY AS PART OF HIS KINGDOM HEARTS ADVENTURE! i want toe merge there sorce code so decmpile my kh2 copy i wont upload and mesh them torggerther so sora can leave jak 1 2 3 lmao and go back to his game inside jak and then back to jak but build icon in his map pic gui menu and add them to the roster foir his world travel menu desgin art style for jak 1 2 3 world as if they where made by kindom hearts art time and then add sora game inside jakk and merge and allow sora to move beweteen them liek a nromal world do m uck desgin to make sure it fits kndimom hearts desgin also biuild a keyhole for some where in jak 1 2 3 for sora to find and lock like any other world he visit"
- [ ] Jak 1, II, 3 as worlds on KH2's own world map: icon, world picture, name plate, in KH2's art style
- [ ] Sora leaves Jak for his own game and comes back, as between any two worlds
- [ ] One Keyhole in each of Jak 1, II, 3, found and sealed with KH2's own scene
- [ ] His KH2 copy taken apart further for this; private, never uploaded

### 2026-12-25 08:51, his rule on it
"donmt change anything about sora game it all oing into jak as it is just add jaks world icon to his own map sora"
- KH2 goes in whole and unchanged. Only Jak's world icons are added to its map. Plan: `JAK-WORLDS-IN-KH2.md`. Mockups sent to him 08:50.
- FOUND: no KH2 PS2 disc in his folders (that one is KH1); Steam KH2 cannot run on the phone.

### 2026-12-25 09:0x, his words (first mockups REFUSED: "kinda tame")
"and i dont like the mocks up on this round they seem kinda tame and make thhe key styel make sense cause whereing the games toghter as one sora can leave jak games like he can in his game and jump to hiis nomral map meniu fropm inside jak is the idea lmao play jak like it his game lmao but make  jak able to join in kindom heart with sora as playable threw the mod meenu sense we merging games at this pont might well go all the da way yes"
- [ ] New mockups, bolder; the Keyhole must make sense in its place and in KH2's own style
- [ ] Sora leaves a Jak game exactly as he leaves a world in KH2 and stands on his own normal world map
- [ ] Jak joins Sora in Kingdom Hearts and can be played there, switched on in the mod menu (off = KH2 untouched)

### 2026-12-25 09:1x, he confirmed the whole idea
I said back: one big game, one Sora through KH2 and Jak 1-3; he leaves Jak to his own world map and returns; level, munny, Keyblades, forms go BOTH ways; KH2 stays as it is, only Jak's icons added; Jak joins KH2 through the mod menu; Keyholes hidden in something that matters, opening the way to the next world; wild art. PC first, one game live at a time. His answer: "yes that fine but sora can jump back and forth and beat both games"
- [ ] Jump back and forth at any time, as often as he likes, in the middle of either story
- [ ] BOTH beatable start to end: KH2 whole, and Jak 1, II, 3 whole

### 2026-12-25 09:0x, his words on the map mockup (REFUSED)
"that not kh2 map menu lol dont resdfins an entire map menu figure how they work in the acfutal game"
- [ ] KH2's real world map, as the game has it: its own space, camera, ship, spots, windows; ONLY Jak's icons are added

## Orders of the afternoon, 2026-12-25 (his own words, newest last)
- U40: Sora should beat a boss as well as he moves in his own game, no movement bugs.
- U43-U47: Sora part of the main game (built), saves, jumps, attacks, Goofy, other forms, voices, buttons, his own moves and music, Heartless; test on the S8; use the world map to go back to his game.
- U48: "we striaght up goiong trubo lol is the idea so evething has to wrok also chest in place that dont make adn confusing how to open button maping should work how it work in the game all ui should so everthing even teh rare menui now work in jak lol everthin i mean everthin and sora seems to grow and shrink it missable"
- U49 (~17:10): "his game is fully going into jak world srtoy and alll and sora able to swtich around worlds using his save point" -> all of KH2 (worlds, story) inside Jak; the save point is where he switches worlds. Needs the plan + mock-up first (JAK-WORLDS-IN-KH2.md).
- U50 (~17:20): "let also merge my kh3 deceompile my own bough verion on my desktop and revesvse engiener kh3 into jak as well" -> KH3 from his own Steam copy, read only, private. After KH2's Sora is whole. KH3 is Unreal Engine 4: another program, other files, everything read anew; look at steam-gate\HANDOFF.md first for what is known.
- U51 (~17:30): "aslso diedied wich kingdom heart music play in what workd froim each kh1 2 3  i have all the kingdom hearts i havce the remix lol" -> decided: jak\MUSIC.md.
- **U58 (~18:45), THE MEASURE FOR ALL OF IT: "i am making a fan merger lol is the ideas is if there game where merge by the devs them sefls"** -> every part is judged by: would Square and Naughty Dog have shipped it like this together? Nothing bolted on; each game's own look, sound, buttons and rules on its side, one save, one map, one story reason for each crossing.
- **U57 (~18:30): "also make so sora when going back to jak from his game can land in part of the world like he could in his own game and use the world icon map stuff we made to add to kh1 2 3 menu and worlds"** -> choosing a Jak world on the map lets him pick WHERE he lands (KH2's own way: the save points he has visited there), and Jak's icons go on KH1's, KH2's and KH3's maps.
- **U56: "use music from each game ..."** -> KH1 (in), KH2 (in), Chain of Memories, Birth by Sleep, KH3; Dream Drop Distance is not in the 1.5+2.5 collection (it is in 2.8).
- **U55: every place and every boss its own fitting tune as Sora; as Jak, Jak's own music and features come back.** Built (table in sora.gc, `jak/MUSIC.md`), to be tested.
- **U54: Traverse Town music in the very first village as Sora.** Built (KH1 tune 104, battle 131).
- **U53: a power cell as Sora is just picked up, no Jak and Daxter dance.** Built (`kh-cell-code`), to be tested.
- U52 (~17:40): "and merge evertthin from each game into jak 1 2 3 aksi lol full game mergiung now lol and i keep this one privat this my super dream mod i wanted to see lol how would look if every bit of code was shared with jak lol and it looking cool so far but nor likew it own games yet use all three to learn how to buiild never guess" -> KH1, KH2, KH3 whole into Jak 1, 2, 3; private; his measure: it does not look like its own games yet.

## New orders, 2026-12-25 evening (his words)
- **U59** (~18:50) "also make sure it work on the pc verison of are the games both ways also so i can use my mod on the pc" -> the mod in a PC build of Jak, and both ways Jak <-> Kingdom Hearts.
- **U60** (~18:55) "i wasnt sure but it very hard to miuss sora and gang slide on the floor also sora own ledge grab doesnt work  i am  merging the games as if the devs did them selfs for crhismas lol"
  - feet sliding: FIXED (measured on the S8). Ledge grab: KH2's own, BUILT, filmed on the S8 (hang, climb, land).
- **U61** "that what i want for crhismas a true merge of kinghdom hearts 1 2 3 in all 3 jak games like the deves merged it them selfs" -> THE GOAL.
- **U65 (2026-12-25 19:33): "use both s8 and pc keep working"**: test on both; PC test runs allowed again after the 19:18 blue screen, one at a time.
- **U64 (2026-12-25 19:05):** "he able should be able to be his boss use causples mock up anything if you have to frist it stills off but yet funny lmao and fingers have gotten big also hud and sora astuff show at boot lmao"
- **U63 (2026-12-25 19:01):** "keep working overnight s8 is free for testing"
- **U62 (2026-12-25, 18:55), his words:** "sora amtiations compare one to one in the games to jak and make sure there no vuisal bugs hidding"
- **U66 (25 Dec, ~20:16): "and now do that for are garry mods heros on the sora lol and sabox lol that was i try to point for gmod and sabox lol"** -> the way Sora was put into Jak (his own movements, change-over, hits, gauges, sounds, tables, all from KH2's own code, measured against it) is what he always meant for the heroes in Garry's Mod AND s&box. Opens both again (they were paused / dropped). Sora first, then the other heroes, each from its own game.
- **U67 (25 Dec, ~20:23): "now move sora mod intop sabox and gmod in the same way bring everyone from each game prop assets boss in a creative tab for spawning with the prop gun and all the hero can help fight wth sora and his boss eevery chest item anything in kh 1 2 3 go into gmno d and sabox so they be used there as spawnable asset every npc boss in each game into sabox and gmod with the same effort we did for jak"** -> plan in SORA-EVERYWHERE.md, part 2.


## U79 (2026-12-26 ~17:20), his own words under another pasted chatbot text
"fully decvomipile each now and starting buiilding into minecraft as the  new host for each game so sora alble to pic icon form his map to what ever games ingitereated so far and have icons for he cna now go to from his game runing in minecraft and need to to be ablt call sora save thiny fgrom anywhere just incase he get lost in minecraft or travel to far from in other games"
- Each game gets decompiled further and built into Minecraft as its host, game by game (honest: whole-game decompilation is long; systems are taken over one by one, each proven in play).
- KH2's map shows an icon for every game that is in: only what one can really land in is selectable.
- A SAVE POINT he can CALL FROM ANYWHERE (Minecraft, KH places, later Jak): KH2's own save point; from it the travel map. So he is never lost.
- The pasted text's good points: a real value can still be applied wrongly, so check what each value controls; prove Sandover by landing in it as Sora and as Steve, switching inside, coming home, repeating without leaks.

## U78 (2026-12-26 ~17:00), his words
"that sora can travel any world and so can steve sense we hositn the decimpoiulefd games in minecraft now lol is the idea also i hadyou make world icon lol so  minecraft cleint still exist in the back round when sora but then press are buttoin to swtich to minecraft well till in the khgames or jak games even as sora so sora should be able to neter jak game from the kh2 own map menu sense we have sorce code we dont have to make are own we can use there lol"
- Sora AND Steve travel to any world. One button switches Sora <-> Steve anywhere, also inside KH and Jak places; Minecraft goes on running behind it.
- Jak games are entered from KH2's OWN map (icons: Sandover, Haven, Spargus; spots in kh-minecraft\PLAN-SORA-GAMES.md / JAK-WORLDS-IN-KH2.md). Jak = real source (OpenGOAL): use it. KH2 = numbers and rules read from its program; no whole source.
- U77 = the pasted "Universal Gummi Ship" text + "fact check this": answer in kh-minecraft\PLAN-SORA-GAMES.md.

## U76 (2026-12-26 ~16:30), his words
"did u happen to decompile kh3 also and do the same thing i have an idea for liuttle bit later for the world map if so"
- Truth: KH3's program is NOT decompiled and none of KH3 is converted yet. But its files are readable: `D:\steam-gate\kh3-work\kh3-files.tsv` lists all 484,133 (only 71 are encrypted); our readers from November: `steam-gate\kh3\tools\KhPak.java` (list, extract), `KhAsset.java` (properties, Texture2D to png). His Steam folder stays read only.
- KH3's world map: `Levels/wm/wm_01`, `Maps/gm` (umap/world_icon_bake, gimmick/g_gm_WorldMap*), `GumiShip/Blueprints/WorldMap/Icon`, `Blueprints/WorldMap/TresMapJumpData` (landing data, by its name; not read yet).
- Missing: readers for StaticMesh, SkeletalMesh, materials, animations and level (umap) placement. "Packs locked, capture later" in older notes is WRONG.
- His own idea for the world map comes later: wait for it.

## U75 (2026-12-26 ~16:00), his words, with a pasted plan he wants followed
"is the next idea so make a moc up of minecraft as if they itfor the world map in sora world and we using kh2 travel menu to move sora wronund worlds like normal in his game minecraft just run his game now lmao is the idea"
Meaning: Minecraft hosts Sora's games; Minecraft is a world on KH2's own travel map; Steve and Sora switchable with separate progress. Mock-up shown the same hour. Plan: `kh-minecraft\PLAN-SORA-GAMES.md`.

## U68 (2026-12-25 ~21:20), his words
"also make sora own level sysdtem and how he get stuff work in sabox gmod and all jak games he should be ebale ot get to level 99 naurtal by beating things like in his read the games bluepirnts copy merge code what eger it takes sounds voices attafcks every even boss scripts and phases and keyblade props dont need a boss script lol oinly the things that actully fightable in game need it also allow chest to to be open in sabox gmod anything in each every single line code smashed into gmod sabox jak game merging style no stoping keep working overt night"
1. Levels 1-99 from KH2's own tables (EXP to next, HP/str/mag/def/AP a level, what each level gives), earned by beating things, in s&box, Garry's Mod, Jak 1, 2, 3.
2. How he gets things: drops (munny, HP, MP, drive orbs, items), chests with KH2's own contents, by KH2's own tables, everywhere.
3. Sounds, voices, attacks of every fighter; bosses with their own scripts and phases. Only what can be fought in KH2 gets a script; Keyblades and props do not.
4. Chests open in s&box and Garry's Mod.

## U69 (2026-12-25 ~21:35), his words
"for sabox and gmod make surew are mods work on any map even addons maps besides one i have install if i nstall new one later li want al cotent mashed into sabox and gmod and contorlller npc and playable everthing from each kh game i have i mean every game sesnse we doecmippoled them might as well pull everthiing and mash into each other also need jump when power with blue eco"
1. Every mod of ours works on ANY map in s&box and Garry's Mod, add-on maps too, also ones he installs later: nothing may depend on a map's name, a navigation mesh or a floor height.
2. Everyone of every KH game he owns: an NPC he can command, AND playable.
3. Blue eco launch pads must throw Sora (seen by him in the last robot test).

## U70 (2026-12-25 ~21:45), his words
"anbd render every kh game map chian memeoirs dream drop kh1 2 3 into gmod but decomipled them into soruce code so thety can run inside gmod egine instread and sabox assets every the games get merged and ranb insifdf gmod sabox code how did ffx is the idea fgor each kh game i ahvew"
1. Every map of KH1, KH2, KH3, Chain of Memories and Dream Drop Distance as real places in Garry's Mod and s&box (drawn, walked on, lit), run by the sandbox's own engine, not a picture and not the KH program beside it; as FFX was done.
2. Per game he owns: assets, then the game's own rules running as our code in both sandboxes.

- **U73 (Dec 26, ~11:55):** "also merge there level asset everthing i simlier way into are minecraft ring gate project but not redered threw the remote it own mod with the same level of love and work for sabox garryh mods and minecraft" -> ALL of KH (rooms, people, enemies, bosses, chests, Keyblades, props, drops, levels, doors) in Minecraft as a mod OF ITS OWN in the Ring Gate family, real in the world, NOT through Ring Gate's remote; same care as in s&box and Garry's Mod.
- **U73 (Dec 26):** "also merge there level asset everthing i simlier way into are minecraft ring gate project but not redered threw the remote it own mod with the same level of love and work for sabox garryh mods and minecraft evething get a creative tab for minecraft as well aseet props anything fihghtable boss all sora also put into minecraft" (Minecraft: its own mod, creative tabs, rooms, props, fighters, bosses, Sora)
- **U72 (Dec 26, ~11:50):** "every map room should fully expkloire able also mob spawning is causing lagg evern room map fromn each kh gtame is added and make so if sora or anything walk threw a zone trigger they still work how they should in game keep working overnight" (s&box and Garry's Mod; every room walkable, no spawn lag, all rooms of all games, triggers for anyone, overnight)
## U71 (2026-12-26 10:30), his words
"i donwload kh2. 8 with dream dorp distance on steam now phones arent free for testingm just work on the pc mods today i am goiung gto stupid crhismas partyty i dont wanna go to good thing we made those games lol"
1. KH 2.8 (Dream Drop Distance, and 0.2) is on E: `E:\SteamLibrary\steamapps\common\KINGDOM HEARTS HD 2.8 Final Chapter Prologue`: bring it into both sandboxes like the others. Read only.
2. NO phone is free: no phone tests at all until he says so. PC mods only today.

## U80 (Dec 26, ~17:50), his words
"we using the actully game files a nd map menu not a mock up map menu there own map menu with are icon add to it meant lol cause we runing there code into minecraft at this point lmao also i wanna add day night cyle well the games runing in minecraft only but as if the devs would have done for each kh game and everty single world and make every world that can be visited built onto kh2 map menu even from the other games yea even kh3 maps go into kh2 menu map"
- (a) KH2's OWN travel map (its room, ship, icons, command menu, texts from his files), only our icons added. DONE that way; told him honestly: KH2's rules are read from its program and written again in Java, Jak has real source.
- (b) Day and night in Minecraft ONLY (not the sandboxes, not Jak itself), in every world of every KH game, as the games' makers would have done it. Plan + mock-up first (standing rule).
- (c) EVERY world one can visit stands on KH2's map: KH1's, BbS's, DDD's, Jak's, and KH3's as its places come in.

## U81 (Dec 26, ~18:00), his words
"aalso make sure each game well in minecraft is 100% can beaten well it run in minecraft even all khh games and game games and still aren rendering right did  you decomiple it and mash the game right in right like we did kh games for jak games"
- THE BAR for the Minecraft side: every game (all KH, all Jak) can be beaten 100 % inside Minecraft. Told him honestly: none can yet (places, people, enemies, chests, doors are in; stories, missions, power cells are not); Jak from its real source (OpenGOAL), KH from its files and program.
- Check that every place is drawn as in its game.

## U82 (Dec 26, ~18:15), his words (after U81's)
"as either minecraft or sora and sora can go to any game and each game is headless now since it run in minecraft so sora skinm should still change based on what he in and also i want to make are own custom model for donlald tranform mation magic for each world we haved add that meand donland magic ,maake donland and gang look blockyl our what ever world there in they can stay the same for jak games cause it still work yeah but only if how the devs would do mock up the new minecrafft model form how donland magics work look it up and hpow they use it"
- (a) Each game beatable 100 % in Minecraft as Steve OR as Sora; Sora goes to any game.
- (b) Sora's look changes with the world he is in (KH2's own party table says who wears what where).
- (c) Donald's magic: a form of our own for each world we added: Minecraft = blocky Sora, Donald, Goofy. Jak's worlds: they stay as they are.
- (d) Look up how the games do and use Donald's transformation magic; MOCK-UP of the Minecraft forms first.

## U83 (Dec 26, ~18:35), his words
"things still seem worng in jak games lol like it there but not and things dont seem to be runing like the minecraft isnt runing it egine yet for each game sora and steve can explore and what ever world sora is in heartless spawn where it make sense to and make save points for landing in so the plaayer can choose where to land like how to ehey do it in kh gtames"
- (a) Jak's places are only ground, walls, light: the GAME must run in Minecraft: its actors (people, crates, eco, cells, doors, platforms, water, lava, sky) from the game's own placement lists, behaving by its own source. Game by game, for Sora and for Steve.
- (b) Heartless appear in whatever world Sora is in, where it makes sense.
- (c) Every landing spot is a save point standing in the world (KH's way): the list on the map = the save points; one chooses where to land.

## U84 (Dec 26, evening), his words
"and let shaders work in each game also  for minecrafw egine rungin each game what ever in also so shader matter and changte how a ligting also remove minecraft clouds for any shader no clouds are allowed to render when in any other game beside mineicraftt sora and steve must be able to beat each otehr game jak also lol of coruse sense wer mashin his code also they can beat each ohters games"
- (a) Shader packs must work in every game's places and really change the light there.
- (b) No Minecraft clouds in any other game's places, with ANY shader pack (pack-drawn clouds too). Minecraft's own world keeps them.
- (c) Sora AND Steve can each beat every game, Jak's too.

- **U88 (2026-12-26 night)**, belongs to U87, verbatim: "ad real time lighting not ray tracing but real emevisive llight casting of lamp troruchs stuff like shoudl acutlly work and cast prooper shadows inside that list i gave". Meaning: real-time light without ray tracing: whatever glows (lamps, torches, street lights, spells, Keyblade light, eco, crystals) really lights what stands round it, and those lights throw proper shadows; in every KH game's places, Jak's and Minecraft's own; in the same plan, mock-ups, quality steps and measurements as U87.
- **U89 (2026-12-26 night)**, a pasted text "ADDITION TO EXISTING LIGHTING PLAN: Real-Time Emissive Lighting and Dynamic Shadows" + his own words, verbatim: "also allways do thing in the devs way of doing it fallow how kingdom would haqve hearts woudl have done this lmao keeping doing mock up for things that need it". Meaning: U88 in full. Three separate things, all wanted: a thing LOOKS lit, it really LIGHTS what's round it, others BLOCK that light. Point lights (torches, lamps, fire, crystals, spells, explosions, moving shots), spot lights (headlights), sun/moon with a direction that goes round the day (long shadows at sunset). Each: place, direction, colour, strength, reach, fall-off, shadow or not. Evaluate cube shadow maps, spot maps, cascades; shadow budget (near and important lights first); no bloom, no washed-out rooms, no light from every bright picture; the games' own light first. One system for all games + Minecraft. Mock-ups first (same camera/hour, labelled): KH2 Market Street, KH1 Traverse Town, a Minecraft cave with torches, a boss fight with magic, a Jak place with headlights. Then: one test light -> lights the ground -> shadow -> moving body -> KH geometry -> blocks -> speed -> other kinds -> day/night. Standing rule: always the developers' way, as Kingdom Hearts' makers would have done it.
- **U87 (Dec 26 evening; a long pasted spec, nothing but the paste): "Kingdom Hearts x Minecraft: Enemy Mockups and Real-Time Shadow Upgrade".** What it orders:
  1. BLOCKY HEARTLESS AND BOSSES, mock-ups first, side by side as Sora's: original / blocky, original attack pose / blocky attack pose, how the movements are carried over. First eight: Shadow, Soldier, Large Body, Darkside, Guard Armor, Trickmaster, Behemoth, Twilight Thorn. Real block geometry, not Minecraft pictures on the old model; same silhouettes, colours, weapons, movements, phases, timing, AI, hits. Also Minecraft-surroundings previews. "Do not begin mass conversion until the initial designs are reviewed."
  2. REAL-TIME SHADOWS WITHOUT RAY TRACING: look at the existing renderer first (who casts, who receives, shadow maps there, shared depth, speed); no second shadow pass where one can be extended; shadow maps, cascades, PCF, bias weighed by measurement; for everyone that moves (Sora, Donald, Goofy, Steve, Heartless, Nobodies, Dream Eaters, bosses, vehicles, props); each game keeps its look; blocks <-> KH both ways; Low / Medium / High, optional.
  3. MOCK-UPS of five scenes, before / after, same camera and hour, labelled as mock-ups: A Minecraft forest, B KH2 Twilight Town, C KH1 Traverse Town, D large boss fight, E blocky Heartless.
  4. Then ONE small shadow test (still place, one moving figure, one large boss, mixed blocks and KH), measured, compared with the mock-ups; wider only after that. Not "done" because it compiles or shows one shadow. Nothing that works may break.
  Its advice: start with Twilight Town and the Overworld, then Darkside; extend Minecraft's own drawing rather than replace it.
- **U86 (Dec 26 evening), verbatim:** "block sora and gang should be able to beat any boss in the game also draw up  blocky form for the drive form aswell" -> (a) blocky Sora, Donald and Goofy must be able to beat EVERY boss (proven one by one in the real game, in blocky look); (b) blocky Drive Forms (Valor, Wisdom, Limit, Master, Final, Anti): drawing first, then built on each form's own skeleton and movements like U85.
## U85 (Dec 26, evening): a pasted spec, and his own words "abd make a swtich to turn it off also"
The blocky (Minecraft) forms of Sora, Donald, Goofy change ONLY the look:
- They hang on each character's ORIGINAL skeleton and play the ORIGINAL movements (walk, combos, air combos, guard, dodge, magic, reactions, Drive Forms, Limits, summons, hurt); never Minecraft's generic ones. More box segments (elbows, knees, hands) where needed. Weapons stay on their own joint.
- Combat rules, timing, hit detection, damage, speeds, jump, AI, HP, equipment, abilities untouched. A game's own set stays (KH2 Sora stays KH2 Sora in a KH3 world).
- On when he comes into Minecraft, off (his right look back) when he leaves; many times over without drift; nothing lost.
- Proof: original and blocky side by side in the same movements and in real play. "Never claim success without testing."
- A SWITCH to turn the blocky look off.
Mock-up drawn: E:\kh2-work\wm\blocky.png (blocky.py).

- **U90 (Dec 26 evening), his words:** "also do a few vewrison of mock dont allwayts argee on the frist mock do one or two more to make sure they pass as how the devs would do it make no bugs or error anything small". Meaning: two or three versions of every mock-up, each judged against how the games' own developers would do it, small faults fixed, then the best one.
  - Done for it: blocky foes in three rounds (`kh-minecraft/mockups/blocky-foes-1/2.png`), light and shadow mock-ups in five rounds (`light-1/2/3-*.png`). NOT in the game yet.

- **U91 (Dec 26, ~18:00), his words:** "keeep working on that and tell the gamea are beatable in minecraft". Read as: yes to PC tests again (one at a time, off the bad core), and keep on until the games are beatable in Minecraft.

**U92 (Dec 26, evening), verbatim:** "anything that cast should keep casitn at night that make sene in each kh game and jak"
= whatever gives light (lamps, torches, fires, windows, lava, crystals, spells, glowing eyes, eco) keeps glowing and keeps lighting what is round it, with its shadows, at night, in every KH game and in Jak's worlds, where it makes sense in that game. Done before the story work goes on.

**U93 (Dec 26, evening), verbatim:** "but the lighting shoul strill fit the deve of each game kh game and jak also see if ffx remeaster was left uncrytprted and do the same thing lol"
= (1) each game's lights keep that game's own developers' look; (2) check whether the FFX HD Remaster's files (his Steam copy, READ ONLY) are open or encrypted, and if open bring FFX in the same way as the KH games: places, people, fiends, map, lights, and beatable.

**U94 (Dec 26, evening), verbatim:** "yeah but it would more control over the game and asset alot more like for every kh hame do that for ffx remaster also"
= FFX HD Remaster gets everything the KH games get: places, people, fiends, weapons, animations, events, battle tables, lights, taken from its own open files as pieces of our own that we control (his Steam copy stays read only).

**U95 (Dec 26, evening), verbatim:** "and let sora and gang and heartless spawn into ffx also build a world map icon and add to the game map mmenu for kh2 into minecraft in semiler fashiion to every game sora can explore enter ffx and every thing both use subegents on lighth usage"
= FFX in Minecraft like every other game there: its places walkable, Sora, Donald, Goofy and the Heartless there, an icon of its own on KH2's travel map to land at (mock-ups first, U90). Lamps AND FFX go on together; helpers allowed, light usage.

**U96 (Dec 26, evening), verbatim:** "i dont thing ive seen athing from kh3 or the other yes beside dream  drop and ttwo place make to do all the kh gtames i own even 3 ffx also thje same love and tremeent"
= every KH game he owns gets the full treatment in Minecraft, KH3 included, and FFX too. Truth that day: KH1, KH2, BbS, DDD have their places in; KH3, Re:Chain of Memories (and 0.2 in the 2.8 set) have NOTHING in Minecraft yet. SHOW him pictures from each game as it comes in, not only KH2 and DDD.

**U97 (Dec 26, evening), verbatim:** "i am talking every game in my 1.8 that listed and 2.8 and 3 must be beatbale in minecraft how w ebeen doing for sora when outside of minecraft well in minecraft i figure i dont like swtcihing games to play to my favrite games so whyt not merge them yeah is the idea lol so that why it been so extreme"
= THE REASON for all of it: he doesn't like switching games, so his favourites are merged into one. Every PLAYABLE game in his collections must be beatable start to end in Minecraft:
1.5+2.5: KH1 Final Mix, Re:Chain of Memories, KH2 Final Mix, Birth by Sleep Final Mix. 2.8: Dream Drop Distance HD, 0.2 A fragmentary passage. And KH3 (with Re Mind if his copy has it). = 7 games. (358/2 Days, Re:coded and Back Cover are films in those sets: nothing to beat; they could play as films.) FFX and Jak beside them.
Order: KH2 (its story reads whole), KH1, BbS, DDD, Re:CoM, 0.2, KH3; places of each come in meanwhile.

**U98 (Dec 26, evening), verbatim:** "and i like b in the mock up plan" = FFX's icon on the travel map is **B, Zanarkand** (`E:\kh2-work\ffxicon\WM_SYMBOL_FX_B.glb`). To put right first: too dull at map size, pyreflies' tails look like pins.

**U99 (Dec 26, evening), verbatim:** "they death in each khgame should work how it does in minecraft how it does in there game for heartles boss everyone anything well sora  and press to rspawn in place sora ahas  a death float amation i think yes even for when micky fighjt for your when you  die somtimes program everything into minecraft every feartrure rare menu egverthing lol asset prop get creative tabn item and make are own pyhiscs prop gun for minecraft from gmod"
= (1) DEATH as in each one's own game, in Minecraft: Heartless, Nobodies, bosses, party members, and Sora: his own fall / floating animation, that game's own "continue" screen, a press and he is back in place (not Minecraft's red screen). (2) KH2's King Mickey stepping in when Sora falls in some boss fights, playable, with his own moves and rule for giving Sora back. (3) EVERY feature and rare menu of the games. (4) EVERY asset and prop an item in the creative tabs. (5) OUR OWN physics gun for Minecraft, as Garry's Mod's: grab, carry, turn, push/pull, freeze, throw; props with real weight.
Rules that hold: plan + mock-ups for new screens and the gun; what the games have is read from their data, never guessed.

**U100 (Dec 26, evening), verbatim:** "and remake all ffx 2d envemeroints into full 3d using blue priunts to how they might look only do 2d 3d arena or unless an arena is alltready fullly 3d odnt touch for ffx all map arenas for well it in minecraft never guess use blueprints gaudies images online look at fan remake and see how they made the areneaas 3d dont use them just for studyingf lol"
= for Minecraft: every FFX place that is a flat painting (142 of the 298, or painting plus some 3D) is built as a full 3D place, from blueprints: the painting itself and its own camera (field of view, place, angle), its walk floor and exits, the game's own 3D parts and pictures, concept art, guide books, pictures online. Places and arenas that are 3D already: NOT touched. Fan remakes: only to STUDY how they solved it, nothing copied. (Same wish as the memory "ffx-360-rooms-orbit-camera".) Plan + mock-up per room first.

**U101 (Dec 26, evening), verbatim:** "keep woreking over night on everthing one things finish early start the next thing and work on other things in the list and also dont use crwon sora use starter sora so he can level how he should in minecraft and in his game like nomral and unlock skill and sutff how it should make sense use the own games files and blue prints make sure every game in kh 1.8 2.8 3 and ffx get the same portitition into minecraft and make there own sktyboxs work but also share fuctionm with minecraft own lighting since we minecraft minecraft run the egine code for eac game into minecraft intead of highjacking the pipeline like we did for project gate i figured this is harder but better in the long run yes"
= (1) Work through the night, next thing when one is done. (2) STARTER Sora, not the crowned / finished one: level 1, his first Keyblade and first abilities; he levels, learns abilities, magic and forms the way his own game's tables say, in Minecraft too. (3) Every game (KH1, Re:CoM, KH2, BbS, DDD, 0.2, KH3, FFX) the same treatment. (4) Each place keeps its OWN sky, and shares Minecraft's own light (time of day, torches and blocks, shader packs). (5) The way: each game's rules and places run as code inside Minecraft, no picture piped over from another program (as Ring Gate did). Answered: yes, harder and better in the long run.

**U102 (Dec 26, night), verbatim:** "and make the games acutlly runinning well it boot to minecraft and give minecraft a way to access and change maps and explkore and make sure the world maps and stuff are actuly runing not just port everty should run as if the devs port it into minecraft cause they got bored lol anf esnyrf to mash games likes this so everthing should how it should if playing any kh game like normal and ffx depenngt what hero you are and if minecraft in anygame things still work and psanw trigger work egerthingf must be playable for human and betable for humans keep working over night"
= The games really RUN in Minecraft (their rules, spawn triggers, doors, story, maps), not only their places standing there; which rules hold depends on the hero one is (Sora: KH's; Steve: Minecraft's, and everything of the game still works for him: triggers, doors, chests, story). Minecraft gets a way to reach, change and explore every map. Bar: a person can play and beat it.

**U103 (Dec 26, night), verbatim:** "all cutscenes should voice lines everthing even picknng the stuff at the beiging of each game keep working it shouldf be like playing it in minecvraft for each game is the minecraft just happens to host the code"
= Every cutscene plays in Minecraft with its own voices (camera, actors, movements, words), and the choices at each game's start as well (KH1's and KH2's sword / shield / staff and what follows, BbS's choice of Terra, Ventus or Aqua ..). It should be like playing the game itself; Minecraft only hosts the code.

**U104 (Dec 26, 19:0x), verbatim:** "and fopr kh3 we have to change how it ligtthing talk to minecraft cause it was built in unnreal egine it lightining might not work yes"
= KH3's light must be translated for Minecraft: Unreal keeps it apart from the pictures (baked light maps, light actors, sky light, exposure). Read those from KH3's own files, put them into what our rooms are lit by (corner light, lamps, the hour), then check that it looks like KH3. Same way for 0.2 (Unreal too).

**U105 (Dec 26, evening), verbatim:** "that why other games lighitng look funky cause they have trhere own like ffx or kh3 lol we need to rework how the lighting egine talks so they work in minecraft"
= One light translator for all games: each game's own way of lighting goes in, one common form comes out, and Minecraft's side (rooms, bodies, lamps, hours, shader packs) only ever reads that common form. Plan: `kh-minecraft\LIGHT-ENGINE.md`.

**U106 (Dec 26, evening), verbatim:** "use own game filkes to make lighitng and texture fit one to one in minecradft and rewerit the egine so it talk in minecraft"
= Light AND pictures 1:1 from each game's own files (colours, tints, sizes, layers of its materials), and our drawing side rewritten to read that common form. In `kh-minecraft\LIGHT-ENGINE.md`.

**U107 (Dec 26, 19:2x), with the picture of KH3's Tram Common (noon, sunset, night), verbatim:** "somthing still seems wrong or like somthin missing keep workming over night"
= He is right: no baked light or shadows, half-read materials (neon trees, pink letter box, flat red things), no lit windows or lamps at night, nobody there. Put right from KH3's own files; work through the night.
- **U107, his next words, verbatim (2026-12-26 ~19:14):** "i think it the trees and buildgins" -> what looks wrong in KH3's Tram Common is the trees and the buildings.
- **U108, verbatim (2026-12-26 ~19:50):** "also wheb in minecraft normally the luighting seems broken when shader are off" -> Minecraft's own lighting (shaders off) looks broken in his game: find the cause and put it right.
- **U108, his next words, verbatim (2026-12-26 ~19:55):** "the distance look broken and lighting broken" -> Minecraft with shaders off: the far land / horizon and the light both look wrong.
- **U109, verbatim (2026-12-26 ~20:00):** "that better" (the run without his other mods), then "in some spots not all good yet lol i guess allways double check viusals dont break minecraft own normal lighting" -> STANDING RULE: every visual change is compared with plain Minecraft, shaders off, day, sunset, night, in and out. Some spots still look wrong.
- **U110, verbatim (2026-12-26 ~20:10):** "make an egine add so unreal lighting work in normal minecraft so  we bring unreal lighting to minecraft for kh3 it should also helpp i think" -> an engine add-on: Unreal's lighting working in Minecraft's own world, and KH3's places lit by the same.
- **U111, verbatim (2026-12-26 ~20:20):** "i thinking doinng this to all game i own that decrypted would be a good idea lol it might make gaming fun for me again all game on my desktop lol" -> after KH and FFX: every game on his Desktop whose files can be read, built into Minecraft the same way (worlds, people, light, rules). First step: a list of what is on his Desktop and which files read. No game's protection is broken for it.
- **U112, verbatim (2026-12-26 ~20:30):** "in the same we been dojing for every game on my deskop for ffx and all kh game get the same love kiunda like sabox moiunt feature but actuly ruuning the game assets and sotryt and everthing threw minecraft how we been doinglol and give all game on my deastop that uncrpted the same love" -> the goal for every readable game on his Desktop: like s&box's mounting, but its assets, story, rules, everything running in Minecraft itself. Desktop 2026-12-26: DBZ Kakarot, FFXII, FFX, FFX-2, GoreBox, Half-Life 1 and 2 family, Azkaban, Jak 2 and 3, KH 1.5+2.5, 2.8, 3, Left 4 Dead 1 and 2, Portal 1 and 2, Portal RTX, Deadlocked, Twilight Princess, Ocarina.
- **U113, verbatim (2026-12-26 ~20:35):** "and make sure storage mmagenet is good dont let all my drives file up all three are getting full when making this use storage optimmzmation keep working over night for every game on destkop in semlier fahsinon they all also get a world icon for kh2 world map room" -> (1) no drive may fill up: measure before each new game, keep only what is used, one copy, compressed; (2) every Desktop game gets its own world icon on KH2's world map; (3) through the night.
- **U114, verbatim (2026-12-26 ~20:38):** "if it can be delated delate it if we dont need it then keep working over night cont this as my yes" -> his yes to delete what OUR WORK left and no longer needs (looked at first, literal paths, written down). Not his games, saves, discs, videos, backups or proof folders.
- **U115, verbatim (2026-12-26 ~20:55, typed live in steno):** "for each game that can be add desgfin worlkd map icon mock in smeiler faishon to we been dong and make minecraft run it code all we been doing fro everyt single desktop game i have how we been doing merge them into mineceraft world asset maps everthing even there oown stuff to fightt even teverthing get a creative tab" -> for EVERY Desktop game that can be read: a world map icon (mock-ups first), its maps, assets, props, its own enemies to fight, a creative tab, its rules running in Minecraft.
- **U116, verbatim (2026-12-26 ~21:00):** "decvomiple them and revieserse each game that can on my desktop and use it own code" -> the rules of every readable Desktop game are read out of its own code and scripts and run in Minecraft (as KH2's), never imitated. A game whose files are locked stays locked.
- **U117, verbatim (2026-12-26 ~21:05):** "and yes the even dbz kakarot and gorebox any game on my desktop that can be revesrse and dceomipled it made to run in minecraft egine without needing it to actully run to how we been doing for each game" -> Kakarot and GoreBox too; the original game never has to be running.
- **U118, verbatim (2026-12-26 ~21:15), THE ORDER OF WORK:** "and make each hero in kakrot playable but only when kindom hearts is beatable in minecraft for each game we all ready done let not get ahead of self but as least port the goku and vegeta and meneu and all there power and trantionas and let them abiltys work in free roam how they would fighring allow there blast to destory minecraft world how it would it real life lol real vcoxel space enginer derustiroin in minecraft  keep working on kgindom heart and the stuff i ask frist then move on to this desktop games" -> 1 Kingdom Hearts beatable and the earlier asks; 2 THEN the Desktop games; Kakarot: every hero playable, first Goku and Vegeta with their menu, powers and transformations, powers usable in free roam, their blasts really destroy the Minecraft world (voxel destruction like Space Engineers).
- **U119, verbatim (2026-12-26 ~21:30):** "what tryting to do is merge games so i dont have to swtich or keep have many exe open that wyh merging games files and asset into minecraft like how been doing lmao" and "so that means sanbox physic gun and spawn gun should in minecraft how it does from it own game code lmao lol i feellike we should just sandobox or garryt mod but minecraft seems funnner for some reason to merge code like this lmao" -> one window, Minecraft hosts all; physics gun and tool/spawn gun work by Garry's Mod's and s&box's OWN rules, read from their files (with U99). He weighed moving to s&box or Garry's Mod and stays with Minecraft.

- **U120 (2026-12-26, ~20:50):** "keep doing what we been doing with each game and lgighint all that everthing game on desktop check back to things i ask for and do that list" -> same treatment and lighting for every game; go back through THIS list and do it, in U118's order (Kingdom Hearts first, then the Desktop games). Also, after the 20:28 blue screen: "make sure to aovid the crash on that line if you can keep working over night same stuff stikk apllty".
- **FOUND 20:50, to fix:** the KH2 story in Minecraft has second visits before first ones (bb2 before bb1, ca2 before ca1): `storywalk.py`'s order from the flags' numbers is not the order of play.

- **U123 (Dec 26, evening, to U122):** "do remake the evmemniment into just for the looks and how clothing and everthing and lighting should look" -> read as: remake environment, clothing (cloth folds, stitching, leather, metal) and lighting to that look, LOOKS ONLY: rooms' layout, story, controls and rules stay the games' own.
- **U122 (Dec 26, evening):** "i want to make ffx and all kh game look this good with are own egine addon support from this fvideo i am watching" + a picture (a video called "...asy X Remake - Tidus Gameplay", Besaid Island - Waterfalls; kept at `kh-minecraft/look-target/besaid-waterfall-his-picture.webp`). THE LOOK TARGET for FFX and every KH game, by our own engine add-on. In it: wet dark rock with fine relief, hanging plants and ferns, falls with mist, clear water (stones under it, foam at rocks, sun glints), dappled sun shadows, soft far haze, round minimap. Plan first, one Besaid place as pilot, mock-ups in versions, off switch back to the 1:1 look, fps measured on and off. Goes with U100 (FFX rooms in 3D) and U110 (Unreal light add-on).
- **U121 (2026-12-26, ~20:50):** "sora namtion isnt working how it should when he take damage from anything" -> Sora's hurt movements by KH2's own rule, for the Sora one plays and the Sora beside one, in Minecraft (then the same check in Jak, s&box, Garry's Mod). True when he said it: the played Sora had none.
- **U124 (2026-12-26, ~21:13):** "the games should look so good if i press f1 to hide minecraft i shouldnt be able to tell lol" -> the pass mark for the look of every hosted game: with F1 on (no hearts, hotbar, hand, outline, names, none of our own signs) the picture must pass for the real game. Each room is judged by an F1 picture beside the original game's, then beside the look target (U122).
- **U125 (2026-12-26, ~21:15):** "keep working over night no mistakes account for everhtingf then finish list of stuff i ask and aovidf  the crash if you can thre been day when i can leave it on all day withhj agame paused and never crash or farm on minecraft lmao" -> overnight through this list, in U118's order; avoid the crash. His clue: steady load (a paused game, a Minecraft farm) runs all day; so few, larger steps, few program starts and few file openings while working.

**U126 (Dec 26 2026, ~21:47), his words:** "use kingdom heart own games to knoiw how it should and beaten and palyable everthing make sure every world misson and rare misson is beatable evertyhing rare passable ui everhting rare even joriunal the pause menui for kindom heart thatt you let you everthing sora needs"
- Means: KH's own files say how each thing is beaten. Every world's missions AND the rare/optional ones can be beaten; every rare screen is there; Jiminy's Journal; the whole pause menu with everything Sora needs (Items, Equipment, Abilities, Customize, Party, Status, Journal, Config). In Minecraft first. List with proof: `kh-minecraft\MISSIONS.md`.


- **U127 (Dec 26, ~22:18):** "pertty build the games into minecrafft it should be this hard we have all the asset and code lol" -> build the games themselves into Minecraft, faster: assets and rules straight from the files. Told him: assets are open, the code is a finished program without source, its rules are read out piece by piece.

- **U128 (Dec 26, ~22:22):** "build a tool that helps grab code we need so we dont ahve to guess stays privfate" -> one private tool that fetches the games own code readable (function, who calls it, tables, texts, our notes) so nothing is guessed. Never uploaded.

- **U129 (Dec 26, ~22:30):** "make syure it grab the egine everthing we need to help  merge them perftectly" -> the tool (D:/oasis-code/grab.py) covers the engines: every game indexed, its parts sorted, KH2 parts matched to the sister games.

- **U130 (Dec 26, ~22:40):** "build more tools to grab every file if a game uncrtpyed grab everthing even decomipl;e it egeine and revesere engerie it" -> a files tool beside the code tool: every open game of his, every file in its archives listed and fetched on demand (mounted, no whole copies: U113), its programs indexed and sorted. Locked games stay locked.

- **U131 (Dec 26, ~22:50), THE MOTTO:** "remember are motto if there is no tool we make it and make it possible so if there no tool grab a file we need we biuild tool to do it for us everthing game code anytthin egiine sound musci everthinfg fet add to minecraft sabox and gmod every game we done so far" -> no reader for a file = write one; game code, engine, sound, music; the results go into Minecraft, s&box and Garry's Mod, for every game done so far.

- **U132 (Dec 26, ~22:55):** "at this point now we can build the game into minec sabox and gmod properly lmao now without ever gfuessing and the map room shgiould look and work alot better" -> every rule fetched with the tools before it is built, in all three; the map room (KH2 world map) rebuilt to look and work like its own: read its code (grab.py) and files (files.py) first.

- **U133 (Dec 26, ~23:05):** "it new verison of project ring gate instead using pipelines we merge asset and code now lmao so i can play and swtich worlkds from kh game to minecraft and lmao i am locing the minecradft sora gang donland magic you did good" -> direction confirmed: assets and code merged, no pipeline; the blocky Sora gang and Donald magic are LIKED: keep them as they are.

- **U134 (Dec 26, ~23:15):** "and it also make them headless this and no longer even need to boot cauase minecraft run the khgame egine code lmao same for sabox and gmod lol every game we do to get the ssame love build auto game beater tool for kingdom hearts games and the games we merging for better just auto clear objectives stuff like and make sure game fully merged make tool to full;y decomiple any game and reveserse engerrir these stay private ionly for are projects" -> (1) no original game is ever started; (2) AUTO-BEATER: a headless run (no window) that clears every mission and objective from start to end and says where it sticks, plus a MERGED check (what of the game is in, what is missing); (3) grab.py writes a whole game decompiled, readable; private.

- **U135 (Dec 26, ~23:22):** "renenenver how we merged to ps2 code games ffx into minecraft it kinda like but much better casuse we got smarter not dumber lol" -> same idea as FFX PS2 in Minecraft, done better: rules and assets taken out and merged, no old program carried along.

- **U144 (Dec 27 ~02:20):** "allway plan frist and buiklkd more tools if need master tool that does everthing we needf and support to make everthing just work frist try lol we gonna build a god tool that stay private that can make any game just work for minecraft regdless of if it code type and tweak unrealegine liughting so it talk to minecraft proplery fully in this tool bring unreal liughting to mincreaft so even kh3 games light how they shoudld as if it was runing normally master tool" -> `D:\oasis-code\MASTER-TOOL.md` (plan).
- **U143 (Dec 27 ~02:00):** "also minecraft should be eable to use all key blades with proper holeling model for frist i want everthing from each game i own kh wise merge proplelry without missing features" -> every Keyblade held right, first person too.
- **U142 (Dec 27 ~01:45):** "it should go without saying it should support any controller type and have porrper mapping when playing kindom heart worlds as sora to beat his game as normal and some hero npc or poeple just kinda stand there and dont do anything and no scripts or sounds or anything play how they should and no one die like they do in klindom heart with there own death play googlew bluelpritnts use own game code never guesss" -> controllers with KH2's buttons; people act and sound; deaths: `E:\kh2-work\khdeath.py` (KH2's action "dead": prizes, the body's own effect 2, waits half its 30 steps, fades, leaves).
- **U140 (Dec 27 ~01:26):** "tired to figure out how to use the new mod but it not lot of tabs and no real gudie lol make guide how the dev would have and i am sitll tryin to test it" and (01:31) "it crashed cant fiutre out to change to sora" -> `kh-minecraft\GUIDE.html`; in the game: Guide.java, client\GuideScreen.java, guide.txt (compiled, not installed). Crash = item pictures of 65,0xx to 65,536 bytes; mended.
- **U139 (Dec 27 ~01:05):** "build a tool that grab all the files and code and map anything andf buiildi into minecraft for us even map so you dont have to guess they just work" -> `D:\oasis-code\build.py <game>`: one command from a game's files to Minecraft, checks its own work.
- **U139 (Dec 27 ~00:42):** "build a tool that grab all the files and code and map anything andf buiildi into minecraft for us even map so you dont have to guess they just work for sabox and gmod" -> `D:\oasis-code\build.py` (built Dec 27, README there): status / find / maps / models / code / check / land / sbox. Tried on 10 maps of 9 Source games, 2-4 s each. Not in a game yet (tests stopped after the blue screen).
- **U138 (Dec 27 ~00:45):** "make sure all the wall and floor in each level render and give your sefl god mode and one hit kill in each game for testing" -> every level checked by calculation (visible surface against what one stands on and runs into), then by picture; god mode as U137.
- **U137 (Dec 27, ~00:10):** "giive your self god mode for testing and one hit kill in each game" -> a switch only the tests can set (Minecraft: KH_GOD=1), in every game. It proves a story runs through to its end; that a person can win it is still proven by runs without it.
- **U136 (Dec 26, ~22:42):** pasted an AI list "GameForge" (scanner, readers, code recovery, relationship map, completeness auditor, adapter, tester, storage) with his words "does any that help" -> answered: yes, two: the RELATIONSHIP MAP (boss -> model -> movements -> attacks -> effects -> sounds -> rewards -> story, what is missing per fighter) and found / in the mod / proven as three columns in MERGED.md; the rest exists or is not worth it now.

**U145 (Dec 27, his words):** "it should be just as playable as ffx in minecraft was lol we made that betable so should kindom hearts weven made it runheadles in gmod this should be that hard cautprure everthing devciempi;le all ofg it every kh game asset evetrhting grab all it is code and coipy 1,1 to fully so kindom heart can just straiuughtr up be played iun minecraft like how we did ffx and still do what we been doing but better evert timny" -> KH straight-up playable: KH2's real program hidden behind Minecraft as FFX was, BESIDE the merged road (`kh-minecraft/PLAN-KH2-REAL.md`).

**U146 (Dec 27, his words):** "also for all the new and old hero link mario everyone we made up them to to there tab and make therr own models placeable and press the hero swticher button lol keep working overnight" -> every hero we ever made (Link, Mario, everyone) in a creative tab of its own game, its own model placeable in the world, and reachable with the hero switch button.

**U153 (Dec 27 ~11:05, his words):** "and attacking things was just bad no death or hit amiations played how they should and sora wasnt able to use abiultys and minecraft i couldnt even telll i was hiiting anything" -> first causes read in the code: `Fighter.take` lets a foe stagger only after a quarter of its HP (bosses .12) and at most every 40 ticks, a number without a source; `ThingRenderer` turns Minecraft's red flash off in the games' places and no KH2 hit effect or sound was seen in its stead (to check); `Fighter.hurt` drops every blow within 10 ticks of the last.

**U152 (Dec 27, after his own play test, his words):** "play tested there alot of maps that dont havce flooring you can walk no textures stairs ohter places and jak look very broken and nothig work how they should from each game not beatable yet and anything pople i place dont fight the heartless for the one whod made sense to fight i also want there power and abidlty from every poerson to work and the games should work with controller suppport how it own game does some kind bug that show across all shaders when in minecraft it self and some seems off with the sky in some and cant use the hero swticer either i can beat any of the game only jak 1 show and everthing like not how it should play as a player would not script youll find bugs faster that way" (3 pictures: Yen Sid's kind of room with a wrong floor and a black table; his own forest at dusk with see-through ground; Destiny Islands with a grey broken sky and Minecraft clouds in it)

**U151 (Dec 27, ~07:20, his words):** "sounds good afctrer the keep working on th elist of ask for features and merge en decimpile and revesere einger usingt are toool for other games on the desktop leftr uncrtpyted"

**U150 (Dec 27, ~07:05, his words):** "kee[ working but look at my pc uptime i was able to keep it on all ngiht after yoy finished the work i think it you triping the cpu lol"

**U149 (Dec 27, ~04:20, his words):** "keep working overnight" (no yes to test games: asked again). Done: Sora's guard and lock-on in Minecraft, compiled, rules checked, not seen in a game.

**U148 (Dec 27, ~02:25, his words):** "keep working overnight account for evething" (no yes to test games: asked again)
**U147 (Dec 27, ~02:00, his words):** "focus all effort on minecraft when merging we going back to minecraft lol lol i reliszed gmod and sabox are kinda lame lol for now we keep the wrok the so i deidcied to go back but alll efforted focused on minecraft merging the game how we been" -> Minecraft only from now on, merging the games in as we have been. Garry's Mod and s&box: the work is KEPT (nothing deleted), nothing new is made for them until he says so. Every "s&box / Garry's Mod gets it too" in the orders above waits.

- **U154 (2026-12-27 ~11:55, while I worked):** "make sure the game fullly playable and beatable and rework the map room so it control fit better ande rthe ship doesnt move how it show in it own and it confusing to tell what map is where from wich game make the map in kh2 from each other gaem show there own landing menu if they have and when what ever world in hth kh2 gummiu map room and cuase of how most games use prespetive building even as sora well in minecraft some side of bukdings dont have wells fnish all presptive buiuild and make them full use blkueprint never guess"
  Read as: (a) every game playable and beatable; (b) map room: better controls, the ship moves as in KH2 itself, clear which place is from which game; (c) a world of another game shows that game's OWN landing menu, where it has one, else KH2's; (d) buildings made for one camera get their missing sides, from the game's own data, nothing guessed.

- **U155** (Dec 27 ~12:30): "redesgin the map room to fit all all maps from each game even jak and make there placement make use kh2 own map room for the desgin and hasve it work how it normal deos and no visual giltich dasrk spots missings textures anything"

- **U156** (Dec 27 ~12:40): "using code magic make sure each game run it own egeine inside minecraft so we dont have to guess even jak games it should frix the grass looking and lighting and some places not loadingt textures or working how theyt show and some boss not show it feels they runing but not"

- **U158** (2026-12-27 ~12:45): "the map room is missing all it degin from kh2 and some defilt world icon look streeched in some of itr assset adn the other icon from other seem off and no lighitng how it sho uld work in kh games in gummi menu"
- **U159** (2026-12-27 ~13:00): "those white doors are how world are open open in the game for the gummi ship to flly and look into kh2 games code and aeverthing we nab make it just work how kh games should"
- **U157** (Dec 27 ~13:00): asked "Can I run games on this PC again, one at a time?" (yes, run tests / no, code only) he answered "both": code AND tests, one game at a time, stop at a new crash.
- **U160** (2026-12-27 ~13:20): asked "Can I run test games on this PC again?" he answered: "keep doing both but make sure contorller support is in to how prooper kh button mapping works use there own dont guess"

- **U161** (2026-12-27 ~13:54): asked "Start Jak on its own engine next?" he answered: "Yes, keep going"
- **U162** (2026-12-27 ~14:05): "with how decfomip[l;ed and much work done on jak games we no need guess lmao we make asset prop code everthing run inside minecrafty even pyhiscs and lighting everthing so even the mini  games in jak even the rare one can be played each jak game own codfe egine everthin now run in minecraft like every kh game and everthing else"
- **U163** (2026-12-27 ~14:06): "minecraft run the game egine now inst4ead og needing an exe it run and merge into minecraft how we did every kh game lol" = the engine is a library Minecraft loads itself, no exe beside it (kh-minecraft/PLAN-JAK-ENGINE.md)
- **U164** (2026-12-27 ~14:35): "use open goal work to help build uo eachg jak gamne how we been doing" -> each Jak game's engine inside Minecraft is built from OpenGOAL's source (D:\jak-android\src, goal_src jak1, jak2, jak3): Jak 1 in hand, then Jak II, then Jak 3.
- **U165** (~14:37): "allso make a togglew for turning off heartless spawning in everyt world so i can just excplore" -> F8, every world, Jak too; story battles still come.
- **U168 (2026-12-27, after U167):** "make everty mod we also only need one gb of ram vram one cpu core and that might help if not possible make it posisbble no matter how good it looks" -> every mod of ours: its own share at most 1 GB RAM, 1 GB VRAM, one processor core. Measured, not claimed.
- **U167 (~15:09):** "it was you causing the crash lol"; then "both" to "Can I run test games on this PC again?" -> one test at a time, nothing beside it, stop at the next blue screen.
- **U166** (~14:40): "also make sure xbox contorller work to how they maopp each kh game and edge every world and texture seem fuzy and grass is messed up in jak thing seem like htey missiny in jak havent seen jak 2 or 3 same way" -> (a) Xbox pad by each KH game's own mapping; (b) edges and textures fuzzy everywhere: find the cause; (c) Jak's grass and missing things: own engine; (d) Jak II and 3 the same way.

- **U167 (2026-12-27 ~15:35): "make everty mod we also only need one gb of ram vram one cpu core and that might help if not possible make it posisbble"** -> every mod of ours: 1 GB RAM, 1 GB VRAM, one core for its own work; measured with against without; kh-minecraft first (`kh-minecraft\PLAN-LIGHT-LOAD.md`), then the others he plays.

## Orders of 2026-12-27, afternoon (verbatim)
- **U168:** "make everty mod we also only need one gb of ram vram one cpu core and that might help if not possible make it posisbble no matter how good it looks" (Jak still over: about 2.6 GB and 1.2 cores above plain Minecraft)
- **U169:** "and things refus make it possiablke make middleman new tools antrthing we need to make preftect"
- **U170:** "when in minecrafft what evcer world kh2 people npc are holding thing in place they shouldnt and stuff still look fuzxzy"
- **U171:** "keep workiong overnight it your test"
- **U172:** "i still seeing missing floor and odd textures issuse in those thoughg" (people's patches DONE and installed; floors open)
- **U173:** "they atent all;ways hoplding a stutlle bat or ice cream" (DONE, installed)
- **U174:** "install what is done for now about at my usage limit" (DONE 16:07)
- **U175:** "small bug when using /kh story it take a good momenent black screen and when game start some people just dont show up and cant swtich to steve or other hero i cant find the button for it lol and cutscenes kinda work kinda dont in /kh story command fix that one atleast" (DONE 16:35)
- **U176:** "and some map i keep hiiting invisbale wall make it hard to move when outside the kh sotry slash command" (DONE 16:35)
- **U177** (2026-12-29 ~17:10, KH Minecraft mod): "keep working on the minecraft kh mod for now it still; buggy in the map room doestn make sense when using it minecraft it change despening where i go and cofnusing to nagviate"
- **U178** (~17:20): "not nero minecraft kh mod from our decomip code that we made that isnt being uploaded and staying prviate when doing so when i go to a jak world they seem to wbe wrold in world in world world lol that not what i ment when making that map room i meant addon to dont make it confuding to travel"
- **U179** (~17:25): "use the game own map room menu code from kh2 like we been doing just change it setup so it make more sense"
- **U180** (~17:30): "it should have i own nomral layout like the the way been doing but one icon for each world not stacked inside each ohter lol"
  Read as (U177-U180): ONE map room. KH2's own layout, menu and code stay; the other games' worlds are ADD-ONS on the same map, one icon each on a spot of its own, nothing stacked, no map inside a map (the per-game maps and the Crossroads of U155 are what confused him).
- **U181** (2026-12-29 ~17:35): "they all exist in one space and add a mmenu to help travel one each and make each game is beatable reapstective of each game we decompiled and some place and loading all tedture or or clossion or eeven lighting"
  Read as: (a) every world in the one map space; (b) a menu on the map that helps travel to each world; (c) each game beatable, by its own decompiled rules; (d) some places do not load all their textures, their collision or their lighting: find and mend. Order: a, b (map room), then d measured over every room, then c.
- **U182** (2026-12-29 ~17:30): "ake each game is beatable reapstective of each game we decompiled and some place and loading all tedture or or clossion or eeven lighting the we put into minecraft make them all make sure tehyt all beatable and 10% collectable make i can do everthting"
  Read as: every game we put into Minecraft beatable by its own rules AND 100 % collectable ("10%" read as 100 %: "make i can do everthting"); every place loads all its textures, its collision and its lighting.
- **U183** (2026-12-29 ~17:40): "keep going wokring to make sure each games useable beatable fully all cutsceen story everthing sense we have are own decomp that off my bought games and private and never uploading and only work for my pc keep making it fully playtable how we have been"
- **U184** (2026-12-29 ~17:50): "and make sure kh2 annd get add the same way we been doing  i think we all readt revesresed engeire and decomipled wtih are own tools and found it uncrpyted yes so let keep doing the same thing make sure kh2 is on the map we have that but i dont see there and kh3 we allready got lighng working in some kh3 maps in minecraft but ehy hard to get to and map sure no zone overlap in the map desgins"
- **U185** (2026-12-29 ~18:00): "and make tthe mock account for each gaem we do this for the map room" then "all games should be fully playable as it is when swiching to /jh story should be beatable like we put ffx in mineccraft and cuiase we runing are own decompiledf code into minecraft it should be do able like as good as mario 64 was for each game fully playtable and beatable swtich to the heor of that game then to minecraft and stuff like that"
  Read as: the map-room mock-up shows every game it holds; and `/kh story` must work for EVERY game (not KH2 alone): the game's own story start to end, as its own hero, with switching to Steve and back, as good as Mario 64 is.
- **U186** (2026-12-29 ~18:00): "keep going tell beatabl and able to collect evethinmg and use a difreent /kh story for each game and make sure there cutscrene are proper there own game kh2 seem like it playing difrrent game lol"
- **U187** (2026-12-29 ~18:10): "keep working over night no stop tewll 100% done"
- **U188** (2026-12-29 ~19:10): "build and atuo completer and stuff like to finish missons i the game as it games and 100% finishabel it a cactrory ing 100% collectable finishable fdor each game remeeber if it does not exist we buiild if not possible we  make itr possible and if we hit limit we ask why and work around it"
  Read as: build an auto-completer (a player that finishes every mission the way the game is played) for each game, proving a 100 % category: every mission finishable, everything collectable. What does not exist we build; what is not possible we make possible; at a limit, ask why and work round it.
- **U189** (2026-12-29 ~19:25): "keep going all night and rememebr the gane should work exstacly like the desktop game if self if yoyu have tyoy xcaan play it and learn from and fix are in miencraft version for with are deocmipled private files all that stuff toolls anyhting" (memory: kh-desktop-game-is-the-reference)
- **U190** (2026-12-29 ~19:30): "keep going all night and build a auto complet 100% finiable collectable for each game outside minecraft and count where teh cutscene every thing we might need private stays off line my only private mod i plan to take 20 plus years on lol"
  Read as (mine, to be checked with him): for each game, OUTSIDE Minecraft, a complete 100 % ledger counted from the game's own files: every mission, every cutscene and where it plays, every chest and collectable; and an auto-completer that works through it. Private, offline.
- **U191** (2026-12-29 night): "sense we have tool now to decimmiple revese engeir evething we out of uncrptyed games that i own and keeping we dont even have to guess on what files to grab or anything like it should as it is does by it sefl outside minecraft as it does as it woudl inside minecraft if minecraft that make fully beatable use subagents to play the other game to help use understand well you test with minecraft bujt dont let them burn threw usagfe lol kh1 2 3 all  1.8 2.8 all games"
- **U192** (2026-12-29 night): "keep going all night fix the mountain summit mission every part of the game"
- **U193** (2026-12-29 night): "keep going all night also small sora still glitchy in his gamplay and game isnt seem like it all there even dyingf is there no music but mutedd i get but make sure everthiny there ven the lighting seems and burly edges and missing dooms" (read as: Sora's play still has small glitches; the game does not feel all there, dying included; no music (tests are muted, his play is not: check music really plays for him); lighting seams, blurry edges, missing doors. "small sora" may also mean a small-looking Sora: to look at by picture.)
- **U194** (2026-12-29 night): "keep going all night stop making the same mistakes" (mine this night: three guessed fixes for the doubled friends before measuring; from now: measure first, one fix, proof, write why)
- **U195** (2026-12-29 night): "keep going all night fix the music and stuff supposed to break in that missobn rock and stuff stil arent doing waht they in it own gasme"
- **U196** (2026-12-29 night): "copy every tjimg all code never guess it should just work we decompiled ikt iot be like that it self is running in minecraft like how we do ffx"
- **U197** (2026-12-29 night): "keep going all night do that for 1.8 2.8  and 3 and open goal games" (that = U196: the game's own code and scripts running as themselves in Minecraft, as FFX does; for the 1.5+2.5 collection (he writes 1.8), 2.8, KH3 and the OpenGOAL games)
- **U198** (2026-12-29 night): "keep going all night build the script runner and build mod tool anything for minecraft so they talk prefectly build miiddleman ware anyhitn gnew pipelines tools what ever wee need choose the best best path"
- **U199** (2026-12-29 night): "let rework every game egine they in a pack kinda lunchaer exist all to gether and choose witch one to playt 1.8 2.8 amd 3 tjat why i say it like thjat mod the game it self or make there egnine talk to minecraft inside minecraft better minecraft command shouldnt need to run anyhitng for it use it own einge in minecraft"
- **U200** (2026-12-29 night): "how are still on the same mission" and then: "yeah minecraft is hosting the games code is the ideas headless but stilll with are custom map room addon tro the game well in minecraft other wise it should run like it normal would each game outside miencraft 1.8 2.8 3 all in minecraft how is now but thre real thing so the way it merg mminecraft host run game aseet story everfile in own egine code like addon but render like we do every game lol and swtich playable and minecraft in that world or game when ever how it s  now"
  - Read as: Minecraft is the host; each game's real code runs headless (no window of its own) with its own assets, story and files; Minecraft draws it the way we draw every game; our map room stays as the add-on that joins them; switching between the game's hero and Minecraft stays as it is now. Packs: 1.5+2.5, 2.8, 3.
- **U201** (2026-12-29 night): "kinda like chaning a game but inside  minecraft or changning a disc but keepo all creative we made they need to be redone allso into  somthing more undstandable and some just npc t pose in the creative and when in minecraft from the kh asset npc each gaem everything need a rework and redo mock up to merge them"
  - Read as: picking a game = changing the disc, inside Minecraft. Keep every creative tab we made, but redo them into something understandable; some NPCs only T-pose (in creative and when placed in Minecraft): fix; every game's things reworked; a new mockup that merges it all.
- **U202** (2026-12-29 night): "keep going all night into the morign untal all done fallow no error no mistake account for everyhing if ndoesnt exist make if not possible make it"

- **U203** (2026-12-30) "round 2 is o fine  aand that acutlly neat i dea make a disc switcher in the mod like i meant like how we merge suoce code into the actully game it self like we did other games and made the game run it lol bgut thatr a sokid idea" (read as: mockup round two approved; BUILD the disc switcher; what he first meant, the games' own code merged into and run by Minecraft itself, stays the goal too: both)
