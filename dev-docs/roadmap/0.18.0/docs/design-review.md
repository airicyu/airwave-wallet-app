# Design review — 0.18.0 Airwave Wallet App

- Date: 2026-12-05 (Asia/Hong_Kong)
- Round: **initial**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](reasoning.md); [`how.md`](how.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) sections 4 and 8
- Previous contract sampled: [0.17.0](../../0.17.0/INDEX.md) (shipped; address book). Activity source and row chrome: [0.11.0](../../0.11.0/INDEX.md). Idea file removed on ship
- Current-code sample: `ActivityModel.kt`, `ActivityFetch.kt`, `ActivityMap.kt`, `HomeActivityScreen.kt`
- **Verdict:** no open HIGH. The review gate passes. The proposal is feasible. Three MEDIUM gaps should be written into the contract before implementation so HOW, the unit-test sentence, and the caller of the merge function match the decided sentences.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

None.

### MEDIUM

| ID | Status | Basis |
|----|--------|-------|
| M1 | **open** | INDEX Reset drops the list when the user leaves the Activity tab and comes back, or when the active account, cluster, RPC URL, or Helius field changes, and a stale older response must not replace the current list. HOW Track 2 only says a stale generation does not write. It never says those resets. One HOW sentence should name the same reset triggers and that the next load is a first page with no `before`. |
| M2 | **open** | Decided First page: a first-page failure replaces the list with `error.activityLoad`. HOW: that result is the error phase and no rows. The acceptance unit-test line only says a first-page failure does not append. A test that keeps the previous rows would pass that wording and miss the decided sentence. Change the acceptance line to: a first-page failure returns the error phase and no rows. |
| M3 | **open** | INDEX Files: the screen and `ActivityModel` both call the pure merge function. HOW: only `ActivityModel` applies it; the screen asks for the next page and draws the model. Two callers can keep two lists. Lock this sentence in INDEX Files and HOW: `ActivityModel` is the only caller of the merge function; the list composable does not merge rows. |

### LOW

| ID | Status | Basis |
|----|--------|-------|
| L1 | **open** | GUIDELINES section 6 asks for an Out of scope section. This INDEX titles that table Not this version. The rows are present. Rename when the contract is next edited. |
| L2 | **open** | `wallet-overall-v1.html` remark for `home-activity` still says kind colors (green in, red out) stay. This INDEX keeps the 0.11.0 row chrome, and 0.11.0 says kind titles are not green or red. The INDEX sentence wins. A pointer that the remark is not the color contract would stop a later edit from following the remark. |
| L3 | **open** | The screen paragraph requires the 18dp indicator, content description `activity.loadingOlder`, under the list while an older page loads. Acceptance items 1–4 and HOW step 5 never ask the hand-test to see that indicator. Add it to item 2 and to the capture list. |

## Load-bearing decisions

Reasoning names the approach (append the next page of 20 when the list bottom is visible; stop when the page is short or adds nothing) and the dropped alternatives (larger page, Load more button, history file, one timeline for every member of a combined account). That matches Not this version. No Gradle dependency and no new catalog key. Rows stay in memory on the home session, which matches the standing store and custody bans. This version does not touch amounts, pending approvals, or request broadcast.

The paging rule matches 0.11.0 (same source, `before` = last non-empty signature in the JSON array, no Helius-to-signature-list fallback, in-memory rows). 0.18.0 does not run a second history path. The leave-and-reenter retry after `error.activityOlderLoad` is now an INDEX sentence; 0.11.0 acceptance only required keeping the rows and showing that string.

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `:app:testDebugUnitTest` and `:app:lintDebug` from `android/` | Yes | None |
| Open Activity: at most 20 rows, 0.11.0 chrome, sentinel is not a button | Yes, on one emulator, devnet account with more than 20 signatures, no key or address in the repo | None |
| Scroll until the bottom enters the list appends older rows; a page shorter than 20 does not request another page | Yes | Does not require the 18dp `activity.loadingOlder` indicator (L3) |
| Failed older page keeps rows and shows Couldn't load older activity; staying at the bottom does not request again; leaving and scrolling back does | Yes | The failure method is the tester's (for example radio off). Not a contract hole |
| Switching the active account replaces the list with a new first page; locking and killing the process does not restore the previous rows without a new load | Yes | HOW does not repeat the reset (M1). Lock and process death are both named |
| Unit tests: full page sets another page; short page does not; full page of signatures already on screen stops; failed later page keeps previous rows and the same cursor; first-page failure does not append | Yes, no network | First-page wording is weaker than Decided and HOW (M2) |

## Current-code sample

Current behavior that already matches the proposal is not a design HIGH. `ActivityFetch.page` already takes `before` and uses limit 20 with a 20-second timeout. `ActivityMap.mapArray` sets the cursor to the last non-empty signature and records raw array length. `ActivityModel.start` already appends signatures that are not on screen, sets `hasMore` from raw count 20, keeps rows and the cursor on an older-page failure (`needLeave`), and ignores a stale generation. `HomeActivityScreen` already places an 18dp progress indicator (`activity.loadingOlder`) or `error.activityOlderLoad` in a list item under the rows, and `LaunchedEffect` on address, cluster, RPC URL, and Helius field calls `enter`. `WalletModel.lock` calls `activity.clear()`.

