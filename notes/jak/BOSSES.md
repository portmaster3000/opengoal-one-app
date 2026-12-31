# Sora against Jak's bosses (U64, 2026-12-25)

His words: "he able should be able to be his boss use causples mock up anything if you have to frist".
Rule: plan, mock-up, then build. Jak's own boss code decides the fight (stages, weak moments, power cell); Sora gets into it.

## What is there now (read in the code)
- Sora's swings, shots of magic and lock-on only look for `nav-enemy`. `plant-boss`, `ogreboss`, `robotboss` are not of that type: he cannot see, lock on to or strike them with KH2's own test. The blade's three Jak balls (kh-blade) do touch them, by Jak's rules only.
- `ram-boss` IS a nav-enemy: already works through the ordinary path (to be tested).

| Boss | Jak's life | Weak moment (Jak's code) | Where |
|---|---|---|---|
| Dark Plant | 3 (`health`, plant-boss.gc:1391) | state `plant-boss-vulnerable`, prim 1 (mouth), 2400 ticks, longer after 5, 10, 15 tries | on the ground, in blade reach |
| Klaww | 6 x difficulty hits a round (ogreboss.gc:1198) | `vulnerable` in stage 3 while the great boulder grows | across the lava, up to 100 m: shots only |
| Snow Ram | nav-enemy with a shield | after the shield is gone | on the ground |
| The last robot | `hits-to-go`: 8-prim yellow-gun-hits, then 5 for each colour (robotboss.gc:692, 1059, 1293, 1630) | `hits-to-go` > 0, prim = `vulnerable`, only 'eco-yellow | hangs beyond the edge: shots only |

## The build
1. **Body = capsules on his own bones.** Each boss's own Jak hit balls (`root-prim` children: joint + radius, Jak's numbers) are joined two by two into capsules, so the gaps between balls are closed. They follow the animation because the balls do. Test: blade ball or spell ball against the line between two balls.
2. **Sight:** swings, magic and R1 lock-on also take a boss: its nearest capsule point, not its middle.
3. **Harm:** KH2's own formula (strength, Keyblade, move power). Each of Jak's life steps is one share of a KH2 boss's HP. When a share is gone AND it is Jak's weak moment, Jak's own hit state runs (plant `plant-boss-hit`, Klaww `hit-count`, robot `took-hit` + `hits-to-go`). So all films, stages, the power cell and Jak's difficulty help stay.
4. **Outside the weak moment** the blow is turned away with KH2's guard sound and spark, no harm (OURS: Jak's fight is built on waiting for the opening).
5. **Far bosses:** Jak's yellow eco from the Keyblade's tip works by his own rules already (projectile-yellow, 'eco-yellow). Added: Blizzard's crystals (KH2's own straight shot) count in the weak moment too, so MP is a second way.
6. **On screen:** KH2's enemy gauge (GAUGE_ENEMY) with one bar a life step, red boss colours of the command list, boss tune (built, unproven).
7. HP: rows of KH2's `enmp` for the bosses whose tunes are already used: Klaww and Ram = Lords of Fire and Ice, robot = Xemnas in armour; the plant's row still to choose. Which boss stands for which is OURS.

## What could go wrong
- A share runs out just as the weak moment ends: the share stays at 1 HP until the next opening, never lost.
- Two blows in one frame take two life steps: one step per opening, as Jak's own (he leaves the state).
- Boss asleep or in a film: no target, no gauge. Player dies: Jak resets the fight; our HP follows his `health` / `hits-to-go`, never the other way.
- Donald and Goofy: may strike in the weak moment only; never aggro a boss out of its stage; gone in the ride to Klaww and on the last lift if there is no floor.
- Drive Forms and summons use the same hit test, so they count too. Final blow by a partner still gives the cell.
- Jak (not Sora) must fight exactly as before: every change sits behind `*sora-on*`.
- The same for the other non-nav enemies later (bully, driller, gnawer, puffer, balloon, mother spider, snake, bats).

## Proof wanted
Each boss beaten from its start point with Sora on the PC, then the S8, with real button presses; and once as Jak to show nothing moved.

## Settled while building (2026-12-25 19:40)
- The last robot opens blue (5 hits), green (5), red (5), then the yellow guns: robotboss.gc:1630 1293 1059 692.
- OURS: a life of Jak's = one HP row of KH2 enemy class 3 (100 HP x lvpm's 23 % at level 1 = 23); a closed boss loses nothing; Blizzard aims at a boss out of reach and flies on.
- Mock-up of the gauge: `pictures/mockup-boss-gauge.png` (sent to him 19:39).

## First real fights (PC, 2026-12-25 20:00)
- Dark Plant: capsules struck, KH2 gauge and red menu on screen, boss tune 131 plays, lives go down only in his weak moment. Test: `E:\kh2-work\bosstest.py plant|klaww|robot|off` (TEST, HP held full), `j2w\bossrun.sh`.
- Found and fixed: the table of enemies (16 places) went round over living ones, so after 16 aphids the plant had his HP back (`kh-foe-free` in sora.gc).
- Klaww is fought from the end of the bridge (210, 33.5, -1880), 73 m from him, where Jak has his yellow eco: Sora needs Blizzard or the eco there.

## Beaten as Sora on the PC (2026-12-25; his health held full in the test: this proves the rules, not the difficulty)
- **Klaww**: 18 lives, three rounds of six. After each round run back from the giant boulder; the bridge builds itself for a player with BLUE ECO within 70 m; the next stage begins when he is within 128 m. A crystal takes one life; Sora's recoil stops at an edge (90 units probe).
- **The last robot**: 31 lives (blue 5, green 5, red 5, yellow 16), about four and a half minutes with Blizzard. After every part a dark eco bomb falls: touching it kills. Take the blue eco across the platform and JUMP on the pad: at 100 m up the bomb goes off harmlessly. LEVEL UP and a Serenity Crystal come at the last life. Then white eco falls round the platform: touching one (light-eco.gc:317) ends the robot for good (test robot12).

## The last robot, whole fight and ending (PC robot13 and robot15; S8 build 94, 2026-12-25 night)
- PC: all 31 lives, the white eco and the ending film. The test helper held his health full, shortened rounds and moved him onto the white eco: proves the rules, not the difficulty.
- S8 with build 94: gauge, menus, Blizzard, SHORT CUT panel, film with subtitles; 843 MB; no crash; his save unchanged. Dark Plant with 94 not yet run there.
- At the very end TOUCH the falling white eco, or the film never comes. The launch pad only throws him when he JUMPS while charged with blue eco.
- `kh-film?`: in Jak's own films Jak and Daxter are drawn and Sora and the partners hidden. `kh-edge?`: no recoil or swing step over an edge (OURS).
