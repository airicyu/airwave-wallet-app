# Design review — 0.17.0 Airwave Wallet App

- Date: 2026-12-05 (Asia/Hong_Kong)
- Round: **initial**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`how.md`](./how.md); [`reasoning.md`](./reasoning.md); [`../HANDOFF.md`](../HANDOFF.md). Previous version [0.16.0](../../0.16.0/INDEX.md) stays on Sign message / Sign in. Address-book store and list chrome are [0.14.0](../../0.14.0/INDEX.md). Backlog [address-book-reorder.md](../../backlog/address-book-reorder.md) is the idea only.
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4 and section 12. This version does not override them. Reorder writes only `airwave.addressBook.v1` after a successful parse. It does not touch the vault, pending approvals, request results, amounts, or Mobile Wallet Adapter.
- Current-code sample: `AddressBook.kt`, `AddressBookOps.kt`, `AddressBookScreens.kt` (list and `AddressBookPickRows`). No `reorder` and no grip yet. That absence is not a design HIGH.
- **Verdict:** no open HIGH. The review gate passes. The proposal is feasible. Three MEDIUM gaps should be written into INDEX / HOW before implementation so the drop and the no-write path are one rule.

Load-bearing decisions match the docs. `reasoning.md` keeps the 0.14.0 row, adds a grip, and drops `.sns`, address editing, and any other list. The live drag is not a pending approval and is not a second store. Release is the only write, and it is a permutation of the existing card ids through the existing store write. The linked `wallet-overall-v1.html` has no address-book management frame; the INDEX already says that and specifies the row and the grip in Decided, so the missing frame is not a missing screen spec.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

