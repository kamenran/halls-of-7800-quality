# Starter quality assessment

The `starter-baseline` tag identifies the unmodified source. Maven Wrapper 3.9.16 and Temurin 17.0.21.1 ran the starter build. All 14 tests passed. The same commands and report counters will be used for reassessment.

| JaCoCo scope | Lines covered | Branches covered |
|---|---:|---:|
| Whole application | 1,847 / 6,056 | 665 / 3,228 |
| Engine | 381 / 1,240 | 121 / 716 |
| Persistence | 47 / 236 | 13 / 92 |
| Quests and shop | 51 / 286 | 10 / 133 |
| Combat | 31 / 99 | 15 / 106 |
| Generation | 309 / 604 | 184 / 453 |

The inherited tests cover several isolated engine, generation, effect and inventory rules. The replay test stays in the Atrium and compares only the turn, player location and visible map. It misses consumed turns, save-file IO and the continuation of an already loaded game. No inherited regression tests assert failed purchases leave all state intact, guardian trapdoors respect the seal, or quest progress counts quantities.

## Priorities

1. Restore trustworthy saves and reject malformed actions before dispatch. Players lose run progress when replay silently diverges.
2. Preserve quest and shop state. These failures can block completion or permanently remove a purchase.
3. Protect guardian progression and shield semantics. Both violate rules displayed to players.
4. Verify Shrine Altars through the regular command path and make replay and coverage checks repeatable in CI.

Reproduce with `./mvnw -B clean test`. The XML report is in [evidence](evidence/starter-jacoco.xml). See [work items](WORK_ITEMS.md) for reproduction and acceptance criteria.

Focused PIT for `CombatResolver` and `Inventory` killed 37 of 87 generated mutations. An additional 28 lacked coverage and 22 survived. The focused [mutation XML](evidence/starter-mutations.xml) captures the original sample.
