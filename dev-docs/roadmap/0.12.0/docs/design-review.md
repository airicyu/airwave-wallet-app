# Design review — 0.12.0 Airwave Wallet App

- Date: 2026-11-21 (Asia/Hong_Kong)
- Round: **2** (initial round kept below; its finding titles are unchanged)
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](./reasoning.md); [`how.md`](./how.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md)
- Phone frame: [`../../../design-demos/wallet-overall-v1.html`](../../../design-demos/wallet-overall-v1.html) `#token-detail` and `data-screen="token-detail"` remark
- Previous: [`../../0.11.0/INDEX.md`](../../0.11.0/INDEX.md) (shipped). Backlog and the Chrome extension are not this contract.
- Current-code sample: `HomeDestination`, `WalletModel.push` / `homeStack`, `HomeShell`, `SubTopBar`, `HomeAssetsScreen.TokenRow` / `TokenIcon`, `HoldingsModel.start`, `HoldingIds`, `ic_stroke_back`, `ic_kebab`
- **Verdict (round 2):** gate passed. No open HIGH. H1, M1, M2, M3, L1, L2, and L3 are written into INDEX and HOW. The proposal is feasible. Proceed to implementation.

## Load-bearing decisions

Reasoning keeps one in-memory holding, draws Send without a send flow, and drops a second fetch, USD, the shield, an overflow menu, and any submit path. That matches INDEX Not-this-version and the architecture bans (no pending approval on disk, no second store, no `double`, no new package, no AI or MWA on this path).

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

#### H1 — More and back must match the token-detail frame, and More must not open the menu — **open**

HOW Track A step 4 says to reuse `SubTopBar` patterns. `SubTopBar` draws Material `Icons.AutoMirrored.Filled.ArrowBack`, and when `showMenu` stays at its default it sets `menuOpen` from the trailing icon. The `#token-detail` frame draws the stroke chevron (`ic_stroke_back`, path `M15 18l-6-6 6-6`) and a muted vertical three-dot (`ic_kebab`). INDEX says those taps do nothing, and Not-this-version says the overflow does not open a menu. Reusing `SubTopBar` as it exists contradicts the frame and that decision. `assembleDebug` can still pass.

Write into the INDEX Screen row (and mirror it in HOW Track A): The back control is the existing `ic_stroke_back` vector, 44dp hit target, content description `menu.back`, and it pops to Home. The overflow control is the existing `ic_kebab` vector, muted, 44dp hit target, content description `tokenDetail.more`, and its click handler is empty. It does not set `menuOpen` and does not push another destination. Do not use `SubTopBar`'s Material back icon or its menu button for this page.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | **open** | HOW says any missing row pops the page. `HoldingsModel.start` replaces the snapshot with an empty `Loading` snapshot before the next rows arrive. INDEX pops only when a refresh's resulting snapshot drops that id. A refresh that still contains the id would pop the page if the screen treats `Loading` as "no row". HOW should pop only when the phase is Ready, Idle, Failed, Guide, or Skipped and that id is absent. `Loading` keeps the page. |
| M2 | **open** | HOW says the home stack stores the holding id beside `TokenDetail` and that a new push replaces any previous detail id, but it never names the field. `homeStack` is `List<HomeDestination>` and `push` takes only the enum. Name one in-memory field on `WalletModel` (not preferences, not a file), set it in the assets-row push, clear it on pop and on lock, and add the `HomeShell` branch to `TokenDetailScreen`. Kotlin exhaustiveness will not compile without that branch; the id still has nowhere to live until the field is named. |
| M3 | **open** | `TokenIcon` is `private` in `HomeAssetsScreen.kt` and hard-codes 40dp. The detail hero needs the same empty slot at 64dp. HOW should say to lift that composable to `internal` with a size argument (40dp on the row, 64dp on the hero) instead of a second icon path. |

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | **open** | The remark line "hero 數量" does not match the drawn frame. The frame's hero text is the token name (`Solana` in the sample); the amount sits in the first meta row. INDEX matches the pixels. Do not move the amount into the hero. |
| L2 | **open** | Acceptance unit tests say the native row maps to the Native mint label. HOW tests the key `tokenDetail.native` and leaves formatting to the screen. Device acceptance item 1 still checks the label. State that the unit test asserts the key, and the hand-test asserts the localized label. |
| L3 | **open** | The acceptance preamble names a Windows Android Studio JBR path. The Gradle command itself is the check. |

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `assembleDebug`, `testDebugUnitTest`, `lintDebug` from `android/` | Yes | L3 path note only |
| SOL row: title, back, 64dp icon or empty slot, name again, Send, Amount equal to the assets row, Mint Native; Send and More stay; Back returns | Yes, after H1 names the glyphs | H1 chrome |
| Token row: name, formatted amount and symbol, Mint equals mint id; watch account can open; no sign or send flow | Yes | None |
| Assets, activity, accounts, and MWA still match 0.11.0; process death does not restore the page | Yes | M1 if a refresh clears rows first |
| Unit tests: native → Native label, non-native → id, `BigInteger` raw units, no live key | Yes | L2 key vs label |