None.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | **open** | `how.md` step 1 tells `reorder` to return a no-op when the id order is unchanged so the caller does not write, and to return the existing rejection type otherwise. `AddressBookChange` is only `Saved` or `Rejected`. `WalletModel.applyChange` writes every `Saved`. A same-order `Saved` would write and break the Decided order rule. Lock one sentence: same order is a third outcome (not `Saved`) and the model writes only `Saved`; a rejected permutation does not add a catalog key and the list does not show it. `Rejected` today always carries a catalog key, and Decided copy says the only new key is `addressCards.reorder`. |
| M2 | **open** | Decided grip text says the 2dp line marks the before or after edge of the card under the finger, and release writes that permutation. It does not say which edge. Acceptance item 1 only covers dragging the first card below the second. Lock one sentence: the top half of the card under the pointer inserts before that id (line on the top edge); the bottom half inserts after it (line on the bottom edge). |
| M3 | **open** | The 0.14.0 list body is a vertical scroll. Decided drag says the row follows the finger. It does not say the scroll moves with the pointer. A drop target past the visible window is then unreachable, while acceptance item 1 still passes with two cards. Lock one sentence: while the drag is live, the list scrolls with the pointer so the line can sit on a card that started off screen, and release still writes once. |

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | **open** | Say the in-flight drag (card id, pointer, line) is remembered on the menu list composable and cleared on pointer up and when that screen leaves. It is not a field on `WalletModel` and it is not written until release. HOW step 4 already says pointer up calls the model. |
| L2 | **open** | Grip width is 16dp. Height of the six-circle drawable is not named. One sentence is enough (for example the drawable is 16dp by 24dp, circles centered). |
| L3 | **open** | INDEX Tracks 1 and 2 are clear. `how.md` is one numbered list and has no Track heading. Step 1 is Track 1. Steps 2–5 are Track 2. |

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug` from `android/` with Android Studio JBR | Yes | None. Unit tests named: permutation write, same-order no-op, duplicate id, unknown id, wrong length, unreadable bytes not replaced. |
| 1. Two or more cards: drag the first grip below the second; leave and reopen; kill the process, unlock, same order | Yes for two on-screen cards | M2 if "below" is not the bottom-half rule. M3 if the second card is off screen. Kill-and-unlock matches the one file store (process death keeps the file, not an in-memory drag). |
| 2. Copy, rename, and delete do not start a drag. A grip press that moves under 8dp does not change the file | Yes | None. Those controls stay the 0.14.0 targets. |
| 3. Send → Choose address → Address book uses file order, has no grip, tap fills the full address | Yes | None for this version's new behavior. The Decided "dot" repeats 0.14.0. Shipped picker rows use `ic_stroke_book` in `AddressBookPickRows`. This version's acceptance does not require redrawing that mark. Do not treat the icon drift as a 0.17.0 HIGH. |
| 4. Unreadable file: `addressCards.unreadable`, plus hidden, no grip, file not replaced. Add still appends. Vault file unchanged | Yes | None. Unreadable has no rows, so it has no grip. HOW step 2 returns `addressCards.unreadable` and does not call the store. |
| Hand-test on one Android emulator; do not paste a key or an address | Yes | HOW step 7 adds captures before the drag, during the drag, and after the drop. That matches the UI-verify rule. |

## Current-code sample

Current code not yet doing this version is not a design HIGH.

- `AddressBookRules` has `add`, `rename`, and `remove` only. Cards stay `id`, `name`, `address`. The file name in the 0.14.0 contract is `airwave.addressBook.v1`. A missing file and a parsed empty array are `AddressBookFile.Cards`. Bad bytes are `Unreadable` and are not overwritten. That matches this version's store sentences.
- `applyChange` writes on `Saved` only and returns a catalog key on `Rejected`. There is no same-order outcome. That is the M1 gap, not a second store.
- `AddressBookListScreen` rows are name, `BurnerKeys.short`, copy, rename, delete, inside `verticalScroll`. There is no grip. Copy, rename, and delete are separate controls. The name and the short address are not clickable. Empty and unreadable match 0.14.0, including a hidden plus when unreadable.
- `AddressBookPickRows` reads `model.addressBook` order and does not drag. The row mark is `ic_stroke_book`, and the label is the name or the short address when the name is blank. 0.14.0 Decided text says a dot plus the name plus the short address. 0.17.0 says that picker stays and gains no grip. Leaving the shipped mark in place does not contradict the reorder proposal.
- No amount math, no new dependency, and no `MwaActivity` change is required by the proposal. 0.16.0 sign-message and Sign-in behavior is untouched.

## Fix tracker

| ID | Grade | Status | Where it closed (INDEX item / HOW section) |
|----|-------|--------|-----------------------------------------------|
| M1 | MEDIUM | open | — |
| M2 | MEDIUM | open | — |
| M3 | MEDIUM | open | — |
| L1 | LOW | open | — |
| L2 | LOW | open | — |
| L3 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-12-05 | No HIGH. Gate passes. Proposal is feasible. M1–M3 should be locked in the contract before implementation. |
| 2 | 2026-12-05 | No HIGH. Gate passes. Proposal is feasible. M1–M3 and L1–L3 are closed in the current INDEX, how, and HANDOFF. No new finding. |

## Round 2

- Date: 2026-12-05 (Asia/Hong_Kong)
- Round: **2**
- Baseline: the current decided sentences and acceptance in [`../INDEX.md`](../INDEX.md), plus [`how.md`](./how.md), [`reasoning.md`](./reasoning.md), and [`../HANDOFF.md`](../HANDOFF.md). Previous version [0.16.0](../../0.16.0/INDEX.md) stays on Sign message / Sign in. Address-book store and list chrome stay [0.14.0](../../0.14.0/INDEX.md). Backlog [address-book-reorder.md](../../backlog/address-book-reorder.md) is the idea only.
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4. This version does not override them. Reorder writes only `airwave.addressBook.v1` after a successful parse. It does not put a pending approval on disk, does not broadcast a result, does not hard-code a password, does not use `Double` or `Float` for amounts, and does not schedule an MWA path.
- **Verdict:** the review gate passes. No open HIGH. The proposal is feasible. Nothing from round 1 remains to fix before implementation.

### Findings with status

Prior titles are unchanged. IDs are not renumbered. Closed means the round-1 sentence is in the current INDEX and in `how.md` (HANDOFF records the same lock).

| ID | Title | Status this round | Where it is written |
|----|--------|-------------------|---------------------|
| M1 | Same-order is not Saved, and a rejected permutation adds no catalog key | **closed** | INDEX Order rule: the same order is a third outcome, not a saved change, and does not write; the model writes only a saved change; anything else does not write and does not add a catalog key; the list does not show an error. `how.md` Track 1 step 1: `Rejected` with no new catalog key, list does not show it; unchanged order returns a third outcome that is not `Saved`; a different order returns `Saved`. |
| M2 | Top half inserts before, bottom half inserts after | **closed** | INDEX Grip: top half of the card under the pointer inserts before that id and the 2dp accent line sits on the top edge; bottom half inserts after that id and the line sits on the bottom edge. `how.md` Track 2 step 4 states the same half-and-edge rule. |
| M3 | The list scrolls while dragging | **closed** | INDEX Grip: while the drag is live, the list scrolls with the pointer so the line can sit on a card that started off screen. `how.md` Track 2 step 4: the list scrolls with the pointer. |
| L1 | Drag state lives on the list composable | **closed** | INDEX Grip: the in-flight drag (card id, pointer, and line) lives on the menu list composable, is not a field on `WalletModel`, clears on pointer up and when that screen leaves, and is not written until release. `how.md` Track 2 step 4: pointer down records the card id on the list composable, not on `WalletModel`; leaving the screen clears the drag without a write. |
| L2 | Drawable is 16dp by 24dp | **closed** | INDEX Grip and `how.md` Track 2 step 3 both say the drawable is 16dp by 24dp. |
| L3 | `how.md` has Track headings | **closed** | `how.md` has `## Track 1` (step 1) and `## Track 2` (steps 2–7), matching INDEX Tracks. |

