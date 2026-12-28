# Boss and mini-boss design

What each boss and mini-boss is about, the rules new ones are designed by, and the designs in
progress. Read this before designing or changing a boss or mini-boss, and update it in the same
session whenever a design decision is made or a boss changes.

The behaviour summaries come from a code read on 2026-12-27. Exact numbers (cooldowns, speeds,
damage) live in the code and change while tuning, so this doc names them only where they explain a
design.

## Design rules

### Bosses

- A boss appears every 2-3 levels (`LevelManager.isNextLevelABossLevel`) and tests the player's
  build. Early bosses are gentle; later bosses ask hard questions such as "did you buy defence, or
  get too greedy with offence?"
- A boss's identity is how it makes the player move, more than which attacks it has. Red Boss and
  Space Station share a kit (a quick filler missile attack, FourDirectionalDrones, a laserbeam
  attack) but feel different, because they move the player differently.
- The ways to make a player move: away from danger, towards a priority target (FourDirectionalDrone,
  cash carrier), or towards a reward (greed). Adds can give both away and towards.
- No boss gives extra rewards such as minerals. The boss is picked at random, so a lucky draw must
  not mean a richer run. Greed exists only in regular levels.
- Players read anything that did not come from their own ship as hostile. Pick-ups other than the
  rotating coins feel unnatural to them.
- Player movement speed is kept nearly constant on purpose: few items raise it and few things lower
  it. Boss attacks can therefore make safe assumptions about how fast the player moves.
- No class is shut out of close-range fighting. Only the Captain, and to a degree the Carrier, have
  long-range attacks; Mutalisk, Firefighter and Carrier are built for close range.
- What a first boss teaches:
  - Defence is a question of when, not if. Skilled players dodge nearly everything, but damage
    eventually lands, and without survival items it chips away or kills. This keeps the shop
    interesting and gives minerals a sink, so pure-offence builds don't snowball.
  - Laserbeams exist, are telegraphed, can be deadly and can block movement.
  - A huge health bar punishes pure AoE builds, so single-target versus AoE becomes a real choice.
  - A boss forces you to move or die, and you can still die by moving wrongly. Before their first
    boss, players have mostly weaved through enemies and taken risks of their own choosing.

### Mini-bosses

- Mini-bosses spawn alongside a continuous stream of regular enemies. A mini-boss is a wildcard that
  complicates the player's playstyle; it should not dictate one.
- Each mini-boss needs its own identity among the mini-bosses.
- Mini-bosses are self-sufficient. They don't buff regular enemies or change their bullets, so
  balance changes stay contained. Enemies that buffed other enemies went unnoticed by players in
  the past, even with visual feedback; players are too busy weighing kills for minerals against
  staying alive.
- No design is built around the player's special attacks. They differ hugely per class and items
  modify them. Special attacks do make "uncrossable" patterns crossable in practice, which is
  fine as long as their cooldowns are managed.
- Bullets must never appear from off-screen without the player being able to see where they come
  from.

### Bosses and mini-bosses together

Bosses and mini-bosses are different categories and may overlap in identity. Overlap can even help,
since a mini-boss can foreshadow a boss's attack pattern.

## Boss selection

`LevelManager.getNextBoss` picks at random among the bosses whose required kill count (the last
argument of the `EnemyEnums` entry, read through `getBossKillCountRequiredBeforeAllowedToSpawn`) is
at most `GameState.getBossesDefeated()`. It never repeats a boss already spawned in the run.

| bosses killed so far | bosses that can appear |
| --- | --- |
| 0 | Red Boss, Space Station |
| 1 | the one of those two not yet seen, Carrier, Striker |
| 2 or more | the above not yet seen, Yellow, Twin, Blue |
| (forced) | Final Boss, through `isSpawnFinalBoss` |

The first-boss pool should hold at least 3 bosses; see the design in progress below.

## Bosses

All bosses except the Twin Boss use the same scheduler: behaviours (`BossActionable`) sorted by
priority, one at a time, the first available one fires, with a 0.5 s gap after each.

The Final Boss is not compared with the others. It stands above the rest and has about three times
as much code.

### Red Boss (first boss)

