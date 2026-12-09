# JUNSHIN TEST — Tower Defense (Android, Kotlin)

Single-player tower defense by **Rj Villanueva**.

- 100 levels on 100 distinct maps in 10 themed worlds (Meadow, Dunes, Tundra, Magma, The Depth, Ashen Wastes, Void Rift, Crystal Caverns, Tempest Peaks, Eclipse Citadel) drawn from 32 road layouts (serpents, spirals, crossroads, pincer, hourglass, comb, triple lanes, X-stairs, ring road...), each with its own name, dual/triple-lane maps, elite and boss levels; rounded road corners, per-theme ground details, direction chevrons and 2 obstacle props per theme (`MapArt.kt`)
- 22 towers (idle flicker + 2 attack frames and a muzzle flare): Archer, Cannon, Frost, Sniper, Tesla, Gatling, Venom, Flamer, Mortar, Laser, Pulsar, Mint, Railgun, Glue, Flak, Sentry, plus Beacon (buffs nearby towers, reveals stealth), Hex Totem (curses enemies so they take more damage), Gravity Well (drags enemies back), Shredder (strips armor), Reaper (executes weakened enemies for gold) and Chronolith (time-slow field + freeze pulses). 3 upgrade tiers each, target modes, and a choice of 2 permanent passives at max level
- 29 invader types + 10 bosses. Worlds 8-10 add enemies with their own mechanics: Shade (stealth), Phantom (phase shift), Blinker (teleports), Warcaller (speed aura), Aegis (armor aura), Jammer (EMP: jams towers), Purifier (cleanses debuffs), Phoenix (revives once), Leech (drains tower fire rate), Bomber (explodes, jamming towers), Rustback (armor grows), Obsidian Guard (regenerating elite)
- Every boss has passives shown in the wave panel (Slime King regenerates, Magma Titan hardens, Frost Lord pulses shields, Ember Queen is reborn, The Depth drains towers, Ashen Colossus makes a last stand, Voidborn phase-shifts, Shardlord jams towers and calls reinforcements, Tempest Roc flies with a war-cry aura and blinks, Eclipse Sovereign combines rebirth, EMP, phasing and last stand)
- Buffs/debuffs: Beacon buffs, Hex marks (+damage taken), Shredder armor shred, Chronolith slow + freeze, Gravity pull, enemy haste/armor/shield auras, tower jam (with short immunity after) and drain
- Splash screen, main menu, scrollable level select (drag or fling the list, world tabs, map thumbnails, stars), credits (credit shown on splash + menu)
- Sound: impact sounds by target (flesh, armor, shield, ice, goo), death sounds by enemy kind; menu track, plus procedural map music (`MusicGen.kt`): 20 loops per map and 20 boss loops per map, rendered on the device; MUSIC / SOUND FX volumes, screen shake and master sound in SETTINGS (persisted)
- Enemies animate with 2-4 frame cycles; mortar shells and toxic/glue globs are sprites. All pixel art and animation is generated in code (only audio lives in res/raw)
- **Story campaign** (`Story.kt`): ten chapters, one per world. A prologue plays on first launch, every world opens with a short scene (Mira the lantern-spirit, the Warden and the Sovereigns, with portraits and typewriter text), Mira radios a line at the start of levels 1/4/7/10 of each world, and each boss ends its chapter with a sequel-style card (CHAPTER COMPLETE, sigil counter, "NEXT: ..." teaser; Chapter 10 teases *Junshin II*)
- **Boss finisher cinematics**: when a world boss dies the game freezes into a cinematic: letterbox bars, camera push-in, white-hot cracking, a shockwave flash and the boss dissolving into strips, then the dying boss's last words and the chapter card. Tap to speed up, SKIP to leave
- **Mob death animations**: every regular mob now dies on screen: gel squashes into a puddle, fliers spin out of the sky, bugs flip over, heavies shudder and crumble, ghosts rise and fade, the rest pop with a white flash, plus a soul wisp from every kill
- **Onboarding**: interactive 8-step tutorial on level 1 (spotlight + coach cards, waits for you to pick a tower, build, start a wave and select it); replay anytime from HOW TO PLAY on the main menu. Old saves count as onboarded
- **Quests and achievements** (`Quests.kt`): 12 claimable quests and 12 auto-unlocking achievements paying gems, tracked by lifetime stats (kills, towers built, waves, bosses, 3-star levels...). QUESTS screen on the main menu with a red badge for claimable rewards; achievements pop a banner. Old saves are seeded from their progress
- Meta progression: earn gems, unlock towers, buy 14 permanent upgrades incl. Second Wind (cheat death once per level)

## Build
GitHub Actions (`.github/workflows/build.yml`) builds a debug APK on every push; download it from the run's **Artifacts**.

Locally (JDK 17 + Android SDK): `gradle wrapper` once, then `./gradlew assembleDebug`.

## Push
Run `push.bat` (Windows) — force-pushes `main` to `https://github.com/ggghghbdddsvcz-cloud/tdperch.git`.