### HIGH

None.

### MEDIUM

None open.

### LOW

None open.

### Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug` from `android/` with Android Studio JBR | Yes | None. Unit tests still name a permutation write, a same-order no-op, duplicate id, unknown id, wrong length, and unreadable bytes left in place. |
| 1. Two or more cards: drag the first grip below the second; leave and reopen; kill the process, unlock, same order | Yes | None. "Below the second" is the bottom half of that card (M2 closed). An off-screen target is reachable because the list scrolls with the pointer (M3 closed). Kill-and-unlock keeps the one file, not the in-memory drag. |
| 2. Copy, rename, and delete do not start a drag. A grip press that moves under 8dp does not change the file | Yes | None. |
| 3. Send → Choose address → Address book uses file order, has no grip, tap fills the full address | Yes | None. The Decided picker dot repeats 0.14.0. Shipped rows use `ic_stroke_book`. This version does not require redrawing that mark. |
| 4. Unreadable file: `addressCards.unreadable`, plus hidden, no grip, file not replaced. Add still appends. Vault file unchanged | Yes | None. |
| Hand-test on one Android emulator; do not paste a key or an address | Yes | `how.md` step 7 still captures the list before the drag, during the drag, and after the drop. |

### Current-code sample

Current code not yet doing this version is not a design HIGH.

- `AddressBookRules` still has `add`, `rename`, and `remove` only. `AddressBookChange` is still only `Saved` and `Rejected`. The contract now says reorder adds a third outcome that is not `Saved`, and that the model writes only `Saved`. That type is not in the tree yet because this version is not implemented. The file name in code is `airwave.addressBook.v1`. Bad bytes stay `Unreadable` and are not overwritten.
- `WalletModel.applyChange` writes on `Saved` and returns the catalog key on `Rejected`. Add, rename, and remove already return `addressCards.unreadable` without writing when the file did not parse. No reorder function exists yet.
- `AddressBookListScreen` rows are name, `BurnerKeys.short`, copy, rename, and delete, inside `verticalScroll`. There is no grip and no drag state. `AddressBookPickRows` reads `model.addressBook` order and does not drag.
- The proposal adds no amount math, no Gradle dependency, and no `MwaActivity` change. 0.16.0 sign-message and Sign-in behavior stays out of this version.

### Fix tracker

| ID | Grade | Status | Where it closed (INDEX item / HOW section) |
|----|-------|--------|-----------------------------------------------|
| M1 | MEDIUM | closed | INDEX Order rule; `how.md` Track 1 step 1; HANDOFF "Done this session" |
| M2 | MEDIUM | closed | INDEX Grip; `how.md` Track 2 step 4; HANDOFF "Done this session" |
| M3 | MEDIUM | closed | INDEX Grip; `how.md` Track 2 step 4; HANDOFF "Done this session" |
| L1 | LOW | closed | INDEX Grip; `how.md` Track 2 step 4 |
| L2 | LOW | closed | INDEX Grip; `how.md` Track 2 step 3 |
| L3 | LOW | closed | `how.md` headings `## Track 1` and `## Track 2` |

### Prior-round summary

Round 1 (2026-12-05) found no HIGH, passed the gate, and left M1–M3 and L1–L3 open. This round checked those sentences against the current INDEX, `how.md`, and HANDOFF. Each one is present. No new ID.
