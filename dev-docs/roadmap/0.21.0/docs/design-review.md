# Design review — 0.21.0 Airwave Wallet App

- Date: 2026-12-06 (Asia/Hong_Kong)
- Round: **re-review 2**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](reasoning.md); [`how.md`](how.md). No HANDOFF. Previous shipped version [0.20.0](../../0.20.0/INDEX.md) is not this screen. Sign chrome stays [0.7.0](../../0.7.0/INDEX.md) and the send-submit block stays [0.9.0](../../0.9.0/INDEX.md). Phone frame: [`dev-docs/design-demos/0.21.0-sim-fail-sheet.html`](../../../design-demos/0.21.0-sim-fail-sheet.html).
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4. This version keeps the snapshot and the open flag in the approval composition. It names no new store, no password, no broadcast, and no amount math.
- Current-code sample: `SignTxRpc.kt`, `SignTxRun.kt`, `MwaSignTxScreen.kt`, `AppStrings.kt`. Current in-card disclosure is not this version yet; that is not a design HIGH.
- **Verdict:** no open HIGH. The review gate passes. The proposal is feasible. Not infeasible.

The initial-round sections below stay as written. Statuses in **Findings (re-review 2)** and the fix tracker are the current ones.

## Load-bearing decisions

`reasoning.md` names the dropped extension timer, the frozen sheet text, the short line, and the paths that stay a title plus a short reason or the 0.9.0 disclosure. Decided locks which failures, card order, short reason, snapshot, sheet chrome, close, logs, and the new copy key. Still to decide is empty. The phone frame shows the card order and the sheet header (title, copy, close) over a full-bleed layer.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

#### H1 — Refresh and Apply are covered while the sheet is open — **open**

Decided Sheet puts one full-screen layer over the approval column, including the expected-changes card (refresh and the explorer inspector live on that heading in 0.7.0) and the fee card (Apply). The approval underneath does not scroll. Acceptance 2 and the hand test both require Refresh or Apply while that sheet is open, and they require the card underneath to update.

A person on the device cannot tap those controls through the layer. The unit-test sentence (a sheet-open flag keeps a late card paint off the snapshot) is a different path: an in-flight result, not a tap after the sheet is up.

Lock one of these in the decided section:

- While the sheet is open, refresh and Apply are not tappable. A simulation that was already in flight, or a result that arrives after the tap, may update the card and must not replace the snapshot. Rewrite acceptance 2 and the hand test so they do not ask for a tap on a covered control.
- Or the sheet does not cover the refresh control and Apply, and those taps are the acceptance 2 path.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | open | `how.md` says the screen button opens the sheet and does not say that `TX_UNPARSEABLE`, `SIM_RPC`, and send-submit keep today's blocks. The screen file currently uses one failure branch for all three. INDEX already forbids the sheet on those paths. Add that split, and a Track heading for each INDEX track, so a HOW-only pass does not delete the 0.9.0 disclosure. |
| M2 | open | The hand test names tap order and does not name the chrome GUIDELINES section 5 asks a human to see: danger `mwa.signTx.failTitle`, the short reason, `▸` plus `mwa.signTx.failDetails`, muted centered `mwa.signTx.failHint`, and a scrolling monospace block under the sheet header. Acceptance 1–3 already state the behavior. |

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | open | `mwa.signTx.failDetails` stays the words only. The `▸` and the following space are chrome. The demo matches. No contract change required unless a translator string starts including the glyph. |

## Waiver

None.

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| 1. On-chain failure shows the details button; the sheet covers Reject and Approve; copy writes the tap snapshot; close and Back do not reject | Yes. Frame matches the cover, header, and card order | None at design level |
| 2. Refresh or Apply while the sheet is open updates the card only; close does not simulate | The freeze rule is stated | H1: those controls are under the layer |
| 3. The log fills the sheet under the title and scrolls | Yes. Frame uses a flex pre, not a 320dp cap | None |
| 4. `TX_UNPARSEABLE` and `SIM_RPC` have no details button; send-submit stays the 0.9.0 disclosure | Yes, as a negative and a cited prior screen | M1 in HOW only |
| 5. Short reason is the truncated `Error:` line, otherwise truncated compact `err` | Yes. Thresholds 120/117 and 80/77 and the `{}` omit are locked | None |

