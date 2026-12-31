# The Keyblades in Jak (Sora mod)

Files: `E:\kh2-work\keypack.py` (movements + 27 models), `ed-keys.py` -> `ed-loot.py` -> `ed-keys2.py` -> `ed-keys3.py` make sora.gc. The source that counts is `E:\kh2-work\sora-key3.gc`.

## How KH2 moves them (read from its program, 2026-12-25)
- The weapon is an object of its own (class WEAPON, table 0x1405c9258). Its motion hangs under Sora's as a child (+0xd8 first child, +0xe0 last, +0xe8 next).
- 0x1403c8cd0 starts a motion and then calls itself for every child with THE SAME motion number, blend and start. So the blade always plays the slot he plays, blends as he does, on the same step.
- Each form has its own movements for each hand (W_EX010_BTLF_R/_L Valor, TRIF Master, ULTF Final). Every slot we use exists for both hands with the same length as his (`keycheck.py`).
- Master's left blade and both of Final's float free of the hands: that is KH2's own data, not a fault.

## What was wrong in the forms (he saw it: "the animations dont look right on the keyblades forms")
1. The blade was placed from the hand of the frame before: Jak's `execute-math-engine` goes from the last process to the first, so the blade came before the body. Now the body hangs both blades itself right after its bones (`kh-blades-bind`, postbind-function).
2. The blade jumped to the new movement while his body blended. Now the same blend (`*kh-played*`).
3. Movements were stored 30 a second. Wrong between two poses by up to: blades 179 degrees (Final), his arms 72 (plain Sora), 86 (Final), 128 (Master), 179 (Antiform). Now 60 a second, KH2's own steps, for him, the forms and the blades (`finecheck.py`, `spincheck.py`). Swimming (KH1's) and riding stay 30.
4. Final's jump had its loop mark read in the wrong unit (its file counts 60 a second): the pose froze. Loop marks are now converted by the file's own rate.

## Which one does what
Strength, magic and ability of all 27: `*kh-key-gives*` in sora.gc, from 03system `item`. In Valor, Master and Final both blades count (0x1403c1ed0).