- **Movement:** very large and very slow, almost impossible to miss.
- **Behaviours:**
  - Spawns shurikens that detonate on impact and slowly fill the board unless destroyed.
  - Spawns FourDirectionalDrones, priority targets that stop the boss from being a bullet sponge.
  - A crossing laserbeam attack, first inwards then outwards, that traps the player and forces
    them onto the boss's wings or into its centre.
  - A quick missile attack with a short cooldown that fills the gaps between the real attacks.
- **What kills players:** FourDirectionalDrones built up en masse, combined with the laserbeam
  attack. Taking damage halts shield regeneration for a few seconds, so drones left alive slowly
  wear the player down.
- **Movement it creates:** the player stays in front of the boss and hunts down drones.

### Space Station (first boss)

- **Movement:** sits in the centre.
- **Behaviours:**
  - The same quick missile attack as the Red Boss, fired from 3 points that match its sprite.
  - Spawns FourDirectionalDrones, fewer than the Red Boss, so they take longer to build up.
  - Spawns Needlers (suicide bombers). They are easy to dodge if the player keeps some distance
    during the spawn animation, but they force movement.
  - A charge that copies the Shuriken mini-boss: it bounces around the screen, spawns enemies when
    it hits the borders, then returns to the centre.
  - A laserbeam attack: it spins rapidly and fires 3 laserbeams in the directions of the quick
    missile attack. Telegraphed, and easy to dodge by staying very close; the beams knock the
    player around, which can be devastating.
- **Movement it creates:** the player circles the station, picking off a drone or shuriken when
  there is room, without room to search and destroy.

### Carrier (from the second boss on)

- **Movement:** hovers in a board block on the centre-right.
- **Behaviours:** spawns a beacon that walks to the player and drags the Scout swarm along; a slow
  tracking laserbeam aimed at the furthest player; Protoss Scouts that orbit the boss and shoot;
  two stationary pulsing drones that fire bullet rings; Protoss Shuttles that fire exploding
  missiles. Below 35% health the beacon returns sooner and the laserbeam lasts longer.
- **Identity:** can your build clear a growing escort fleet and pick the right priority targets
  (the beacon, the drones) before the swarm overwhelms you?

### Striker (from the second boss on)

- **Movement:** moves between board blocks and always faces the player.
- **Behaviours:** calls in Needlers and Seekers at health thresholds (80%, then every 20%); a clone
  attack where 4 invulnerable clones and the real boss fire tracking laserbeams; 4 invulnerable
  corner drones that fire whenever the boss fires; a bombing run that dashes at the furthest
  player, dropping bombs; aimed missile bursts.
- **Identity:** can you handle crossfire from fixed angles while dodging a fast, aggressive duelist
  and adds triggered by its health?

### Yellow Boss (from the third boss on)

- **Movement:** hovers on the right.
- **Behaviours:** a constant stream of orbs from the left edge towards the boss (most slow the
  player; a few heal whatever they touch, the boss included); two wing laserbeams that close like
  scissors while it fires bullet fans; waves of bullet rings; reflecting barriers that send the
  player's shots back.
- **Identity:** can you fight through constant debuffs and screen-filling patterns, with the
  sustain and positioning to cope with your own shots reflected back?

### Twin Boss (from the third boss on)

- **Bodies:** 4 bodies share one health pool and die together; they act in sync.
- **Behaviours:** dashes from the corners to the centre, dropping bombs that burst into bullets; a
  cross formation in the centre firing laserbeams that split apart; horizontal dashes from the
  screen edges, dropping bombs; fast aimed missile volleys from all 4 bodies.
- **Identity:** can you read synchronized, screen-wide formation attacks and find the safe lane,
  while damage spreads over 4 moving targets?

### Blue Boss (from the third boss on)

- **Movement:** warps into the centre and barely moves.
- **Behaviours:** places up to 4 invulnerable factories in the corners, each with orbiting
  defenders that shoot and Needlers launched at the player; laserbeams from every factory that
  sweep across the arena; 6 laserbeams spinning around the boss; slow spiralling bullet rings.
- **Identity:** can you weave through sweeping lasers and bullet rings from many fixed sources while
  chipping away at a slow, stationary core?

### Mechanics already claimed by bosses

Multiple bodies sharing one health pool (Twin), clones and teleports (Striker), invulnerable corner
turrets (Striker, Blue), orbiting escorts (Carrier), adds triggered at health thresholds (Striker),
reflecting walls and debuffs (Yellow), dashes that leave bomb trails (Twin, Striker).