## Current-code sample

Current code does not implement 0.12.0. That is not a design HIGH.

- `HomeDestination` has no `TokenDetail`. `WalletModel.homeStack` stores only the enum. `HomeShell` switches on that enum. Asset `TokenRow` is not clickable.
- `SubTopBar` uses a Material back icon and can open the home menu. `ic_stroke_back` and `ic_kebab` already exist and match the frame paths; MWA and account screens use them. H1 is the contract pointing at `SubTopBar` instead of those vectors.
- `HoldingsModel.start` publishes an empty `Loading` snapshot, then the fetched rows. Amounts are already `BigInteger` through `BaseUnits.formatBaseUnits`. `HoldingIds.NATIVE` is `native-sol`. The snapshot stays in memory. Lock calls `holdings.clear()` and leaves Home. No second store and no pending-approval write are proposed.
- `TokenIcon` is private at 40dp (M3).

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | open | — |
| M1 | MEDIUM | open | — |
| M2 | MEDIUM | open | — |
| M3 | MEDIUM | open | — |
| L1 | LOW | open | — |
| L2 | LOW | open | — |
| L3 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-11-21 | Gate not passed. H1 open. Proposal feasible after H1. |
| 2 | 2026-11-21 | Gate passed. Prior IDs closed in INDEX and HOW. No new findings. |

## Round 2 — 2026-11-21

- Date: 2026-11-21 (Asia/Hong_Kong)
- Baseline: decided sentences and acceptance in INDEX; reasoning; how; HANDOFF. Phone frame `#token-detail` (pixels) over the remark line. Previous version 0.11.0 is shipped and stays in place. Backlog is ideas, not this contract.
- Verdict: **gate passed.** No open HIGH. No new IDs. The proposal is feasible.

### Findings

No new HIGH, MEDIUM, or LOW. Prior titles kept. Each item marked open in round 1 is now written into the contract.

| ID | Title (unchanged) | Status | Where it closed |
|----|-------------------|--------|-----------------|
| H1 | More and back must match the token-detail frame, and More must not open the menu | **closed** | INDEX Screen: `ic_stroke_back`, `ic_kebab`, empty overflow handler, no `menuOpen`, do not use `SubTopBar`. HOW Track A step 4 mirrors that. |
| M1 | Loading must keep the page | **closed** | INDEX Row and HOW Track A step 3: Loading keeps the page; pop only for Ready, Idle, Failed, Guide, or Skipped when the id is absent. |
| M2 | Name `tokenDetailId` and the `HomeShell` branch | **closed** | INDEX Id and HOW Track A step 1: nullable in-memory `WalletModel.tokenDetailId`, set on the assets-row push, cleared on `pop` and `lock`, `HomeShell` → `TokenDetailScreen`. |
| M3 | One `TokenIcon` with a size | **closed** | INDEX Screen and HOW Track A step 2: lift to `internal`, 40dp on the row, 64dp on the hero. |
| L1 | Do not move the amount into the hero | **closed** | INDEX Screen: hero text is the name; the amount stays in the first meta row. The demo remark still says "hero 數量"; the drawn frame and INDEX match each other. |
| L2 | Unit test asserts the key; hand-test asserts the label | **closed** | INDEX acceptance and HOW Track B step 2. |
| L3 | JBR path is an example | **closed** | INDEX acceptance: the Gradle command is the check; the Windows path is an example. |

