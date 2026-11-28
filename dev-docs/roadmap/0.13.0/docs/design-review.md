# Design review — 0.13.0 Airwave Wallet App

- Date: 2026-11-27 (Asia/Hong_Kong)
- Round: **2** (initial round kept below; finding titles unchanged)
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](./reasoning.md); [`how.md`](./how.md). No `HANDOFF.md`.
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md)
- Phone frames: [`../../../design-demos/wallet-overall-v1.html`](../../../design-demos/wallet-overall-v1.html) `#send` and `#send-pick-address`
- Previous: [`../../0.12.0/INDEX.md`](../../0.12.0/INDEX.md) (shipped token detail; Send does not navigate). Approval and submit stay [`../../0.7.0/INDEX.md`](../../0.7.0/INDEX.md) and [`../../0.9.0/INDEX.md`](../../0.9.0/INDEX.md) except where 0.13.0 says the request is in-wallet. Backlog and the Chrome extension are not this contract.
- Current-code sample: `TokenDetailScreen`, `tokenDetailShowsSend`, `HomeDestination`, `SignTxBody`, `SignTxMath`, `BaseUnits`, `BurnerKeys.short`, `settings.defaultPriorityFeeLamports`
- **Verdict (round 2):** proceed. No open HIGH. The design-review gate passes. The proposal is feasible. M1–M4 are closed in INDEX and HOW. L1 stays open and does not block. The initial-round verdict is in Prior rounds.

## Load-bearing decisions

Reasoning keeps one in-wallet form, an in-memory unsigned version-1 transfer, the existing approval chrome, and submit-and-confirm. It drops a saved address book, private send, scaled UI amounts, a new Activity, a new Gradle dependency, and any Mobile Wallet Adapter change. Pending bytes stay in memory and process death drops them. Amounts stay `BigInteger`. That matches the architecture bans, except the v1 budget sentence in H1, which does not match 0.7.0.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

#### H1 — v1 compute budget cites a 0.7.0 fill that 0.7.0 refuses — **open**

INDEX Build says compute-unit limit and loaded-accounts data size "are filled the same way 0.7.0 fills a missing v1 budget after one simulation." 0.7.0 Decided "Budget, v1" says the opposite: do not fill a missing compute-unit limit and do not fill loaded-accounts data size. The only v1 fill in 0.7.0 is a missing priority fee of 5000 lamports. The `ceil(unitsConsumed × 11 / 10)` and `ceil(sum × 5 / 4)` ceilings in 0.7.0 are the legacy and v0 limit estimate (`SignTxMath.suggestLimit` and `staticLimit`), not a loaded-accounts data-size field. HOW Track B repeats the same pointer. An implementer cannot both fill those two v1 fields and follow 0.7.0's v1 rule.

Write into the INDEX Build row (and mirror it in HOW Track B): This in-wallet transfer does not follow 0.7.0's "do not fill" rule for v1 compute-unit limit. After one simulation of the provisional message, write the compute-unit limit with `SignTxMath.suggestLimit` (`ceil(unitsConsumed × 11 / 10)`, clamped to 1 through 1,400,000). Do not write a loaded-accounts data size in this version. The priority fee is the stored `defaultPriorityFeeLamports` parsed as `BigInteger`, not a second 5000 invented at build time. Integer math only.

#### H2 — Choose-address rows and the book glyph are not locked to the phone frame — **open**

`#send-pick-address` draws two tabs, and each sample row is a stroked 16dp circle (`.dot`), a title, and a dim 4 + ellipsis + 4 subtitle. The first sample row uses the accent selected circle. INDEX Pick address says only "account name and the shortened address," does not name the circle, does not name the 4 + ellipsis + 4 rule, and does not say which tab is selected when the page opens. The frame shows the address-book tab selected; this version's address-book tab is the empty line, so the selected tab has to be chosen in Decided. `#send` draws the book control with paths `M4 19.5A2.5 2.5 0 0 1 6.5 17H20` and `M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z` and aria-label 選擇地址. INDEX names "a book icon" and sets the content description to `addressCards.open` (地址簿) without saying the frame aria is overridden. The Bob and demo rows are sample data; the empty address-book tab is already decided and is not this finding.

