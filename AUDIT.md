# Enemy visual audit — which sprites need a rework

## STATUS — reworked

Done (sprites in `Sprites.kt`, shapes 7-15; enemy defs in `Defs.kt`):

- Medic -> shape 7 (teal head, white torso, red cross, 2 frames)
- Warded -> shape 8 (heater shield with eye, blinks, 2 frames)
- Hexer -> shape 9 (hooded caster with staff, 2 frames)
- Drake -> shape 10 (wyvern: wide wings, horns, tail, 2 frames)
- Storm -> shape 11 (thundercloud with lightning bolt, 2 frames)
- Wisp -> shape 12 (teardrop flame, flickering tip, 2 frames)
- Splitter -> shape 13 (cracked brood pod with something peeking out, so
  dying into Swarmling bugs makes sense; Swarmling untouched because
  Slime King / The Depth / Voidborn / Ember Queen also summon it)
- Juggernaut -> shape 14 (horned helm, spiked pauldrons, chest core, 2 frames)
- Crusher -> shape 15 (tusked jaw, big fists, 2 frames)
- Scuttler / Plated Beetle / Swarmling -> shapes 23/24/25, no longer one bug body:
  orange spider-crab, domed grey armoured beetle with a seam, and a small
  winged pink gnat (2 frames each)
- Towers (Sprites.kt `TOP`): Archer, Cannon, Sniper, Gatling, Mortar, Laser, Railgun,
  Glue, Flak and Sentry redrawn so each silhouette reads as its role (bow + arrow,
  angled cannon on wheels, long scoped rifle, twin-barrel gun, lobbing tube,
  lens emitter, coil rails, glue bottle, angled twin AA barrels, popgun dome).
  Frost, Tesla, Venom, Flamer, Pulsar and Mint were already clear and are unchanged.
- Projectile / debuff FX (GameView.kt, small hooks in Game.kt):
  - arrows with head + fletching, smoky cannon ball, spinning ice shard, tracer
    rounds (Gatling), pellets (Sentry, red when piercing), dripping poison and
    glue globs (Glue previously fell back to a white dot), finned Flak shell with
    flickering exhaust, Mortar shell with red band + lit fuse
  - beams now draw glow + coloured body + white core, with impact/muzzle flare
  - debuffs stack as overlays instead of one sprite tint: ice crystals (slow),
    goo puddle + strings when rooted (glue), rising bubbles (poison), flame
    tongues + embers (burn), energy bubble (shield)
  - muzzle sparks on every shot and impact sparks in the tower colour on hit
- Bosses: all 7 now have their own 2-frame body (shapes 16-22: crowned slime, lava
  rock titan, ice lord, flame queen, one-eyed abyss with tentacles, ember-cracked
  stone colossus, void mask). Identity swapped so kit matches world. L20 Scorched Dunes is now
  **Magma Titan**, L30 Frozen Tundra is now **Frost Lord**; each slot keeps
  its old HP/speed/armor/reward so the difficulty curve is unchanged (only
  name, colour and flags moved). L40 Magma Core boss re-themed from Plague
  Queen to **Ember Queen** (amber body, same heal+summon kit).
- `GameView` now asks `Sprites.animated(shape)` instead of hard-coding
  shapes 0/1/3, so any multi-frame shape animates.

- Tower attack animation: every tower has 4 frames (idle, idle flicker, attack, follow-through)
  on a 16x16 grid so muzzle flashes fit. `Tower.atk` (set on every shot, runs 1 -> 0 in ~0.22s) picks the
  frame in `GameView.towerFrame`; a muzzle flare is drawn at `Sprites.muzzleX/Y`. Mint has no attack
  (idle shimmer only).
- Maps: `MapArt.kt` replaces `GameView.buildMap`. 16 layouts in `Levels.template` (8 new), boss levels
  always get a long single lane, obstacles are placed in small groves away from the road.

- Animation pass 2 (follow-up audit items):
  - Frame system now supports N frames per shape: `Sprites.frameCount(shape)`, enemy cache key `type*8+f`,
    GameView cycles `% frameCount` (was hard-coded to 2 frames).
  - Hexer (shape 9): 4 frames - staff sweeps upright -> forward -> thrust -> back (orb moves ~3 cells, colour cycles
    cyan/yellow/white), hem sways, floating sparks.
  - Ashen Colossus (shape 21): 4 frames - idle, arms raised overhead, slam (body drops a row, wide stance, debris,
    white-hot core), recovery with ember glow.
  - Berserker (shape 4, was a single static SKULL): 4 frames - flame crown flickers, jaw chomps open/closed,
    eyes flare white at the roar.
  - Wisp (shape 12): 4 frames - flame tip leans left/right, tail curls both ways, blink frame.
  - Sprite-based projectiles (`Sprites.proj`): mortar shell (flickering fuse), toxic glob and glue glob
    (3-frame wobble, same art tinted per tower). Trails/drips stay procedural.
  - HUD: heart beats (faster + bigger at <=5 lives), coin spins; tower palette icons and the wave-preview enemy
    icons animate (idle flicker / walk cycle).
  - Still not compiled here - build on CI/device before shipping.

Still to do: re-render the wiki sprites (wiki README), and a playtest on
device — the project was not compiled in this environment.

---

