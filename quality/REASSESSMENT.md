# Final quality reassessment

## Comparable Java 17 measurements

Both revisions ran on Temurin 17.0.21.1 with Maven Wrapper 3.9.16 and JaCoCo 0.8.12. The starter used its original tests for coverage and mutation measurements. Final results use the expanded suite. See the [baseline](BASELINE.md) and [raw evidence](evidence/).

| Measure | Starter | Final |
|---|---:|---:|
| Passing JUnit invocations | 14 / 14 | 72 / 72 |
| Whole-application line coverage | 1,847 / 6,056 (30.5%) | 2,999 / 6,112 (49.1%) |
| Whole-application branch coverage | 665 / 3,228 (20.6%) | 1,365 / 3,270 (41.7%) |
| Engine branch coverage | 121 / 716 (16.9%) | 313 / 754 (41.5%) |
| Quest and shop branch coverage | 10 / 133 (7.5%) | 44 / 135 (32.6%) |
| Combat branch coverage | 15 / 106 (14.2%) | 74 / 108 (68.5%) |
| Persistence branch coverage | 13 / 92 (14.1%) | 14 / 92 (15.2%) |
| Focused PIT mutations killed | 37 / 87 (42.5%) | 60 / 89 (67.4%) |
| Focused PIT mutations without coverage | 28 / 87 | 10 / 89 |
| Focused PIT mutations that survived | 22 / 87 | 19 / 89 |

The overall increase is 18.6 percentage points for lines and 21.1 points for branches. PIT targets only `CombatResolver` and `Inventory`. Changes in production branches account for different mutation totals, so treat this as a comparison of the same class scope across revisions. The 19 surviving mutations warrant further triage.

## Regression and acceptance evidence

The new tests were also applied unchanged to `starter-baseline`. That deliberate verification run reported 20 failures of 72. All five reported bugs failed at least one test. The other differences exercise strict action parsing and the new feature or Easter egg.

| Work item | Reproduced starter behavior | Verified final behavior |
|---|---|---|
| Q1 | After completing a stunned turn in seed 2, Continue was one turn behind with 21 HP instead of 18 and a different monster position. | Saved and continued states agree before and after the stunned turn and subsequent commands. |
| Q2 | Two refused purchases lowered gold from 1,000 to 888 and removed stock. | Retains gold, stock, inventory and item knowledge. A purchase that fits by stacking still succeeds. |
| Q3 | One stack of three pages counted as one page. | Three pages complete the quest and grant the reward once. |
| Q4 | A trapdoor moved the player below a living guardian. | The seal prevents travel. The ordinary fall still works where allowed. |
| Q5 | A 4-point bite produced poison through a 5-point shield. | A fully absorbed bite inflicts no poison. A partially absorbed bite can still do so. |
| Q6 | Malformed stair or shop actions could execute unintended behavior. | Malformed tokens throw before dispatch. Canonical action tokens still work. |
| Q8 | Drop and look had no shrine mechanics. | Equipment, potions and scrolls identify. A later drop cleanses known curses when charges permit. Charges survive revisits and disk round trips. |
| Q9 | The statue used the same dialogue for all names. | `Segfault` receives an extra line on the first blessing. Healing and recruitment remain covered under ordinary and special names. |

For the generation compatibility sample, the two fingerprint CSVs matched in all 99 rows across three seeds, three difficulties and depths 0–10. Fingerprints cover dimensions, stairs, tile symbols, initial monsters, loot, traps and NPCs. This checks the requested preservation of generation without running the feature through the generator.

## Additional quality technique

The replay suite applies [metamorphic testing](https://arxiv.org/abs/2002.12543) to an event sequence. The follow-up execution inserts a save/load checkpoint into the same seed and action sequence. The expected relation is equal state at the checkpoint and after every common subsequent action. This avoids writing a complete expected map and monster trajectory for every test. It samples 27 seed, difficulty and checkpoint combinations, compares state beyond the rendered map, and includes explicit procedural routes through a snare and a shrine. The snare comparison failed on the starter, providing a measured check of the relation's usefulness. The technique can miss faults shared by both executions, so the suite keeps direct rules assertions as well.

## Release recommendation and residual risk

Proceed to a controlled beta after a desktop smoke test. The Java 17 build and headless engine suite pass. The local JavaFX launch encountered a display initialization error, so rendering, keyboard input, audio, and application menu integration still need desktop verification. Whole-application branch coverage is 41.7% and persistence branch coverage is 15.2%. Deep-game routes and save IO failures remain weakly sampled.

Record version 1 stays readable. A starter record that omitted consumed turns has no information from which to reconstruct them, and records exercising corrected gameplay rules may produce changed outcomes. The altar effect is only triggered by an eligible drop and adds no random draws or command tokens.

## Reproduction

```sh
./mvnw -B clean verify
./mvnw -B -Pquality-mutation test-compile org.pitest:pitest-maven:mutationCoverage
java -cp target/classes quality/GenerationFingerprint.java > generation.csv
```

On the starter tag, replace the profile flag with `-DtargetClasses=edu.towson.cosc442.halls7800.combat.CombatResolver,edu.towson.cosc442.halls7800.item.Inventory -DoutputFormats=XML,HTML`. Run the same fingerprint source against both `target/classes` directories. For the starter regression experiment, build an isolated checkout of the starter tag after copying the final `src/test/java` tree into it.

The [published Issues](https://github.com/kamenran/halls-of-7800-quality/issues?q=is%3Aissue) trace the local work-item IDs to their commits and verification evidence. The [Quality workflow](https://github.com/kamenran/halls-of-7800-quality/actions) shows the hosted test and mutation runs.
