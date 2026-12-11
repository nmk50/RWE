# Whole-match differential

`tests/MatchDiff.java` runs a real map in a headless engine and prints a state hash every 60 ticks.
`scripts/run-match-differential.sh` runs the same scenario once with the original core classes and
once with the rewritten classes, then compares the filtered logs.

## Run

```bash
JAVA_HOME="$HOME/.gradle/jdks/jdk-25.0.5.1+2" \
  bash scripts/run-match-differential.sh "maps/normal/l010;[demo]mission_1__-__Dividing_River.tmx" 2400
```

The script needs:

- original compiled classes in `ORIG_CLASSES`, or a path recorded in `/tmp/rwx-orig-dir.txt`
- `core/build/classes/java/main` and `core/build/classes/kotlin/main`
- a desktop fat jar under `desktop/build/compose/jars/`

Use `MATCH=1 bash scripts/check.sh` to add the match to the normal check run. `MATCH_MAP` and
`MATCH_TICKS` override the default mission and 2400-tick length.

## Determinism controls

The harness removes the three sources of run-to-run noise before the first tick:

1. `AIController.canBuild` / `enableScouting` are set, so `updateTeam` returns without AI decisions.
2. `PathEngine.n` (the async-path flag) is cleared, so paths are solved synchronously on the main thread.
3. Both sides receive the same mirrored attack-move order, so movement, pathfinding and combat run
   without waiting for map-specific triggers or AI.

The state hash includes each unit's id, team, position, health, build progress, rotation, life state,
movement flag and path fields, plus every live projectile position. Records are sorted before hashing,
so global unit-list order cannot hide or create a difference.

## Baseline

With the mission above, the original and rewritten builds match for 2400 ticks, including movement,
projectile fire and one unit death (111 units at tick 600, 110 at tick 2400). The run also matches at
6000 ticks on the 4-player skirmish map. These results were observed with JDK 25 on Windows.