No boss yet asks where the player hits it; every boss is one target that can be hit equally from
every angle.

## Mini-bosses

| mini-boss | movement | what it asks of the player |
| --- | --- | --- |
| Defender | flies to a spot, then stays still | weave through two rotating bullet spirals |
| Laserbeam | flies to a spot, then stays still | keep rotating around four spinning laserbeams |
| Mirage | bounces around | tell the real one from its clones (clones take heavy damage and die with the original) |
| Mothership | drifts between board blocks, no attack of its own | survive a slow, heavy barrage from its drones that closes off areas; the drones are too small to focus, so players go for the mothership |
| Shuriken | bounces around | kill it before its mines fill the screen; it pushes the player away, and moving towards it is the hard part |
| Circular | warps to a spot, never on top of the player | "now this area is off-limits to you for the next X seconds", on repeat |

Defender and Laserbeam share too much identity: both settle into a steady rotating pattern that the
player answers with a loop they can repeat. This is to be addressed later.

### Circular mini-boss

Built on 2026-12-27; tuning continues.

- Warps in (WarpIn animation) at a random spot away from the players and from its last spot.
- Spawns a full ring of bullets around itself. The spacing between bullets is constant, so bigger
  rings have more bullets. The bullets fly straight to its centre at a fixed speed and disappear
  there.
- The next ring spawns only when the previous one is gone, so big rings take longer to close: the
  rhythm breathes with the radius.
- The radius grows each ring (by an amount scaled by `EnemyManager.getEnemyDifficultyModifier`) up
  to a cap, then shrinks. Back at its smallest, the boss warps elsewhere.
- Outside the ring is safe, but staying there costs the player most of the field and its minerals.
- A spiral was considered and rejected: a spawner sweeping round the clock goes quiet for half of
  each rotation when the boss is near an edge.

## Design in progress: a third first boss

**Goal:** a third boss for the first-boss pool, of low complexity, unique among the bosses, with 4 to
5 behaviours.

**Working concept: the gravity boss.**

**Built so far** (2026-12-27, class `GravityBoss`, a working name): it warps into the centre and
stays there, pulls every player towards itself through `SpaceShip.applyGravityPull`, and knocks the
player back with strength 10 on contact. The pull is a fraction of that player's own movement speed
that grows with closeness: 35% at 900 pixels or more, 85% right next to the boss, squared in between
so it stays mild at a distance and climbs quickly near the boss (2026-12-28). Its sprite is a light-grey
gravity well (4 spiralling winds sucked into a solid dark core) from a 24-frame spritesheet made by
`tools/sprites/GravityWellGenerator.java`. It is colourless on purpose: the animation is purely
visual, and a colour would suggest it has to be dodged; bullets, enemies and players must stay
clearly visible on top of it;
the solid core keeps the pixel hitbox steady, the winds around it only partly count as hitbox. The 5
behaviours exist as barebone classes in `gravityboss/behaviour` (`GravityBossEdgeProjectiles`,
`GravityBossOrbStream`, `GravityBossPush`, `GravityBossRotatingLaserbeam`,
`GravityBossSpawnPulledShips`), copied from `BossAttackTemplateForDev`: each plays the `WarpIn`
placeholder animation and calls an empty action method (2026-12-28). Bruus sets cooldowns, priorities
and other attack settings himself.

Behaviour 1, the edge projectiles, is built (2026-12-28): implosion orbs
(`MissileEnums.GravityBossImplosionOrb`, a `GenericMissile` with a non-looping animation, not allowed
to move, not destructable) rain down everywhere outside an ellipse around the boss (`safeRadiusX` 600,
`safeRadiusY` 380; changed from a circle of 600 on 2026-12-30, because the circle reached past the top and bottom
of the 1077-pixel-high window, leaving no orbs above or below the boss). The
rain lasts the whole fight and runs alongside the other attacks, like the Yellow Boss's orbs: it is
not in the behaviour list, `GravityBoss.fireAction` calls `GravityBossEdgeProjectiles.rain` every
tick. The picture is raindrops on a puddle: constant impact points that
blanket the area evenly, never a downpour on one side and a dribble on the other. Even spread: the
area outside the circle is a grid of `cellSize` cells, visited in a shuffled order (every cell once
before any cell again), each visit dropping one orb at a random spot in the cell. The spawn rate is
`cellVisitsPerSecond` per cell, so the density stays the same on wider screens. The orb frames are a
placeholder (Energy Circle) until Bruus adds the real sprite.

