# Design review — 0.15.0 Airwave Wallet App

- Date: 2026-12-02 (Asia/Hong_Kong)
- Round: **initial**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](reasoning.md); [`how.md`](how.md); [`../HANDOFF.md`](../HANDOFF.md) records a draft proposal and no product code
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md)
- Current-code sample: `android/app/src/main/kotlin/com/airwave/wallet/holdings/BaseUnits.kt`, `JupiterMintMeta.kt`, `home/TokenSendRules.kt`, `home/ActivityMap.kt`, `ui/mwa/MwaSignTxScreen.kt`, `mwa/tx/SignTxRun.kt`, `solana/SolanaRpc.kt`, `solana/SolanaJsonRpc.kt`
- **Verdict:** open HIGH remains. The design gate does not pass. The proposal is feasible. Do not implement while INDEX status is `draft` or while H1 is open.

## Load-bearing decisions

`reasoning.md` names the approach: show Token-2022 Scaled UI Amount as `trunc(raw × multiplier) / 10^decimals` toward zero, parse a typed scaled amount with `floor(ui × 10^decimals / multiplier)`, and keep the transfer, the balance check, and the fee reserve in raw `BigInteger`. The multiplier is `BigDecimal`. A multiplier of exactly 1 is ignored. The map is fetched for holdings, enhanced activity, or a sign approval and is not a new store. A failed mint stays unscaled.

Dropped: a side-by-side raw line, a historical multiplier, private-balance scaling, SNS names, and the wallet-driven approval switch. No Gradle dependency. The phone frames do not gain a control.

Pending approvals stay in memory. The multiplier map for a refresh or an approval stays in memory. Native SOL and signature-list rows stay on the unscaled formatter. Mobile Wallet Adapter is already shipped; this version only relabels an SPL expected-change amount.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

#### H1 — The five shipped screens are not specified as phone frames — **open**

INDEX Layout says no new row, glyph, title, or button, and names the blocks that stay (`home-assets`, `token-detail`, `send`, `home-activity`, `approve-sign-tx`). It links `wallet-overall-v1.html`. Linking the HTML is not the spec. Decided does not copy, for each of those frames, how many rows or blocks and in what order, the title and subtitle (or equivalent) in the three locales this app ships, and which glyph. Vault, RPC, and amount-math sentences do not replace that. This version still ships those screens, because the quantity text on each of them changes.

Write this into Decided, taken from those phone frames (sample amounts in the HTML stay non-product):

- `home-assets`: account pill, section title, one asset row per holding (shield, icon, name, quantity, USD), then the 資產 / 活動 tabs. This version changes only the quantity and the USD text.
- `token-detail`: back, title, hero, 送出 when the account can sign, then the 數量 row and the 鑄造 row. This version changes only the 數量 value.
- `send`: back, title, 餘額, 數量 with 50% and 全部, 收款地址, 確認. This version changes the balance, the chip fills, and the Confirm parse.
- `home-activity`: section title 活動, then rows of kind, local time, detail, icons, and the Orb link. This version changes only a scaled amount inside an enhanced send, receive, or swap detail.
- `approve-sign-tx`: expected-change rows keep shield, icon, name, and the existing plus or minus. This version changes only the SPL amount text. Decline still returns the decline. The approval is not written to disk.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | open | Display says the scaled label keeps a leading minus when the raw delta is negative. Sign says the sign is the existing plus or minus. Activity send and receive lines already prefix `−` or `+` around a positive magnitude (`ActivityMap.detailFromLeg`). `SignTxDelta.raw` is the absolute digit string and `DeltaRow` adds `+` or `−` before `formatBaseUnits`. HOW Track 5 says “replace the amount text” and does not say the prefix stays outside the label. Following both sentences on the same string yields a doubled sign. |
| M2 | open | INDEX Where it shows and USD require the holdings sort key to use the same scaled quotient as the USD label, half-up to two decimal places. HOW Track 2 says “format the quantity and the USD total” and does not mention the sort key. A quantity-and-label change that still sorts on raw/`10^decimals` contradicts Decided. |
| M3 | open | Activity says the amount inside a send, receive, or swap leg uses the display rule, and that rule takes a raw integer. `ActivityMap.tokenLabel` prefers `rawTokenAmount.tokenAmount` as an integer and otherwise copies a decimal `tokenAmount` string. HOW Track 4 says “format token legs” and does not say which field is raw. Scaling a decimal UI string multiplies an amount that is not base units. |

