# 0.21.0 — Sign simulation failure sheet

- **Status:** `shipped` (2026-12-07). Matches the roadmap table. Changelog: [`changelog.md`](../../../changelog.md) heading `0.21.0 — 2026-12-07`.
- **Previous:** [0.20.0](../0.20.0/INDEX.md) (shipped).
- **Source:** Extension roadmap [0.63.0](https://github.com/airicyu/airwave-wallet) (shipped), sign-approval failure sheet only. This app has no 3-second auto-simulation, so the extension's timer pause and `BlockhashNotFound` timer stop are not copied.
- **Screen:** Phone frames in [`dev-docs/design-demos/0.21.0-sim-fail-sheet.html`](../../design-demos/0.21.0-sim-fail-sheet.html). The rest of the sign-transaction chrome stays [0.7.0](../0.7.0/INDEX.md) Screen and [0.9.0](../0.9.0/INDEX.md) Screen. This version replaces only the on-chain simulation failure block inside the expected-changes card.

## Product

When a sign-transaction or sign-and-send simulation fails on chain, the expected-changes card no longer expands the error in place. A button labeled `mwa.signTx.failDetails` opens a sheet that covers the whole approval, including Reject and Approve. The sheet shows the error JSON and the simulation logs from the moment it opened. A later refresh does not rewrite that text.

The log fills the sheet under the title and scrolls inside that area. Copy writes that same snapshot. The close control and system Back close the sheet and do not reject the request.

A simulation that never returns an on-chain `err` (RPC failure, unparseable transaction) stays a title and a short reason, with no details button. A send-submit failure stays the inline disclosure from 0.9.0.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.7.0 INDEX](../0.7.0/INDEX.md) (sign screen, simulation, refresh button)
5. [0.9.0 INDEX](../0.9.0/INDEX.md) (sign-and-send failure block)

## Decided

| Topic | Decision |
|-------|----------|
| Which failures | The sheet is only for a simulation whose `err` is present. `TX_UNPARSEABLE` and `SIM_RPC` keep the title `mwa.signTx.failTitle` and the short reason, and do not show `mwa.signTx.failDetails`. A send-submit failure keeps the 0.9.0 inline disclosure: title `mwa.signSend.sendFail`, the short RPC reason, the same in-card disclosure, and `mwa.signTx.failHint`. That path does not open this sheet |
| Card | On an on-chain failure the card order is: title `mwa.signTx.failTitle` (danger, semibold), then the short reason when one exists, then a text button `mwa.signTx.failDetails`, then `mwa.signTx.failHint` centered and muted. The button is left-aligned, muted, semibold, about 13sp, and starts with the character `▸` and one space. It is not a `<details>` row and it has no copy icon beside it. Refresh and the explorer inspector stay on the card heading, as 0.7.0 decided |
| Short reason | From the last 20 log lines, take the last line that contains `Error:`, from that word to the end of the line, trimmed. If that slice is longer than 120 characters, keep 117 and append `…`. If no such line exists and `err` is present, use the compact JSON of `err`. If that JSON is longer than 80 characters, keep 77 and append `…`. If `err` is null or the compact JSON is empty or `{}`, omit the reason line |
| Snapshot | Taken when the button is tapped. Pretty-print `err` with two-space indent. A JSON string is wrapped in quotes. Then a blank line, then the last 20 log lines joined by newlines. Drop an empty part before joining, so a missing log block does not leave a trailing blank line. The sheet keeps this string until it closes. The sheet covers Refresh and Apply, so the user cannot tap them while it is open. A simulation that was already in flight when the sheet opened may still paint the card underneath. That paint does not replace the sheet string |
| Sheet | One full-screen layer on the approval column, page background, covering the account pill, site line, title, cards, instruction disclosure, and the Reject / Approve bar. The approval underneath does not scroll. Header row: title `mwa.signTx.failDetails`, then the existing copy icon, then `×`. The copy control's content description is `accounts.copy` while idle and `copy.copied` after a successful copy, using the existing `CopyIcon` feedback. The close control's content description is `mwa.signTx.closeFailDetails`. Under the header, one monospace block, muted, about 13sp, fills the remaining height and scrolls. It is not capped at 320dp. Opening fades the layer in over 150ms. When the system animator duration scale is 0, the layer appears with no fade |
| Close | `×` and system Back close the sheet and leave the approval open. They do not call reject. While the sheet is closed, system Back still rejects, as 0.7.0 and 0.9.0 decided. Closing does not start a simulation |
| Logs | `simulateTransaction` `logs` are kept with the in-memory result, last 20 lines only. They are not written to disk, preferences, or a log file |
| Copy | `mwa.signTx.closeFailDetails`: Close failure details / 關閉失敗詳情 / 关闭失败详情. `mwa.signTx.failDetails` stays Failure details / 失敗詳情 / 失败详情 |

## Still to decide before implementation

None.

## Out of scope

- A 3-second auto-simulation timer, pausing that timer, and stopping it after `BlockhashNotFound`. Refresh stays the 0.7.0 button. Apply stays the fee-card action
- Wallet-send tracing-ring failures, close-empty simulation, and the cluster-mismatch card
- Changing when Approve is enabled. A failed simulation still leaves Approve enabled, except on the mismatch screen
- A new storage key, Gradle dependency, or Mobile Wallet Adapter method

## Acceptance

1. An on-chain simulation failure shows `▸` plus `mwa.signTx.failDetails` as a button. Opening it covers the approval, including Reject and Approve, with the pretty-printed `err`, a blank line, and the last 20 logs from that tap. Copy writes that text. `×` and system Back close the sheet and do not reject.
2. While the sheet is open, Refresh and Apply are covered and cannot be tapped. A simulation already in flight may update the card and must leave the sheet text unchanged. Closing the sheet does not start a simulation.
3. The log fills the sheet under the title and scrolls inside that area when the text is long.
4. `TX_UNPARSEABLE` and `SIM_RPC` show no details button. A send-submit failure stays the 0.9.0 inline disclosure.
5. The short reason is the truncated `Error:` log line when one exists, otherwise the truncated compact `err`.

## Hand test

On a device or emulator, open a sign approval whose simulation `err` is present. The card shows `mwa.signTx.failTitle`, the short reason, the button `▸` plus `mwa.signTx.failDetails`, and the centered hint `mwa.signTx.failHint`. Open the sheet. It covers the account pill, the title, the card, and Reject and Approve. The title is `mwa.signTx.failDetails`, with copy and `×`. The monospace block shows the pretty-printed `err`, a blank line, and the log tail, and that block scrolls when the text is long. Copy writes that text. `×` closes the sheet and leaves Reject and Approve in place. Open it again and system Back closes the sheet without rejecting. With the sheet closed, system Back rejects. `./gradlew :app:testDebugUnitTest` covers the short-reason truncation, the snapshot join, the 20-line log tail, and that a result arriving while the sheet flag is set paints the card without replacing the snapshot. `:app:lintDebug` passes.

## Tracks

1. Keep simulation `err` and the last 20 logs, and build the short reason and the snapshot string.
2. Replace the in-card disclosure with the button and the full-screen sheet. System Back closes the sheet first.
