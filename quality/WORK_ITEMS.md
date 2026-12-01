# Engineering work items

| ID | Priority | Scope | Verification |
|---|---|---|---|
| [Q1](https://github.com/kamenran/halls-of-7800-quality/issues/1) | High | Beta 4. Stunned actions advance the scheduler without an action token. | Step on a real snare, save while stunned and after recovery, then compare the original and continued run. |
| [Q2](https://github.com/kamenran/halls-of-7800-quality/issues/2) | High | Beta 2. A failed full-pack purchase spends gold and removes stock. | Compare purse, entire stock, identification and pack before and after a refusal. Also exercise a stackable purchase. |
| [Q3](https://github.com/kamenran/halls-of-7800-quality/issues/3) | High | Beta 3. The archivist counts stacks instead of pages. | Turn in three pages from one stack and verify reward and completion once. |
| [Q4](https://github.com/kamenran/halls-of-7800-quality/issues/4) | High | Beta 5. A trapdoor bypasses the guardian seal. | Trigger with and without a living guardian, and near the bottom boundary. |
| [Q5](https://github.com/kamenran/halls-of-7800-quality/issues/5) | Medium | Beta 1. A fully shielded strike inflicts a secondary status. | Script a hit and effect roll, then compare fully absorbed and partially absorbed strikes. |
| [Q6](https://github.com/kamenran/halls-of-7800-quality/issues/6) | High | Discovered. Invalid stair and shop tokens fall through to real actions. | Reject malformed records before dispatch and exercise all legitimate command forms. |
| [Q7](https://github.com/kamenran/halls-of-7800-quality/issues/7) | High | Inherited coverage and weak replay oracle. | Compare identical suffixes after save/load across seeds, difficulties and checkpoints. Publish coverage and focused mutation artifacts in CI. |
| [Q8](https://github.com/kamenran/halls-of-7800-quality/issues/8) | Medium | Option B. Give every eligible shrine altar a finite supply of charges. | Verify identification, cleansing, spend boundaries, translation progress, independent tiles, floor return and save/reload. |
| [Q9](https://github.com/kamenran/halls-of-7800-quality/issues/9) | Low | Easter egg. Give the tiger statue a special line for the name `Segfault`. | Check the dialogue and ordinary blessing behavior under matching and ordinary names. |

Use these IDs in commit messages. See [reassessment](REASSESSMENT.md) for measured results and residual risks.

## Verification status

All nine local work items have implementation and verification evidence in the history and the [reassessment](REASSESSMENT.md). The corresponding GitHub Issues were opened from this local work log at publication. Each links to the original implementation and verification commits.
