# 0.15.0 handoff

## Done this session

Status is `in progress`. Tracks 1–5 are in code. Design review gate already passed.

- `ScaledUiAmount` and `ScaledUiMints` convert and fetch multipliers.
- Holdings, token detail, send, enhanced activity, and sign-approval deltas use them.
- Unit tests cover the INDEX cases. `lintDebug` still fails on the existing splash `NewApi` items in `themes.xml`.

## Next session

Implementation review. Do not treat the splash lint errors as part of this version.

Do not add SNS, private balances, a historical multiplier, or the wallet-driven approval switch.

## Paste-ready

```text
Implement airwave-wallet-app 0.15.0 from dev-docs/roadmap/0.15.0/INDEX.md.
Read that INDEX, docs/reasoning.md, and docs/how.md before code.
Follow Tracks 1 through 5. Do not add a dependency or an Activity.
Raw transfers stay BigInteger. Multipliers and scaled quotients stay BigDecimal.
Do not commit unless asked.
```
