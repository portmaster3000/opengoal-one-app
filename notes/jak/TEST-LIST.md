# Jak in Minecraft: things to check (2026-11-21, for the 2-day cool-down)

Everything below is installed in your Minecraft. Write what you see under each one ("works", or what went wrong, a screenshot if you can).
Next session reads this file first.

## Starting
1. **From the remote:** open the Game Remote, press the list title until it says **DECOMPILED GAMES**, pick **Jak and Daxter (OpenGOAL)**,
   press **IMPORT HERE**. Our Jak starts. Load your save in Jak's window. When Jak is in the game, he and Daxter appear beside you and
   Jak's window hides itself.
   - Does Jak start? Does his window hide only after you've loaded your save?
2. **The old way also works:** `/jak out` in Minecraft, then run `jak\tools\play-jak.cmd`.

## Steering (J = Jak, Z = Daxter, only one moves at a time)
3. **J**, then **W A S D**: Jak should go where you're looking in Minecraft. Space jumps, left click punches, right click spins, Shift crouches.
4. **Your Xbox controller:** with Jak's window hidden, does the controller still move Jak? Does the right stick turn the camera?
5. **Camera:** behind and above Jak like his own game's camera; the mouse turns it round him; it should move smoothly with him and swing
   behind him while he runs. Can you tell which way he's going?
6. **J again:** back to Steve (Steve can build while Jak stands still), handy for parkour builds.

## Jak in Minecraft's world
7. **Ground:** he stands on Minecraft blocks, stops at walls, falls into holes and caves.
8. **Your own jumps never hurt him** (double jump, uppercut). **A big drop does** (roughly 13+ blocks; the harder he lands, the more it hurts).
   Water breaks a fall.
9. **Ledges:** KNOWN NOT RIGHT (you, 03:4x: "that wasn't a ledge grab, that was a wall double jump"): his Minecraft body stops at the edge and climbs,
   but his game draws his jump pose, not hanging by his hands. The real ledge grab comes with Minecraft's blocks as his own collision (below).
10. **Water:** he swims (slower, floats, Space swims up). (His swim animation isn't played yet: known.)
11. **Hurt by:** lava, fire, magma, cactus, campfire, berry bushes, monsters (zombies, skeletons...). 3 hits, as in Jak 1; out of hits = back
    where he came out with full health. Is that too easy/too hard?
12. **The void:** falling out of the world brings him back where he came out.

## Jak in a game's world
13. **Mario:** start Mario on the remote (full size, not the table), then bring Jak out next to Mario. Jak should walk on Mario's world, never fall
    through it, however far he goes. Same with Zelda, KH3 or any other game's world.
14. **Ledges in a game's world:** can he catch the edge of a ledge in Mario's castle?

## Daxter (Z)
15. **Z:** Daxter jumps off Jak's shoulder in an arc and lands. W A S D runs him, Space jumps, Ctrl runs faster. Does he look like he's running?
    Does he stand still properly when you stop? (He holds one frame when standing: may look stiff: known.)
16. **Z near Jak:** he hops back on the shoulder.

## Looks
17. Jak and Daxter's feet on the ground, lit like in their game, not floating.
18. **Shadows** under them: you said they don't look good: a screenshot helps.
19. Jak's sound comes from Jak, through Minecraft's volume.

## Game table and other fixes from tonight
20. **Stretched triangles** on the game table (Mario with your shaders on): should be gone.
21. On the table: no health bars, no white spark over the hero.

## Known, not done yet (no need to report)
- Jak's game doesn't play his hang or swim animations yet: next big job (Minecraft's blocks as Jak's own collision in his game, so his game does
  every move itself).
- Jak's world from the remote (his level, like the other games), Jak on the game table, Mario and Jak in each other's worlds, Halo next.

## Your notes
(write here)