What the proposal still adds, and the code does not yet have: a pure merge function beside the mapper, and unit tests for the five merge cases. The merge still sits inside `ActivityModel.start`. That is unfinished work for this version, not a conflict.

No sampled path writes the activity list to the vault, to preferences, or to a second file. Backlog web-wallet paging and the Chrome extension are not this contract.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| M1 | MEDIUM | open | — |
| M2 | MEDIUM | open | — |
| M3 | MEDIUM | open | — |
| L1 | LOW | open | — |
| L2 | LOW | open | — |
| L3 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| — | — | No earlier design review for 0.18.0 |
| initial | 2026-12-05 | No HIGH. Gate passed with M1–M3 open (HOW reset, first-page test wording, single merge caller) |

---

# Design review — 0.18.0 Airwave Wallet App

- Date: 2026-12-05 (Asia/Hong_Kong)
- Round: **re-review 2**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](reasoning.md); [`how.md`](how.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) sections 4 and 8
- Previous contract sampled: [0.17.0](../../0.17.0/INDEX.md) (shipped; address book). Activity source and row chrome: [0.11.0](../../0.11.0/INDEX.md). Idea file removed on ship
- Current-code sample: `ActivityModel.kt`, `HomeActivityScreen.kt` (same anchors as round 1)
- **Verdict:** no open HIGH. The review gate passes. The proposal is feasible. M1, M2, and M3 are written into INDEX and HOW. L1–L3 stay open and do not block implementation.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

None.

### MEDIUM

| ID | Status | Basis |
|----|--------|-------|
| M1 | **closed** | HOW Track 2 step 3 now names the same reset as INDEX Reset: leaving the Activity tab and coming back, or changing the active account, cluster, RPC URL, or Helius field, drops the list and loads a first page with no `before`. A stale generation does not write. |
| M2 | **closed** | INDEX acceptance now says a first-page failure returns the error phase and no rows. HOW Track 1 step 1 says the same. |
| M3 | **closed** | INDEX Files and HOW Track 2 step 3 both say `ActivityModel` is the only caller of the merge function and the list composable does not merge rows. |

No new MEDIUM. The hand-test still does not walk leaving the Activity tab. Round 1 already judged item 4 testable for account switch, lock, and process death. That path is the same drop-and-first-page rule now written in HOW. It is not reopened.

### LOW

| ID | Status | Basis |
|----|--------|-------|
| L1 | **open** | The out-of-scope table is still titled Not this version. GUIDELINES section 6 asks for Out of scope. The rows are present. |
| L2 | **open** | The `home-activity` remark in `wallet-overall-v1.html` can still be read as kind colors. This INDEX still cites 0.11.0 chrome and does not add a sentence that the remark is not the color contract. |
| L3 | **open** | Acceptance item 2 and HOW step 5 still do not ask the hand-test or the capture list to show the 18dp `activity.loadingOlder` indicator. The screen paragraph already requires it. |

## Load-bearing decisions

Unchanged from round 1. Reasoning still names append-on-visible-bottom and the dropped alternatives. Rows stay in memory. No new catalog key, no Gradle dependency, no amount math, no pending-approval or broadcast path. Paging stays the 0.11.0 source and `before` rule. This version does not add a second history path.

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `:app:testDebugUnitTest` and `:app:lintDebug` from `android/` | Yes | None |
| Open Activity: at most 20 rows, 0.11.0 chrome, sentinel is not a button | Yes, on one emulator, devnet account with more than 20 signatures, no key or address in the repo | None |
| Scroll until the bottom enters the list appends older rows; a page shorter than 20 does not request another page | Yes | Indicator still not in the hand-test (L3) |
| Failed older page keeps rows and shows Couldn't load older activity; staying at the bottom does not request again; leaving and scrolling back does | Yes | None |
| Switching the active account replaces the list with a new first page; locking and killing the process does not restore the previous rows without a new load | Yes | None |
| Unit tests: full page sets another page; short page does not; full page of signatures already on screen stops; failed later page keeps previous rows and the same cursor; first-page failure returns the error phase and no rows | Yes, no network | None. M2 wording is in the acceptance line |

## Current-code sample

Current code not yet doing this version is not a design HIGH. `ActivityModel.enter` still bumps the generation and loads with `before = null`. `start` still ignores a stale generation, keeps rows and the cursor on an older-page failure, and sets `hasMore` from raw length 20 unless every new signature was already on screen. `HomeActivityScreen` still draws the 18dp indicator and `error.activityOlderLoad` under the rows, and `LaunchedEffect` still calls `enter` when the address, cluster, RPC URL, or Helius field changes. The merge rule is still inside `ActivityModel.start`. A pure function and the five unit tests are still missing. That is this version's work, not a conflict with the proposal.

No sampled path writes the activity list to the vault, to preferences, or to a second file. The backlog note and the Chrome extension are not this contract.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| M1 | MEDIUM | closed | INDEX Reset; HOW Track 2 step 3 |
| M2 | MEDIUM | closed | INDEX acceptance unit-test sentence; HOW Track 1 step 1 |
| M3 | MEDIUM | closed | INDEX Files; HOW Track 2 step 3 |
| L1 | LOW | open | — |
| L2 | LOW | open | — |
| L3 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-12-05 | No HIGH. M1–M3 open |
| re-review 2 | 2026-12-05 | M1–M3 closed in INDEX and HOW. No open HIGH. Gate passes |