All 23 enemies share 7 base silhouettes (`Sprites.kt`: 0 SLIME, 1 BUG, 2 GOLEM,
3 BAT, 4 SKULL, 5 ORB, 6 BOSS) with only palette swaps. Mechanics/stats are
fine — this list is about sprites not matching identity, world, or kit.
Wiki mirrors the game, so re-render sprites after rework (see wiki README).

## HIGH — boss does not belong to its world

Boss for a level is `ENEMIES[12 + level/10 - 1]`.

- **Frost Lord** (boss of L20 **Scorched Dunes**) — ice kit
  (SHIELD + FROST_IMM) and ice-blue boss body in a desert world. Either move
  it to Frozen Tundra (swap with Magma Titan) or re-theme to sand/storm.
- **Magma Titan** (boss of L30 **Frozen Tundra**) — fire kit
  (ENRAGE + BURN_IMM) and magma-orange body in an ice world. Swap with
  Frost Lord, or re-theme to glacier/frost giant.
- **Plague Queen** (boss of L40 **Magma Core**) — nature/poison kit
  (HEAL + SUMMON + POISON_IMM) and toxic-green body in a lava world.
  Re-theme to broodmother of embers, or move her kit to a green world.

## HIGH — regulars with wrong/conflicting identity

- **Medic** (shape 5 ORB, teal) — looks exactly like a wisp; nothing says
  "healer". Most important regular to redo: players must spot the healer
  instantly (cross/satchel/pulse-ring visual).
- **Splitter** (shape 0 SLIME, magenta) — a slime that dies into 2
  **Swarmlings** (shape 1 BUG). Slime chunks becoming bugs breaks visual
  logic. Give it its own body or matching mini-slime children.
- **Warded** (shape 5 ORB, blue, SHIELD) — same silhouette as Medic; its
  shield (80% max HP) is only visible on the HP bar, not the sprite.
- **Hexer** (shape 4 SKULL, purple, HEAL, Ashen Wastes) — same skull as
  Berserker; a skull face on a support unit reads wrong.
- **Drake** (shape 3 BAT, orange, flying) — a "drake" using the small-bat
  sprite. Needs a wyvern read: bigger wings, tail, horns.
- **Storm** (shape 3 BAT, blue, flying SHIELD, Void Rift L64) — third bat
  reuse for a late-game elite flyer. Needs its own silhouette.
- **Wisp** (shape 5 ORB, pale, flying) — fine as a wisp, but it is the
  third ORB reuse (Medic, Warded). Give it a ghost-tail/flame outline.

## MEDIUM — same family, acceptable but flat

- **Brute / Juggernaut / Crusher** (shape 2 GOLEM, blue/red/brown) —
  palette swaps of one golem. Fine as one family, but the two elites
  (Juggernaut L30, Crusher L55+) deserve distinct features (jaw/plates).

## OK as-is

Slime King, The Depth, Ashen Colossus, Voidborn, Slime, Scuttler, Brute,
Bat, Plated Beetle, Swarmling, Berserker, Juggernaut.

## Content pass: levels 71-100 (worlds 8-10)

- MAX_LEVEL 70 -> 100; `BOSS_IDX`, `eliteFor()`, `MAP_NAMES` (100 names), 3 new themes + map art, 16 new road layouts (`l16`..`l31`).
  Levels 1-70 are byte-for-byte unchanged (verified: map, obstacles and every wave identical to the previous build).
- 12 new regular/elite enemies (shapes 26-37), 3 new bosses (shapes 38-40) with flag-based abilities in `Game.updateEnemies`.
- 6 new towers (ids 16-21) with 4-frame sprites and passives; `Tower.buffDmg/buffRate/jamT/jamImm/drainT`.
- Existing bosses gained passives (regen, hardening, shield pulse, rebirth, drain, last stand, phase).
- Level select is a scrollable list with fling, world tabs and map thumbnails; the tower palette scrolls horizontally.
- Balance notes from a headless sim (all tower types, full upgrades): levels 71-100 all terminate and clear; Gravity pull is capped per enemy (320px) after the sim exposed a softlock, jam gives towers 1.5s immunity after each jam, disruptive enemies cost 1.4x wave budget.
- Not yet play-tested on a device by a human: tune hp/budget numbers of levels 85-100 if they feel too soft or too hard.

## Systems pass: story, onboarding, quests, finishers, death animations

- New files: `Story.kt` (all story text), `Quests.kt` (stats, quests, achievements). `Save.kt` persists `onboarded`, `storySeen` (bit per world), `stat[]` and `qFlags`.
- `Game.kt`: `Corpse` list drives mob death animations (kinds: pop, splat, flier, flip, heavy, ghost); killing a boss (scale >= 7, after any rebirth) raises `World.pendingFin`; `fxOnly()` keeps effects running while the simulation is frozen; stats hooks in kill/build/upgrade/passive/wave-clear; `radioText` on wave 1.
- `GameView.kt`: new screens STORY and QUESTS, tutorial overlay (`tutStep`), finisher cinematic (`Cine`), `drawCorpse`, radio line and achievement banner. World entry goes through `launch(n)` (plays the world intro once); RETRY/RESTART skip story.
- Compiled against android-34 stubs and the world-side logic headless-tested (corpses spawn and expire, boss finisher fires on level 10, quest claim pays once, achievements queue). Not yet run on a device: check the tutorial card positions, cinematic timing and quest list scroll by hand.