## Current-code sample

`MwaSignTxScreen.kt` still toggles an in-card disclosure, caps the body at 320.dp, and puts `CopyIcon` beside `mwa.signTx.failDetails` for every `failureTitle`, including `sendFailure`. `SignTxRun.kt` stores `sim.err` or the literal `SIM_RPC` / `TX_UNPARSEABLE` as `failureReason` and does not keep simulation logs. `SignTxRpc.kt` reads `err` and `unitsConsumed` only. `AppStrings.kt` already has `mwa.signTx.failTitle`, `failDetails`, and `failHint` in en / zh-Hant / zh-Hans; `mwa.signTx.closeFailDetails` is absent. That is the pre-0.21.0 path. It does not contradict the proposal by existing. The proposal replaces only the on-chain block and leaves the 0.9.0 send disclosure in place.

Logs stay in memory. No second store, no plaintext key, and no `Double` / `Float` amount path is introduced. Mobile Wallet Adapter is the existing sign screen, not a new main path.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | closed | INDEX Snapshot, acceptance 2, and the hand-test unit-test sentence. Refresh and Apply stay covered and untappable. Only an in-flight result may paint the card. |
| M1 | MEDIUM | closed | HOW `SignTxRun.kt` row and Tracks 1–2 name `TX_UNPARSEABLE`, `SIM_RPC`, and the 0.9.0 send-submit disclosure. |
| M2 | MEDIUM | closed | INDEX Hand test names `mwa.signTx.failTitle`, the short reason, `▸` plus `mwa.signTx.failDetails`, `mwa.signTx.failHint`, and the scrolling monospace block. |
| L1 | LOW | open | Record only. The glyph stays chrome. |

## Findings (re-review 2)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

#### H1 — Refresh and Apply are covered while the sheet is open — **closed**

INDEX Snapshot now says the sheet covers Refresh and Apply, so they cannot be tapped, and that a simulation already in flight may paint the card without replacing the sheet string. Acceptance 2 says the same and says closing does not start a simulation. The hand test no longer asks for a tap on those controls. The unit-test sentence is the in-flight paint. That is the first lock from the initial round. HOW `MwaSignTxScreen.kt` matches: the sheet covers Refresh, Apply, Reject, and Approve, and a result that returns while the sheet is open paints the card only.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | closed | HOW names `TX_UNPARSEABLE` and `SIM_RPC` as paths that set neither snapshot and do not show the button, and says a send-submit failure keeps the 0.9.0 inline disclosure. Tracks 1 and 2 are headings under `## Tracks` and repeat that split. |
| M2 | closed | The hand test names the card title `mwa.signTx.failTitle`, the short reason, the button `▸` plus `mwa.signTx.failDetails`, the centered hint `mwa.signTx.failHint`, the sheet title `mwa.signTx.failDetails`, copy and `×`, and the scrolling monospace block. The phone frame shows that same card order and sheet header. |

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | open | Unchanged. `▸` and the following space stay chrome, matching the frame. No contract change required. |

## Acceptance cross-check (re-review 2)

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| 1. On-chain failure shows the details button; the sheet covers Reject and Approve; copy writes the tap snapshot; close and Back do not reject | Yes. Frame matches the cover, header, and card order | None |
| 2. While the sheet is open, Refresh and Apply are covered and cannot be tapped. An in-flight simulation may update the card and must leave the sheet text unchanged. Closing does not start a simulation | Yes. The tap path is gone. The in-flight path is the named unit test | None |
| 3. The log fills the sheet under the title and scrolls | Yes. Frame uses a flex pre, not a 320dp cap | None |
| 4. `TX_UNPARSEABLE` and `SIM_RPC` have no details button; send-submit stays the 0.9.0 disclosure | Yes. INDEX and HOW both name the split | None |
| 5. Short reason is the truncated `Error:` line, otherwise truncated compact `err` | Yes. Thresholds 120/117 and 80/77 and the `{}` omit stay in Decided | None |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-12-06 | Open HIGH H1. Gate not passed. Proposal feasible after that sentence is locked. |
| re-review 2 | 2026-12-06 | H1, M1, and M2 closed in INDEX and HOW. No open HIGH. Gate passes. L1 stays a record. |
