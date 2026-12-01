# Working on The Halls of 7800

- Build with Java 17 and the Maven Wrapper. Run `./mvnw -B clean verify` before treating work as complete.
- Keep behavior in engine and domain code. Verify gameplay changes through `GameSession.submit` when a command is the public entry point.
- Route randomness through the existing seeded streams. Preserve random draws and token grammar on unaffected paths. Verify changes to turn timing, generation or command execution with replay tests.
- Add a failing regression when reproducing a defect. Use fixed seeds, minimal floor fixtures or scripted RNG and verify state plus time cost. Leave a failure message that identifies the seed or scenario.
- Reference the relevant issue or the local Q id in commits. Keep unrelated changes out of the same commit and record the verification used to resolve the work item.
- Use coverage and mutation reports to choose additional assertions. Review AI-generated changes and supporting evidence before accepting the result.