Write into the INDEX Form and Pick address rows: The book control is that two-path stroke icon, 44dp hit target, content description `addressCards.pick` (Choose address / 選擇地址 / 选择地址), and it pushes `SendPickAddress`. On open, the wallet tab is selected. Each wallet row is one card: a 16dp circle with a 2dp stroke, then the account name, then the address shortened with `BurnerKeys.short` (four characters, an ellipsis, four characters). No row is pre-selected, because the tap writes the address and pops. The address-book tab is the empty sentence already in Copy.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | **open** | Approval says the fee card matches 0.7.0. That card's Apply rewrites the in-memory working copy, including the v1 priority fee, after Build has already checked `raw` against 5000 plus the stored priority fee. HOW never says whether this in-wallet screen offers Apply, or whether a higher fee is checked again before submit. Lock one sentence: this screen does not offer Apply, and the fee shown is the fee baked into the unsigned bytes. |
| M2 | **open** | Build shows "the error under the fields" and adds rent for a 165-byte token account, with no copy key and no RPC. Lock the rent read as `getMinimumBalanceForRentExemption` for 165 bytes, parsed as `BigInteger`, and add one short failure sentence (English, Traditional Chinese, Simplified Chinese) for over-balance, SOL reserve, rent, and a row with no `tokenProgram`. |
| M3 | **open** | The wallet tab lists every local account except the active one. A vault with only the active account has no row and no empty sentence. The address-book empty line does not cover that tab. Add one short empty sentence for the wallet tab. |
| M4 | **open** | Hand-test items 1–4 never walk `50%`, Max, the SOL reserve, a token transfer that creates the recipient account, or the under-field error. Add one hand-test step for Max on SOL (field equals raw minus 5000 minus the stored priority fee) and one for a token Confirm that stays on the form when the amount does not fit. |

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | **open** | Pick address says a tap "clears any picked label," and HOW stores an optional picked account id. The form has no label for that id. Say the tap writes the address only, and drop the label. |
| L2 | **open** | Build says the fee payer is "the active signing address." 0.12.0 already shows Send for a combined account only when the current-wallet address can sign. Name that same address as the fee payer. |

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug` from `android/` | Yes | None. The command is one path. |
| Hand-test 1: SOL send page chrome, Confirm disabled, Back | Yes, after H2 locks the book control | Book glyph and accessible name are not locked (H2). |
| Hand-test 2: Choose address, wallet rows, empty address book | Yes, after H2 | Row circle, shortening, and the selected tab are not locked (H2). Empty wallet tab is M3. |
| Hand-test 3: Airwave approval, Reject keeps the draft, Approve confirms, process death drops the pending send | Yes | Fee Apply can change the fee after the reserve check (M1). |
| Hand-test 4: token program transfer, watch account has no Send, MWA unchanged | Partly | The token path does not say what the screen shows when the recipient account is missing or the amount does not fit (M2, M4). |
| Unit tests: parse, half, max, SOL reserve, Confirm enabled, `BigInteger`, no live key | Yes | None at design level. |

## Current-code sample

Current code not yet doing this version is not a design HIGH.

`TokenDetailScreen` shows Send and the click handler does not navigate. That matches 0.12.0. `HomeDestination` has no `TokenSend` or `SendPickAddress`. `BaseUnits.halfTowardZero` and `formatBaseUnits` already use `BigInteger` and digit strings, with no thousands separator. `BurnerKeys.short` is four characters, an ellipsis, and four characters. `settings.defaultPriorityFeeLamports` is a string defaulting to `5000`.

`SignTxBody` takes a `WalletOperationRequest` and an `MwaSession`, and the approval actions call the session approve and reject path. 0.13.0 shows that body on the home stack and does not offer an MWA request. The layout can be reused; the MWA session call cannot be the in-wallet Approve. `SignTxMath` does not fill a v1 loaded-accounts data size. That matches H1: the INDEX cannot point at 0.7.0 for that fill.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | closed | INDEX Build; HOW Track B step 4 |
| H2 | HIGH | closed | INDEX Form, Pick address, Copy; HOW Track A step 4 |
| M1 | MEDIUM | closed | INDEX Approval; HOW Track C step 1 |
| M2 | MEDIUM | closed | INDEX Build and Copy; HOW Track B steps 3–4 |
| M3 | MEDIUM | closed | INDEX Pick address and Copy; hand-test 2 |
| M4 | MEDIUM | closed | INDEX hand-test 1 and 3 |
| L1 | LOW | open | — |
| L2 | LOW | closed | INDEX Build: fee payer is the active signing address |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-11-27 | Open HIGH: H1, H2. Gate does not pass. Proposal is feasible. |
| 2 | 2026-11-27 | No open HIGH. M1–M4 closed. Gate passes. Proposal is feasible. L1 stays open. |

## Round 2

- Date: 2026-11-27 (Asia/Hong_Kong)
- Compared: current INDEX, reasoning, and how against the initial findings and phone frames `#send` and `#send-pick-address`.
- **Verdict:** proceed. No open HIGH. The design-review gate passes. The proposal is feasible. No MEDIUM remains that should be fixed before implementation.