Lock these sentences:

- M1: The scaled label is an unsigned magnitude. Activity and the sign-approval row keep the existing `+` or `−` prefix outside that label. The formatter’s leading minus applies only when a caller passes a negative raw and does not add its own sign.
- M2: HOW Track 2 formats the quantity, the USD label, and the USD sort key from the scaled quotient. A mint missing from the map keeps `BaseUnits` for all three.
- M3: An enhanced leg scales `rawTokenAmount.tokenAmount` integer digits only. A leg that has only a decimal `tokenAmount` stays unscaled. Native SOL legs stay lamports divided by `10^9`.

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | open | Fetch says `getAccountInfo` in chunks of 20. The existing `SolanaRpc.post` timeout is 15 seconds per HTTP call, and `SolanaJsonRpc.accountLookup` is one base64 `getAccountInfo`. One sentence should say a chunk is up to 20 `getAccountInfo` calls with `encoding` `jsonParsed`, each under that timeout, and that this is not `getMultipleAccounts`. Non-blocking. |

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `assembleDebug`, `testDebugUnitTest`, `lintDebug` from `android/` with Android Studio JBR | Yes | None |
| Home assets: scaled quantity matches the shared trim; USD uses that quantity; unscaled mint and native SOL stay on `formatBaseUnits` | Yes, once a device holds one scaled mint and one unscaled mint | The hand-test does not name the row chrome. H1 |
| Token detail shows that quantity; Send balance, 50%, and Max show the scaled labels of the raw, half raw, and full raw; Confirm’s token amount is the floored raw | Yes | Chip text that scales to `0` while half raw is still greater than zero is enabled by the 50% rule and then rejected as zero. The main path with a multiplier other than 1 still has a positive label. Non-blocking |
| Mainnet enhanced activity scales send, receive, or swap lines; a signature-list row on another cluster stays unscaled | Yes, after M3 names the raw field | M3 |
| MWA sign approval shows the scaled SPL amount; native SOL stays in lamports; decline returns the decline; the approval is not written to disk | Yes, after M1 separates prefix and magnitude | M1. Chrome of the expected-change row is H1 |
| Unit tests: timestamp picks `newMultiplier` or `multiplier`; multiplier `1` and a failed mint omit scaling; display truncates toward zero; parse floors and rejects zero; USD uses the scaled quotient; activity and a sign delta keep the minus sign | Yes | The minus-sign case must match the M1 sentence, or the test and the sign row disagree |

## Current-code sample

Current code not yet doing this version is not a design HIGH.

`BaseUnits.formatBaseUnits` and `usdLabel` divide raw by `10^decimals`. `usdLabel` multiplies the Jupiter `usdPrice` string with `BigDecimal` and half-up to two places. `TokenSendRules.parseAmount` shifts digits by `decimals` and does not divide by a multiplier. `ActivityMap` formats `rawTokenAmount` with `formatUnits`, or copies a decimal `tokenAmount`. `SignTxRun.deltas` stores an absolute raw plus `positive`. `MwaSignTxScreen` prefixes `+` or `−`. `SolanaRpc.post` times out at 15 seconds. `SolanaJsonRpc.accountLookup` calls `getAccountInfo` with `encoding` `base64`, so the parsed extension is not available on that method. Holdings rows are in memory. No second multiplier file is present. No hardcoded password is involved. This version does not schedule a new Mobile Wallet Adapter path or optional AI.

`HeliusHoldings` drops a row whose raw is 0 or whose decimals are 0 before any scaled label exists. The proposal omits a holdings row whose scaled label is `0`. It does not say to start showing decimals of 0. That filter is existing behavior, not a design HIGH.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | open | — |
| M1 | MEDIUM | open | — |
| M2 | MEDIUM | open | — |
| M3 | MEDIUM | open | — |
| L1 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-12-02 | Open H1, M1, M2, M3. L1 is non-blocking. The design gate does not pass. The proposal is feasible. |

## Waiver

None.

---

# Design review — 0.15.0 Airwave Wallet App