The `#token-detail` frame is a sub-top row (stroke chevron, centered name, muted kebab), a 64px icon, the name again, a stroke Send control, then Amount and Mint. INDEX names those glyphs, the 44dp targets, the copy keys, and the empty Send and More handlers. No USD, shield, or third row. Send frames stay out of scope.

Architecture bans hold. `tokenDetailId` and the holdings snapshot stay in memory. There is no second store, no pending-approval write, no hardcoded password, no plaintext key, and no `double` on the amount. MWA, dApp deep links, and AI are not this path. Tracks A and B are ordered. HANDOFF waits for this gate, then Track A then Track B.

### Acceptance cross-check

| Acceptance sentence | Testable | Gap |
|---------------------|----------|-----|
| Gradle `assembleDebug`, `testDebugUnitTest`, `lintDebug` from `android/` | Yes | None. JBR path is an example (L3 closed). |
| SOL row: title, back, 64dp icon or empty slot, name again, Send, Amount equal to the assets row, Mint Native; Send and More stay; Back returns | Yes | H1 chrome is now named. |
| Token row: name, formatted amount and symbol, Mint equals mint id; watch account can open; no sign or send flow | Yes | None |
| Assets, activity, accounts, and MWA still match 0.11.0; process death does not restore the page | Yes | Loading no longer pops the page (M1 closed). |
| Unit tests: native key `tokenDetail.native`, non-native id, `BigInteger` raw units, no live key; hand-test checks the localized Native label | Yes | L2 closed. |

### Current-code sample

Current code does not implement 0.12.0. That is not a design HIGH.

- `HomeDestination` has no `TokenDetail`. `WalletModel.homeStack` stores only the enum. `push` takes the enum. HOW now names `tokenDetailId` and the `HomeShell` branch (M2 closed in the contract).
- `SubTopBar` still uses a Material back icon and can set `menuOpen`. HOW says not to call it and to draw `ic_stroke_back` and `ic_kebab` (H1 closed in the contract).
- `HoldingsModel.start` still publishes an empty Loading snapshot before rows. The contract now keeps the page during Loading.
- `TokenIcon` is still private at 40dp. HOW says to lift it with a size argument.
- Amounts stay `BigInteger` through `BaseUnits.formatBaseUnits`. `HoldingIds.NATIVE` is `native-sol`. Lock clears holdings and leaves Home.

### Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | closed | INDEX Screen; HOW Track A step 4 |
| M1 | MEDIUM | closed | INDEX Row; HOW Track A step 3 |
| M2 | MEDIUM | closed | INDEX Id; HOW Track A step 1 |
| M3 | MEDIUM | closed | INDEX Screen; HOW Track A step 2 |
| L1 | LOW | closed | INDEX Screen |
| L2 | LOW | closed | INDEX acceptance; HOW Track B step 2 |
| L3 | LOW | closed | INDEX acceptance |

### Prior-round summary

Round 1 (2026-11-21) stopped on H1 and left M1, M2, M3, L1, L2, and L3 open. Round 2 rechecked those sentences in the current INDEX and HOW. All seven are present. Nothing from round 1 was renumbered. No new finding.
