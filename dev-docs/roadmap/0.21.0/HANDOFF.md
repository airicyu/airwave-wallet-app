# 0.21.0 handoff

Design gate passed in `docs/design-review.md` round 2. Status is `in progress` once implementation starts.

## Read order

1. `INDEX.md`
2. `docs/reasoning.md`
3. `docs/how.md`
4. `dev-docs/design-demos/0.21.0-sim-fail-sheet.html`

## Product

On-chain simulation failure opens a full-screen sheet over the sign approval. The sheet text is the pretty-printed `err`, a blank line, and the last 20 logs from the tap. Refresh and Apply are covered. An in-flight result may paint the card and must not replace the sheet. `×` and system Back close the sheet and do not reject. `TX_UNPARSEABLE`, `SIM_RPC`, and send-submit failure do not use the sheet. No 3-second timer.

## Tracks

1. `SignTxRpc` logs and `err`, short reason, snapshot string, unit tests.
2. Button and sheet in the sign screen. System Back closes the sheet first.

## Bans

Do not persist the approval, the error, or the logs. Do not add auto-simulation. Do not change Approve enablement.

## Done check

`./gradlew :app:testDebugUnitTest` and `:app:lintDebug` from `android/`. Walk the sheet on a device and capture screens.

## Paste-ready

Implement 0.21.0 from `dev-docs/roadmap/0.21.0/INDEX.md`. The failure sheet covers the approval. The snapshot stays the text from the tap. Do not add a 3-second auto-simulation timer.