- Date: 2026-12-02 (Asia/Hong_Kong)
- Round: **re-review 2**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](reasoning.md); [`how.md`](how.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md)
- Current-code sample: same anchors as the initial round (`BaseUnits.kt`, `TokenSendRules.kt`, `ActivityMap.kt`, `MwaSignTxScreen.kt`, `SignTxRun.kt`, `SolanaRpc.kt`, `SolanaJsonRpc.kt`)
- **Verdict:** no open HIGH. The design gate passes. The proposal is feasible. INDEX status is still `draft`; this file does not change it.

## Load-bearing decisions

Unchanged from the initial round, and now locked in INDEX. Display is an unsigned magnitude: absolute raw times the current multiplier, truncated toward zero, then divided by `10^decimals` toward zero. Parse is `floor(ui × 10^decimals / multiplier)` into a raw `BigInteger`. `BigDecimal` is the named decimal type. A multiplier of exactly 1 is absent. The map is memory for one refresh or one approval. Phone frames keep shipped chrome and change only the named quantity strings. Activity scales integer `rawTokenAmount.tokenAmount` only. The sign row keeps `+` or `−` outside the magnitude and does not write the approval to disk.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

None open. H1 is closed.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | closed | INDEX Display, Activity, and Sign, plus HOW Tracks 4 and 5, say the scaled label is an unsigned magnitude and the existing `+` or `−` stays outside it. |
| M2 | closed | HOW Track 2 formats the quantity, the USD label, and the USD sort key from the scaled quotient, and a missing mint uses `BaseUnits` for all three. INDEX USD matches. |
| M3 | closed | INDEX Activity and HOW Track 4 scale only integer `rawTokenAmount.tokenAmount`. A decimal-only `tokenAmount` stays unscaled. Native SOL stays lamports divided by `10^9`. |

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | closed | INDEX Fetch states chunks of up to 20 separate `getAccountInfo` calls with `encoding` `jsonParsed`, each under the existing `SolanaRpc` 15-second timeout, and that this is not `getMultipleAccounts`. |
| L2 | open | Non-blocking. INDEX Send disables 50% only when half the raw is not greater than zero. The chip can still fill a scaled label of `0` when that half is positive and the display truncates to zero. Confirm then rejects zero. The main path with a multiplier other than 1 and a balance that survives truncation stays positive. |

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `assembleDebug`, `testDebugUnitTest`, `lintDebug` from `android/` with Android Studio JBR | Yes | None |
| Home assets quantity, USD, unscaled mint, and native SOL | Yes. Decided `Home assets` names the pill, section title, shield, icon, name, quantity, USD, and tabs | None |
| Token detail quantity; Send balance, 50%, Max, and floored Confirm raw | Yes. Decided `Token detail` and `Send` name the rows and buttons | L2 for a truncated-to-zero chip. Not a gate failure |
| Mainnet enhanced activity versus an unscaled signature-list row | Yes. The raw field is named | None |
| MWA scaled SPL amount, unscaled SOL, decline, approval not on disk | Yes. Decided `Sign approval` names the row prefix, fee, disclosure, and buttons | None |
| Unit tests for timestamp, multiplier `1`, failed mint, truncation, floor, USD, and the minus sign | Yes. The minus sign is the prefix outside the magnitude | None |

## Current-code sample

Current code not yet doing this version is not a design HIGH. The anchors still divide by `10^decimals` only, parse without a multiplier, and call `getAccountInfo` with `encoding` `base64`. No second multiplier store and no hardcoded password. Pending MWA approval stays off disk in the proposal. Optional AI is the shipped card, not a new analysis path.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | closed | INDEX Home assets, Token detail, Send, Home activity, Sign approval |
| M1 | MEDIUM | closed | INDEX Display, Activity, Sign; HOW Tracks 4 and 5 |
| M2 | MEDIUM | closed | HOW Track 2; INDEX USD |
| M3 | MEDIUM | closed | INDEX Activity; HOW Track 4 |
| L1 | LOW | closed | INDEX Fetch |
| L2 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-12-02 | Open H1, M1, M2, M3. L1 non-blocking. Gate did not pass. Proposal feasible. |
| re-review 2 | 2026-12-02 | H1, M1, M2, M3, and L1 are written into the contract. No open HIGH. L2 is non-blocking. The design gate passes. The proposal is feasible. |

## Waiver

None.
