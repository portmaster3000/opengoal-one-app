# KH2's treasure chests in Jak: the plan (2026-12-25, 05:55)
Mockup: `E:\kh2-work\chest-small.png`, `chest-big.png` (KH2's own models and movements, drawn by `chestmock.py`).

**From KH2, nothing changed:** models F_EX030 / F_EX040, their three movements (closed 151, open 152, opening 153), Sora's own scene (slot 252: 60 / 180 sixtieths),
the zone (150 units), the turn to the chest (15 degrees a step, steps 0-12), big chest: Sora is put 180 units in front of it. Item given when the opening starts, taken flag per chest, an opened chest stays open. Contents: rows of KH2's `trsr`, names from KH2's own texts, message layout 108.

**OURS (KH2 cannot say it):** where chests stand in Jak's levels; which row each one holds; the button (Jak's circle = talk/use, KH2's triangle is the reaction button and is taken by the menu here); the chest is solid through Jak's own collision.

**What could go wrong, and the answer**
| Trouble | Answer |
|---|---|
| Opened on a ride, in the air, in a fight move, while dying or in a scene | only from standing, walking or running, no ride, no cutscene |
| Jak's button also starts Jak's own thing (talk, pick up) | Jak's own thing goes first; the chest answers only when no such hint is there |
| Struck while he opens it | KH2 marks 43 / 26 of the scene hold him; no damage while it runs, the state always ends (time limit = length of the clip) |
| Chest in a wall, in the air, on a slope, in water | every place is proven by a ground probe and a picture; none on moving ground |
| Level unloads or restarts | the chest belongs to the level process, comes back closed or open from the flag |
| Save | flags and bag live in Sora's own file beside Jak's save, never in Jak's; a file without them reads as "none opened" |
| He turns Sora off | chests go away with him; flags stay |
| Memory and speed | 74 / 88 triangles, one picture of 512x512 each; made only within Jak's draw distance |
| Big chest: Sora jumps 180 units | only when the spot in front is free ground, else he uses the place he stands on |

**Order:** 1 small chest with the opening at one place, picture. 2 item, bag, message. 3 big chest. 4 places in all levels, flags saved, checked place by place.