### Re-check

| ID | Round 2 |
|----|---------|
| H1 | Closed. INDEX Build states this transfer does not follow 0.7.0's empty v1 compute-unit limit, writes the limit with `SignTxMath.suggestLimit` (`ceil(unitsConsumed × 11 / 10)`, clamped from 1 through 1,400,000), writes no loaded-accounts data size, and takes the priority fee from stored `defaultPriorityFeeLamports` as `BigInteger`. HOW Track B step 4 repeats that rule. |
| H2 | Closed. The book control is the two frame paths, a 44dp target, content description `addressCards.pick` (Choose address / 選擇地址 / 选择地址), and it pushes `SendPickAddress`. On open the wallet tab is selected. Each wallet row is a 16dp circle with a 2dp stroke, the account name, and `BurnerKeys.short`. No row is pre-selected. The address-book tab stays the empty line. The frame's selected address-book tab and the accent circle on Bob are sample chrome; Decided overrides both on purpose. |
| M1 | Closed. Approval and HOW Track C say this screen does not offer Apply, and the fee shown is the fee already in the unsigned bytes. |
| M2 | Closed. Rent is `getMinimumBalanceForRentExemption` for 165 bytes as `BigInteger`. Over-balance, the SOL reserve, and rent use `send.buildFailed`. A non-native row with no `tokenProgram` uses `send.unsupported`. Both strings are in Copy in three locales. |
| M3 | Closed. An empty wallet tab shows `send.pickNone` (No other wallets / 沒有其他錢包 / 没有其他钱包). Hand-test 2 walks that vault. |
| M4 | Closed. Hand-test 1 checks Max on SOL (raw minus 5000 minus the stored priority fee). Hand-test 3 keeps an over-balance token Confirm on the form with `send.buildFailed` and does not open approval. |
| L1 | Still open. INDEX now says the tap writes the address only. HOW Track A step 3 still keeps an optional picked account id, and no row shows that id. |
| L2 | Closed. Build names the fee payer as the active signing address, the same address 0.12.0 already requires before Send is shown. |

### Screen spec

`#send` is one sub-page: back, centered title, balance label and value, amount with placeholder `0` and chips `50%` and Max, recipient with placeholder and the book glyph, sticky Confirm. INDEX Form and Copy match that order. The muted overflow on the frame is named and is not drawn. `#send-pick-address` is back, centered Choose address, no overflow, two tabs, then circle plus name plus shortened address. The empty wallet sentence is in Decided. The balance label in Copy includes a colon (`Balance:` / `餘額:` / `余额:`) and the frame's label is `餘額` without one. The Copy table is the locked string.

### Load-bearing decisions

Reasoning still names one in-wallet form, an in-memory version-1 transfer, no Apply, a compute-unit limit from one simulation, no loaded-accounts data size, and the dropped address book, private send, scaled UI amounts, new Activity, new dependency, and MWA change. That matches INDEX. Pending bytes stay in memory. Amounts stay `BigInteger`. No architecture ban is open.

### Acceptance

Hand-test items 1–5 name the chrome, the selected wallet tab, the circle and four-plus-four address, Max, the under-field error, approval without Apply, Reject, process death, and the watch account. The Gradle command is one path. Unit tests cover parse, half, max, the SOL reserve, and Confirm. Nothing in acceptance is "and so on."

### Waiver

None. L1 does not block the gate.