Behaviour 2, the orb stream, is built (2026-12-28): like the edge projectiles it is not in the behaviour list;
`GravityBoss.fireAction` calls `GravityBossOrbStream.activateBehaviour` every tick, the way the Final Boss runs
`FinalBossPeriodicMissileBarrage`. Every `attackCooldown` a `DefaultLaserBullet` spawns in the edge field (outside
`safeRadiusX`/`safeRadiusY`, kept equal to the edge projectiles' values) and is pulled in a straight line into the boss centre: the
Final Boss's phase one barrage in reverse, with far fewer bullets. The pull is a `GravitationalPullEffectForMissiles` on each
bullet: it starts slow, adds `pullSpeedModifierPerSecond` to the bullet's speed modifier for every second of
pulling (up to `maximumPullSpeedModifier`), and makes the bullet disappear at the centre. Effects are checked
only every `EFFECT_UPDATE_INTERVAL` (15) ticks, so the speed rises in small steps, and a bullet disappears as soon
as it would reach the centre before the next check, rather than flying through it.
Hidden aiming: a fraction (`aimedBulletChance`) of the bullets spawns behind a random player, seen from the boss,
at an angle that makes the path pass `minimumAimOffset` to `maximumAimOffset` pixels beside that player, never
straight through them. The intent is that it makes a difference without players noticing until they have fought
the boss a few times. When there is no room behind the player inside the field, the bullet spawns at a random
spot in the field instead. All rates, speeds and aiming values are placeholders for Bruus to tune.

Behaviour 3, the push, is built (2026-12-29): `GravityBossPush` starts `AudioEnums.GravityBossPush` and waits
`chargeDuration` (0.6 s, the moment of the thump in the sound), then shows a ripple and pushes everything at once:
every player through `SpaceShip.applyKnockback` (with the boss centre as the collision point) and every enemy
except the boss through `GameObjectMover.pushObjectFrom`. Missiles are not pushed. The strength is a base value
plus an amount per boss defeated (`LevelManager.getBossDifficultyLevel()`). The pulled ships are pushed straight
outwards, along their own path, so they keep heading for the boss. The ripple (`ImageEnums.GravityBossPushWave`)
is a drop in still water: a light crest and a dark trough at low alpha, with no colour of its own, because PNG
frames cannot distort what lies behind them. The game keeps every frame in memory and stores scaled copies, so
the frames are 720 pixels at scale 1 and the ripple fades out around the boss instead of crossing the whole screen;
the push itself reaches everything. Sound and frames are made by `tools/audio/GravityPushSoundGenerator.java` and
`tools/sprites/GravityPushWaveGenerator.java`. Strengths and cooldown are placeholders.

Behaviour 5, the pulled ships, is built (2026-12-29): `GravityBossSpawnPulledShips` plays its placeholder
animation and spawns `shipsPerWave` ships from the pool below, of the tribe of the last regular level
(`LevelManager.getLastRegularLevelEnemyTribe()`, kept through boss levels; Pirates before any level). Each ship
appears on a random spot along the screen edge with `outsideScreenFraction` of it outside the screen (below 1,
or the out-of-bounds check removes it), keeps its own attacks, and gets a `StraightLinePathFinder` to the boss
centre at `movementSpeedMultiplier` of its own speed. Ships that fire only once their `HoverPathFinder` is done
(Seeker, Tazer, Energizer, Devourer, Guardian) keep `allowedToFire` true without one, so they fire while they
move. `GravityBoss.fireAction` calls `detonateShipsTouchingBoss` every tick: a ship that touches the boss
detonates through `EnemyManager.detonateEnemy` (explosion animation and sound, no rewards). The ships are owned
by the boss, so that check ignores the owner rule. Caught, not suicidal (2026-12-29): a ship flying
nose-first into the boss read as a suicide attack. `CaughtInGravityEffectForEnemies` turns every ship away from the boss (it
seems to flee while being dragged backwards; the path is radial, so the angle is worked out once) and switches
`allowedToFire` so a ship fires only at a player within `attackRange` and within `fieldOfViewDegrees` of the
direction away from the boss. A player between a ship and the boss is behind it and safe; a ship fires back once it
has been dragged past the player. The spawn rotation (LEFT/RIGHT) also points away from the boss, so the Barricade's
minions appear on the outer side. The Flamer ignores `allowedToFire` and is only turned around.
Ships that aim at the player (`aimingShips`: Seeker, Tazer, Devourer, Guardian, Guardsmen, Barricade) face the
player while they may fire and turn back to the escape direction once the player is out of range or behind them;
the Flamer (an area attack around itself) keeps facing away. Effects update only every 15 ticks, so
`detonateShipsTouchingBoss` also calls `CaughtInGravityEffect.updateFacing` every tick for smooth turning. Turning is capped
(2026-12-30): each ship gets `GameObject.setMaxRotationPerTick(maxRotationPerTick)` (10 degrees), so it turns
towards the player and back instead of snapping. The cap is set after the first facing, so a ship still spawns
facing the right way. The
Guardsmen rotates itself every tick, so `RoyalGuardGuardsmen.rotate()` leaves the facing to the effect. Not built yet: the damaging Bomba-sized explosion on
contact described below, and the pull on the ships' bullets. Wave size, speed and cooldown are placeholders.

Behaviour 4, the rotating laserbeam, is built (2026-12-28): a near copy of
`SpaceStationLaserbeamAttack` with 3 pink beams (`LaserbeamConfiguration(false, …)`, no knockback) from the
boss centre. The Space Station turns its beams with its rotating sprite frames; the gravity boss
sprite does not rotate, so `GravityBossRotatingLaserbeam` gives each beam its own starting angle from the
`startingAngleDegrees` list (0, 120, 240; one entry per beam, so adding an angle adds a beam) and adds
`rotationPerUpdate` degrees to every beam each update, wrapping around below 0 and above 360. The rotation
starts when the charge-up starts, so the indicators show exactly where the beams appear. Rotation per update,
duration, cooldown and priority are placeholders for Bruus to tune. Next: the pull on projectiles and enemies, then the behaviours one by one.

- Sits in the centre and barely moves, like the Blue Boss.
- Constantly pulls the player slowly towards itself. The player moves slightly faster than the pull,
  so they can always move away, but moving inwards makes them shoot forward. Because player
  movement speed is nearly constant, the pull strength can be tuned safely.
- Combines "danger lands far away" with "a pull towards the boss".
- The pull is straight, not a spiral. A swirling black-hole look would suggest a much stronger pull
  than Mutalisk and Firefighter, with their short attack range, can afford.
- What the pull affects: the player, the boss's own projectiles, and the player's bullets. Player
  bullets turn gradually towards the centre (a staggered change of `angleDegrees` based on their
  position relative to the centre) until they fly straight at it. In practice this helps only the
  Captain's primary and perhaps the Carrier's scouts; it is kept as "rule of cool", since the
  Captain is by far the most popular class and drones fire missiles too.
- Attacks lean towards bullets to dodge rather than adds to fight towards, since the pull already
  shapes movement heavily.
- The centre must be something to play around, but the player must be able to get close:
  Firefighter needs it, and Mutalisk and Carrier want it. A damage zone around the boss is therefore
  not suitable.
- The edges of the screen are filled with projectiles, using two kinds of energy orb:
  - Short-lived orbs that die before they can reach the centre. They stay in the outer danger band
    and can be spawned in large numbers.
  - Long-lived orbs (or orbs that never expire) in a different colour that travel all the way to the
    centre.
  This solves the conflict between pulling every bullet in and keeping the edges off-limits.
- A push attack: telegraphed by a sound effect (like the Space Station's blast-off sound), the boss
  pushes the players and the enemies (not missiles; decided 2026-12-29) away towards the crowded edges. Its strength scales with
  `LevelManager.getBossDifficultyLevel()`, like other boss behaviours: early on it
  is a positioning test (a player close to the boss when the sound plays lands safely mid-field),
  and later it becomes damage the player can only reduce, not avoid.
- The pull is a characteristic of the boss, not a behaviour.
- Behaviours decided so far (2 more wanted, for 4 to 5 in total):
  1. Short-lived projectiles all around the edges of the field, which make the player feel
     claustrophobic.
  2. A continuous stream of long-lived orbs from random spawn points all around the edge (360°)
     towards the boss, so the player must dodge them from behind. Like the Yellow Boss's orb stream,
     which comes only from the left, so this boss foreshadows the Yellow Boss.
  3. The push.
  4. A slowly rotating laserbeam from the boss. The player keeps moving away from the centre in one
     direction, but the beam forces them towards the beam and the centre. Depending on the pull
     strength, the player must already be far enough out when the beam starts, or they have no room
     to give up. The beam is pink, the colour of laserbeams that don't knock the player back:
     knockback on top of the pull would take away too much control.
  5. Medium ships of the enemy tribe the player chose or fought in the previous level (Pirates as the
     fallback) spawn at, or preferably just outside, the screen edge and are slowly pulled into the
     centre. The ships come from the player's own choice in the shop, so this is not luck.
     - Ships keep their normal attacks, so players recognise the danger and know how to deal with
       it. Their bullets are pulled too: ships behind the player stay dangerous, and ships on the
       other side provide unexpected angles of attack.
     - Their movement is replaced by a `StraightLinePathFinder` towards the boss.
     - They fire towards the centre, unless they aim at the closest player; those keep aiming and
       firing at the player.
     - Rule (2026-12-29, replaces an earlier hand-picked list that also left out Tazer and Bomba):
       every Medium ship of the tribe, except the Queen (egg-laying), the Royal Guard Captain, the
       Flagbearer, and the Energizer and Bomba (they fire in a fixed direction, not at the player, so
       they can't turn to fire back), plus the Mutalisk (a Small Zerg ship). Ships whose spawn requirement in
       `EnemyEnums` the player has not reached yet are skipped too, which leaves out the unfinished
       shells (Tazer and Grenadier, set very high).
     - The minions of the Bulldozer and the Barricade are not pulled.
     - A ship that reaches the boss detonates in an explosion that damages the player. It is easy to
       dodge and only hurts a player close by: about the size of a Bomba missile explosion.
- How the pull works on projectiles: the pull is identical for the player's bullets and for enemy
  bullets. A bullet moving away from the centre gradually slows down until it tips over and moves
  towards the centre. The pull must always be strong enough that no bullet stays in flight forever
  or escapes. A constant pull cannot guarantee that: a bullet fired sideways would orbit the boss.
  So the pull grows with the bullet's age, so every bullet arrives eventually while its early
  flight still feels natural.
- Not pulled: the player's special attacks (Electroshred, Fire Shield and flamethrower, Carrier
  beacon, Vile Eruption) and the minions of the Bulldozer and the Barricade.
- The push affects only the player, not missiles or enemies.
- Existing code to reuse:
  - Enemies and missiles: `GameObjectMover.pullObjectTowards` (used by Vile Eruption) sets an
    external force that `GameObjectMover` applies by shifting the object and its whole remaining
    path. Calling it every tick with a strength that grows with the object's age gives the
    gravity-like pull: the object keeps its own heading while the pull bends its course inward.
    Vile Eruption calls it once; it sets the velocity rather than adding to it, and objects on an
    `OrbitPathFinder` or not allowed to move are skipped.
  - The player: `SpaceShip.move()` does not go through `GameObjectMover`. It adds its own knockback
    velocity (set by `SpaceShip.applyKnockback`, damped every frame) to the player's input. The push
    is a knockback; the constant pull needs a similar term added to the player's movement there.
- Touching the boss knocks the player away with moderate strength, giving them a moment to regain
  control. Because the knockback rules out repeated bumping, that one bump has a real cost, such as
  high damage.
- First idea for the edge attack: missiles that spawn at the screen edge and fly towards the boss,
  so danger comes from behind the player. The Circular mini-boss's inward rings foreshadow this.

**Rejected for this boss:**

- Greed (minerals or pick-ups on the field): unequal rewards across the random pool, and pick-ups
  feel unnatural to players. A buff for the player was judged interesting but hard to convey.
- Long-lasting zones that switch: kept open as a direction, but the pull was preferred.

## Parked ideas

- A chase boss: speed up the background objects (`BackgroundManager`) to create the illusion of
  chasing a boss at high speed. Judged wasted on a first boss; a candidate for a new final boss.
