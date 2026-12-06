# Design review — 0.21.1 Airwave Wallet App

- Date: 2026-12-07 (Asia/Hong_Kong)
- Round: **initial**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](./reasoning.md); [`how.md`](./how.md); [`../HANDOFF.md`](../HANDOFF.md). Previous contract: [0.21.0](../../0.21.0/INDEX.md) failure sheet stays. Row chrome this patch replaces is the expected-change row in [0.7.0](../../0.7.0/INDEX.md) Screen. Backlog has no 0.21.1 item; unscheduled ideas are not in force.
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4. This patch adds no disk payload, no second store, no password, no new package, and no amount math. Scroll geometry may use float pixels; that is not a balance or fee.
- Current-code sample: `MwaSignTxScreen.kt` (`DeltaRow`, `signTxScrollbar`), `SignTxUi.kt` (`SignTxDelta.iconUrl`), `SignTxRun.kt` (`labelTokens`), `HomeAssetsScreen.kt` (`HoldingShield` default 26dp). Working tree already contains both tracks. That is not a design HIGH.
- **Verdict (round 1):** no open HIGH. The proposal is feasible. The design-review gate passes. Two MEDIUMs should be written into INDEX or HOW before implementation review treats them as closed.
- **Latest verdict (round 2, 2026-12-07):** no open HIGH. M1, M2, M3, L1, and L2 are closed because INDEX or HOW now contains the required sentence. L3 is closed because HOW points at the Decided rows. The proposal is feasible. The design gate passes.

## Load-bearing decisions

Reasoning keeps one metadata source (Mainnet Jupiter, same wrapped-SOL icon Home already uses, Devnet skips Jupiter) and draws the scrollbar on the viewport because a thumb inside `verticalScroll` would move with the content. Dropped alternatives are a local SOL bitmap, Devnet metadata, and a draggable thumb. Those match Out of scope.

Sign and sign-and-send share `SignTxBody`. Home assets, token detail, and the 0.21.0 failure sheet are unchanged. `HoldingShield` grows a `size` argument and Home does not pass it, so the 26dp asset shield stays.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

None.

### MEDIUM

#### M1 — Empty Jupiter symbol is only in HOW — **open**

INDEX Name locks the row only when Jupiter returns a symbol: name and symbol become that symbol, and the shortened mint is not appended on the first line. [`how.md`](./how.md) also sets name and symbol to `BurnerKeys.short` of the mint when the symbol is empty. Acceptance 1 only says "The symbol is one line."

Write this into Decided Name: "When the Jupiter symbol is empty, the first line is `BurnerKeys.short` of the mint, and the mint line still shows that same shortening plus copy."

#### M2 — Thumb drag is not specified against `verticalScroll` — **open**

Acceptance 3 and Decided Scrollbar say dragging the thumb does not scroll. HOW puts `signTxScrollbar` and `verticalScroll` on the same approval column and only says the indicator is drawn in viewport coordinates. A drag that starts on that paint still hits the scrolling column, so the thumb drag scrolls.

The main indicator path is fine. One sentence belongs in HOW: the right-edge strip (track width plus the 2dp inset) consumes the pointer and does not change `ScrollState`. Content drags outside that strip scroll as they do today.

#### M3 — Devnet icon and shield outcomes are not in acceptance — **open**

Decided Icon and Shield say Devnet does not call Jupiter, icons stay empty circles, and an SPL shield appears only when Jupiter marked the mint verified. Acceptance and the hand test cover Mainnet SOL plus one SPL mint only.

Add one hand-test sentence: on Devnet, SOL and SPL rows keep empty icon circles, SOL still shows the scoreless 18dp shield, and an SPL row shows the 18dp slot with no shield.

### LOW

| ID | Status | Item |
|----|--------|------|
| L1 | open | Track 1 "label native SOL from wrapped SOL" can be read as copying the wrapped mint onto the row. Decided Mint line says native SOL keeps an empty mint and no second line. HOW only copies `iconUrl`. Say Track 1 means the icon, and the symbol stays the existing `SOL` label. |
| L2 | open | 0.7.0's amount repeats the symbol. 0.21.1 sets 15sp, semibold, green or danger, and does not say whether the amount text still ends with the symbol. Lock "the 15sp amount is still the sign, the magnitude, and the symbol." |
| L3 | open | HOW does not repeat the INDEX paint numbers (14sp symbol, 15sp amount, 2dp row padding, 6dp gaps, 4dp track, 12% and 72% white, 2dp inset, 36dp minimum thumb). INDEX already locks them. HOW should point at that Decided row instead of leaving a second, thinner spec. |

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| 1. Mainnet SOL shows the wrapped-SOL icon and a scoreless shield. SPL shows that mint's Jupiter icon. Verified SPL shows shield and score. Symbol is one line. Amount is 15sp. | Yes, on a Mainnet approval with SOL and one verified SPL mint. | Empty-symbol first line is M1. Whether the 15sp text repeats the symbol is L2. |
| 2. SPL second line is the shortened mint plus copy of the full mint. Native SOL has no mint line. | Yes. Copy keys stay `accounts.copy` and `copy.copied`. | None. |
| 3. Tall content shows a viewport scrollbar that tracks offset. Fitting content draws none. Dragging the thumb does not scroll. | The first two clauses match HOW (`maxValue == 0` draws nothing; thumb uses scroll offset). | The drag clause is M2. |
| 4. Home asset shields stay 26dp. `versionCode` stays 1. | Yes. HOW: Home does not pass `size`. `versionName` becomes `0.21.1` only on ship. | None. |

