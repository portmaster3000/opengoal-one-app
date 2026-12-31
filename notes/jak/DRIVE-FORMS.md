# Sora's Drive Forms in Jak: the plan (2026-12-25). Mockup: E:\kh2-work\forms-mock.png (sent to him)

RULE: only KH2's own code and data. What is ours is marked OURS.

## What KH2 has (looked up)
| Form | number | file `obj/P_EX100_…` | movements | swing table (`ptya` set) | cost, bars (`cmd` byte 28) | command row | abilities (`plrp` who) |
|---|---|---|---|---|---|---|---|
| Valor | 1 | BTLF | 37 (B…) | 2, 15 rows | 3 | 6 | 129 |
| Wisdom | 2 | MAGF | 45 (C…) | 3, 5 rows | 3 | 7 | 130 |
| Limit | 3 | KH1F | 62 (A…, K…) | 4, 16 rows | 4 | 673/674 | 131 |
| Master | 4 | TRIF | 52 (D…) | 5, 12 rows | 4 | 11 | 132 |
| Final | 5 | ULTF | 50 (E…) | 6, 13 rows | 5 | 12 | 133 |
| Antiform | 6 | HTLF | 33 (F…) | 7, 15 rows | 9 (never chosen) | 13 | 134 |

- HTLF is ANTIFORM, not Limit Form (seen by picture: black body, yellow eyes, no Keyblade).
- All forms have the SAME skeleton and the same drawn body as P_EX100 (md5 of the model equal for five); only the pictures differ. So a form = other pictures + its own movements.
- Hands: 03system `sklt` row 1: weapon bone right 178, left 86. Two Keyblades: Valor, Master, Final.
- Movement numbers: `pref-plyr.bin` index = form + 1 (speeds, jump, turn). Swing table: `swinggen2.py` for set form+1.
- Level steps: 00battle `fmlv`: Valor 80 160 280 448 560 672, Wisdom 12 24 48 76 133 157, Limit 3 6 12 19 23 27, Master 40 80 140 224 448 668, Final 12 24 48 76 133 157; the ability learned stands in the row's bytes 2-3.
- THE CHANGE, 0x14040d000 (task) after 0x14040caa0 (start): a new colour over the picture (0x30,0x30,0x30, alpha 0x80) in 12 frames; 30 frames wait; the form's file is awaited; wait until Sora's movement allows it;
  2 frames; colour away in 15, the rest in 20; the form's own Sora is made at the same place (0x140405030, place and turn copied), partners taken (bits 0/1 at +0x10), then movement 53 (A121, slot 215, 6 frames) with 6 and 0 in 8 frames after it
  (0x1404056fd..0x1404057a6). Its start state is +0xe10 = 1, 2 or 3. Going back: 0x14040ce66 with form 0, movement 52 (0x1c0… 0x14040cec6 `movl $0x34`).

## How it is built here
1. `pack.py` for a form: one art group a form (`sora-valor` …) with ONLY its own movements, on Sora's own joint list (101 joints), and a drawn model with its pictures and, for three, a second Keyblade on bone 86 (left weapon joint: must be ADDED to Sora's kept joints first).
2. `sora-play` asks one table: form, move number -> art group and place; what a form has not, KH2 does not do either (no Guard in Valor …): the button does nothing, as there.
3. Speeds, swings, blows, trails, sounds from the same generators with the form's number.
4. Drive list in the command menu (KH2's own window), greyed when the gauge is too low or the partner is away; the gauge counts down as KH2's; form gauge in the drive window.
5. Partners go into Sora (Goofy for Valor, Donald for Wisdom, both for Master and Final, none for Limit) and come back after. His word: forms must work without partners too -> OURS: if they rest, the form still works.
6. Antiform by KH2's own chance.
7. Saved beside Jak's save: which forms, their levels and points.

## What can go wrong, and the answer
- Memory: every form's movements in Jak's common heap. Measure free heap first; if short, raise OASIS_MORE_HEAP again (the gap below the debug heap) before adding a form.
- Change in the air, in water, on a ride, in a cutscene, at a warp gate, at death: only from states where KH2 allows it; death, cutscene and riding end the form.
- Jak's own powers (eco) at the same time; menu "Play as Jak" during a form: form ends first.
- Drawn and moved skeleton must stay equal: `skelcheck.py` for each form.

## Order: Valor whole and filmed, then Wisdom, Master, Final, Limit, Antiform.

## Not found yet
- Which Keyblade each form holds at first (record at save +0xe04, 0x38 bytes a form, first u16; no room script sets it). Until found: the Keyblade Sora holds, in both hands (OURS).
- The change's light effect and sound; how fast the form gauge empties; Antiform's chance.

## Looked up after the plan
- Time in a form: sheet +0x1b4 (left) and +0x1b8 (all) = bars * 600 sixtieths (sstm +0x68), bars = form level byte + 3 (0x1403c183a), so 30 s at the first level. At 0 the script goes back to form 0 with 0x14040ce60 (0x140405371), only from a movement that allows it (0x1403a9ea0). Antiform: bars = sstm +0x8c (5) - 2 + 3, and giving time to it is turned round (0x1403c0b91).
- Start-up blow of memory: ask `kh-foe` only about a monster that is near (see party.tpl).

## Wisdom and Limit (2026-12-25)
- Limit's swing set in ptya is **66** (not 4). Wisdom's is 3.
- Wisdom's shots (script 'wisd' of P_EX100_MAGF): one for each light 25 to 43; attack 859, 20 % of Magic, 25 % for lights 27 32 35 43, 100 % and a throw for 40; 20 a step + 2 up to 80, homing 1.8 degrees a step until within 100, 24 steps, then out in 8. Code: `kh-wisd-*` in sora.gc, light places 64 to 71.
- Not built: Wisdom's Quick Run speed (movements 203, 204 hold no travel; the number is in kh2.exe), Limit's own Limits (242 to 246).
- A new Sora starts with a full drive gauge (OURS), so all forms can be tried.
- Quick Run, read 2026-12-25: 0x1403a96c0 (start on the button) and 0x1403a9830; fmab levels 1 to 4: start speed 30 34 38 38 (+0x10), slowed by .94 .95 .96 .98 (+0x14) down to 14 18 40 40 (+0x0c), third number .93 (+0x18), untouchable 0 8 12 16 steps (+0x1c), movement 203. Open: what +0x18 (.93, put in +0x110 of the actor, read at 0x1403d6da2) does, and when 204 (A151) begins.
