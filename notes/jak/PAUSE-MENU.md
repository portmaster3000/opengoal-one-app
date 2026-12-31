# Sora's own pause menu in Jak (KH2's real one)

Rule: nothing redesigned. Every panel, word and place comes from KH2's files or program. Started 2026-12-25.

## Files
- `menu/us/camp.2ld`: one picture 256x256 (32 bits; HD ones are `camp_2ld0..3.png` in the program's list) + LAYD: 13 rows, 6 groups, 2 SEQD sheets (7 and 360 animations). Reader: `E:\kh2-work\camp.py`; the frame drawn: `camp-all.png` (group 0 and 1 = opening / open frame with MENU, group 2 = closing); all 360 pieces small, 15 a row: `campsets-0.png` (0-179), `campsets-1.png` (180-359).
- Sheets loaded by table 0x140742c80: pause, save, camp, jmemo, itemshop, gm_ps (.2ld).

## Program (kh2.exe base 0x140000000)
- Main page rows, 0x1405badb0, 8 rows of 36 bytes: animations (133 in, 135 out, 134 still), the same picked (133, 135, 132), flag, name, help line, conditions: **Items 0x44b, Abilities 0x44d, Customize 0x451, Party 0x44e, Status 0x44f, Journal 0x450, (Roxas' Journal), Config**. Words are 0x8000 + message number.
- Row step 26 (last number of the animation's set, 0x140192e00); words centred at the piece's place + 100 (0x140192e40, drawn at 0x14016aeb0).
- Equip rows (Weapons, Valor, Master, Final, Armor, Accessories, Items): words at 0x1405bc12c; the Equip page 0x1403571a0-0x140358c00 and 0x140356540+. That is where a Keyblade is chosen for plain Sora, Valor, Master and Final.
- Status: forms list at 0x1405bc0f0 (Valor, Wisdom, Limit, Master, Final).
- Page number: 0x1402f5f30 (1-4 Items, 5-6 Equip, 15-19 Customize). Row list object 0x140beecd8, window 0x140beed40, picked party member list 0x140beec28. New row 0x1402f8e20, animation change 0x140300c50.
- Panels in and out: 0x140304d70(n) gives the animation from 0x1405bad00.

## To find still
Which windows stand on the main page beside the rows (party with faces, HP, MP, level; MUNNY and TIME boxes are pieces 107-108 and 113-114), sounds, the item list page.

## The main page (0x1403068e0 on; party cards 0x140306400), read 2026-12-25
- Rows from the table, each asked if it may show; the hand starts on the last row used; a mark (piece 49 or 50) stands at the words' place when there is something new.
- **The party stands there as live 3D models, not portraits**: up to 3 at once, a card 98 wide each (widget at 0x140beec28 list, 0x1402ff770 the camera: 40 degrees, picture 512 x 256, height x .8667, width x .8). Place on screen: card x 47 (0x1e+0x11), 145 (0x91), 243 (0xf3), less a part of 98 when there are fewer than three. Turned by 0x1402ffa50, colour 0x60 of 128 (dim) with full alpha 0x60; a fallen or absent one is left out (0x1402fc920). A fourth member waits behind (loop index 3, piece 125).
- They stand in their own waiting movement and now and then play another (0x1402ff6b0: a random wait of (10 + random 0-19) x 60 steps).
- Pieces: 46 then 47 (window), 116, 125, sets 0x7532, 0x7533, 0x7538 are draw orders.
- The rows' extra lists at 0x140beece0 and 0x140beece8 are the other pages' lists, moved 16/32 on opening.

## Where everything stands (solved 2026-12-25 09:40; picture `pictures/kh2-real-pause-menu.png`, drawn by `E:\kh2-work\camppage.py`)
- Wide screen: the picture is 682.67 x 416 and x runs from -85.33 (every x + 85.33).
- Words stand at the piece's MOVING POINT (SEQD part with flag 2, `hud.pos0`), left, size 15, colour e5e5e5; the set's mark (100,0) is only for the "new" icon. Align (+0x214): 0 left, 1 right, 2 middle, 3 middle both, 4 middle and bottom, 5 bottom.
- Row i: piece 134 (picked 132) at (0, 26 i).
- Plates: piece 102's moving point (547,298); member i of n at 547 - 96 x (n-1-i). Piece 93 there, the name in the middle of its moving point (0,-33). Piece 90's point (-43,22) on top of that = where LV, HP, MP start, 15 apart, size 12; numbers end 86 further right. Bar pieces: 95 (empty) and 98 HP / 99 MP. LV HP MP words 0x39fc-0x39fe.
- Digits: orange 51-60 (munny), blue 61-70 (time), 71 the colon, 16 apart, the last at x 90.
- MY ESTIMATE in the picture: the size and height of the three models, the help line's place, the full HP/MP text form.

## The pages' own tables (read 2026-12-26 22:20, kh2.exe 0x1405bbe60-0x1405bc460)
Every window has three pieces in sheet `camp`: coming in, going out, standing. The pieces lie at their real places in the sheet, nothing to place by hand.
- Panels 0x1405bad00 (in, out, still, more): (123 119 124) (121 120 118) (0 2 1) (117 119 118) (107 109 108) (113 115 114) (75 77 76) (27 29 28) (46 48 47) (6 8 7) (9 11 10) (3 5 4) (36 32 33 34).
- Equip, 0x1405bc12c: left windows weapons / armor / accessories / items: 171-173, 153-155, 180-182; their frames 216 226 179 161 188; right windows 213-215, 223-225, 176-178, 158-160, 185-187 (the picked slot's list); their frames 211 221 175 157 184, 210 220 174 156 183, 212 222.
- Status, from 0x1405bbf00: rows (word, help line, kind): LV, Experience, Next LV, HP, MP, AP, Drive Gauge, Bonus LV, form levels, Strength, Magic, Defense, resistances Fire/Blizzard/Thunder/Dark. Kind 0 plain, 1 has/most, 2 number, 3 percent, 4 a level of a form/summon. Own lists for a form (Form LV, Experience, Next LV, gauge), for summons (Summon LV, Experience, Next LV, Summon Gauge; Stitch, Genie, Peter Pan, Chicken Little).
- Customize: windows 198-200, 189-191, 180-182, 162-164, 153-155; frames 206 197 188 170 161; party tactics (Technic, Target, Huddle, Party, Sora, Relentless Attack; Free, WellBalanced, Rare, Often, Last hope!); AutoReload, MP Charge, Battle Style, Abilities.
- Abilities: Action / Growth / Support / Weapons, frames 161 179 188 216.
- Config, 0x1405bc340 (choices, name, words, help lines): Field Camera Auto/Manual; Camera Up/Down Original/Reverse; Camera Left/Right Original/Reverse; Summon Effects Auto/Full/None; Navigational Map ON/OFF; Vibration ON/OFF; Command Menu (KH / KH II look); Game Mode Beginner/Standard/Proud/Critical (shown, not changeable).
- Items: "Use", "Throw away"; pieces 150 151 139 137 143.

## Items, abilities, start (03system.bin `item`, 00battle.bin `plrp`; read 2026-12-26 22:10; `E:\kh2-work\khmenu.py` -> `D:\oasis-kh\kh2\menu.json`)
- item, 24 bytes: id, type, flags, own number, (skip), stats row, name, help, buy, sell, command, slot, picture, icons. Then 16 bytes a stats row: ability, strength, magic, defense, AP, (skip), fire/ice/thunder/dark taken in %. Weapons name their row; armour and accessories use their own number as the row (Elven Bandanna 0 = defense 1; Ability Ring 48 = AP 1). Kingdom Key: 3 strength, 1 magic, ability 542 Damage Control; Oathkeeper 3/3.
- An ability's "row" is no row: high byte AP, low byte 0 support, 2 action, 3 growth.
- plrp: Sora starts with 20 HP, 100 MP, 2 AP, 1 armour, 1 accessory, 3 items (Donald 18 HP, 1/2/2; Goofy 28 HP, 2/1/3).
- Which windows: first page of places 227 (rows 265 266 252 248 262 for weapon, form weapon, armour, accessory, item; labels 283 284 278 276 280; hand 249); a list 207/217/171/153/180 with title 216/226/179/161/188, rows 211 221 175 157 184, picked 210 220 174 156 183, window beside 213 223 176 158 185. AP box 272-274, its bar 271.
## The Journal (menu/us/jiminy.bar, texts msg/us/jm.bar, art menu/us/jmemo.2ld sheet 6)
- Parts: worl 17 (16 bytes: id, name, flag, later name, its flag), stor 280 (12: world, goal, goal long, what happened, flag), albu 100, char 338 (36: group, world number, kind, order, name, text, -, OBJECT ID of the model shown, movement 133, place, two sizes), anse 13 (item, title, text), limi 21, mini 40, ques 118, puzz 6, diag 199 (who knows whom, not read). Flag = world number * 1024 + flag, the same flags the story's steps raise: all worlds, all album lines and 267 of 280 story pages find their step.
- Text codes: 02 new line, 07 colour + 4, 09 button + 1, 0b width + 1, ec/ee ', ed ", 66 -, 68 bullet, 74-7d I-X, 84 XI, 85 XII, 7e XIII.
- Not read: which flag shows a person (ours: with his world), where the Journal's own parts stand on its pages (ours: list left, text right).