Hand test is one device path (Mainnet, SOL plus one SPL, list long enough to scroll, then the fits case) plus `:app:testDebugUnitTest` and `:app:lintDebug`. INDEX states there is no new unit test. That is enough for a layout and icon-field patch. Devnet is M3.

## Current-code sample

Current code already follows the proposal on the sampled files. It does not contradict Decided.

- `SignTxDelta.iconUrl` exists. Mainnet `labelTokens` looks up row mints plus `HoldingIds.WRAPPED`. An empty mint copies only the wrapped-SOL `iconUrl` and keeps name and symbol `SOL`. An SPL hit sets name and symbol to the Jupiter symbol, or the shortened mint when that symbol is empty, and copies `iconUrl`, `verified`, and `organicScoreLabel`. Devnet leaves hits null.
- `DeltaRow` keeps an 18dp slot, draws `HoldingShield` for native SOL (no score) and for `verified` SPL (score), `TokenIcon` at 20dp (empty circle unless the URL is https), symbol at 14sp, mint line with `CopyIcon` at 14dp, amount at 15sp in `Ok` or `Danger`. The amount string still appends the symbol (L2).
- `signTxScrollbar` draws a 4dp track at 12% white and a thumb at 72% white, inset 2dp, minimum 36dp, hidden when `maxValue` is 0. It does not consume pointer input (M2).
- `HoldingShield` defaults to 26dp. Home's trust slot calls it with no size.
- Amounts in this path stay `BigInteger` digit strings. The patch does not write the pending approval to disk and does not add a store or a Gradle dependency.

No design HIGH from code that merely has not caught up. Here the code has caught up, including the M2 gap.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| M1 | MEDIUM | closed | INDEX Decided Name: "When that symbol is empty, the first line is `BurnerKeys.short` of the mint, and the mint line still shows that same shortening plus copy." HOW repeats the empty-symbol branch |
| M2 | MEDIUM | closed | HOW: a strip as wide as the 4dp track plus the 2dp inset consumes pointer events and does not change `ScrollState`. INDEX Decided Scrollbar has the same sentence |
| M3 | MEDIUM | closed | INDEX Acceptance 5: "On Devnet, SOL and SPL rows keep empty icon circles. SOL still shows the scoreless 18dp shield. An SPL row shows the 18dp slot with no shield." The hand test states the same outcome |
| L1 | LOW | closed | INDEX Track 1: native SOL keeps the symbol `SOL` and an empty mint, and takes its icon from wrapped SOL. HOW copies only `iconUrl` for an empty mint |
| L2 | LOW | closed | INDEX Decided Name: "The 15sp amount is still the sign, the magnitude, and the symbol" |
| L3 | LOW | closed | HOW: "Row type sizes, padding, and scrollbar paint are the Decided rows in the INDEX, not a second spec." |

## Round 2 — 2026-12-07

Reviewed again: INDEX, reasoning, how, HANDOFF. No code grade. Prior finding titles and IDs stay as written in round 1.

### Load-bearing decisions

Unchanged. One Mainnet Jupiter lookup, Devnet skips it, viewport scrollbar, Home shield stays 26dp. Dropped alternatives remain out of scope. This patch replaces the 0.7.0 expected-change row (`SYMBOL ·` short mint on one line) and leaves the 0.21.0 failure sheet alone.

### Contract check of round 1

Closed only where the contract contains the sentence. Code match was not used.

| ID | Result |
|----|--------|
| M1 | Closed. INDEX Name has the empty-symbol first line and the mint line. |
| M2 | Closed. HOW and INDEX Scrollbar say the right-edge strip consumes pointer events and does not change `ScrollState`. |
| M3 | Closed. Acceptance 5 and the hand test name the Devnet empty circles, the scoreless SOL shield, and the empty SPL slot. |
| L1 | Closed. Track 1 keeps symbol `SOL` and an empty mint, and takes the icon from wrapped SOL. |
| L2 | Closed. INDEX Name locks the 15sp amount as the sign, the magnitude, and the symbol. |
| L3 | Closed. HOW points at the INDEX Decided rows for paint numbers. |

### Findings (this round)

#### HIGH

None. No pending-approval disk write, no second rehydrate, no hard-coded password, no `Double` or `Float` amount math, no new Mobile Wallet Adapter method, no new package.

#### MEDIUM

None open.

#### LOW

None new. An unverified Mainnet SPL shield stays the Decided rule (18dp shield only when Jupiter marked the mint verified). Acceptance 1 already requires the verified case. That complement does not need another ID.

### Acceptance cross-check

Acceptance 1–5 and the hand test name a device path: Mainnet SOL plus one SPL mint, scroll and the edge-strip drag, the fits case, Home 26dp, `versionCode` 1, and Devnet empty icons with the SOL-only shield. `:app:testDebugUnitTest` and `:app:lintDebug` stay the named commands. No new unit test, as INDEX states.

### Verdict

**Proceed.** No open HIGH. Agreed MEDIUMs M1–M3 are written into the contract. The proposal is feasible. The design gate passes.

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| 1 | 2026-12-07 | Feasible. No HIGH. Gate passes. M1–M3 should be fixed in the contract. |
| 2 | 2026-12-07 | Feasible. No open HIGH. M1–M3, L1–L3 closed in INDEX or HOW. Design gate passes. |
