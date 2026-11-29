# Design review — 0.14.0 Airwave Wallet App

- Date: 2026-11-29 (Asia/Hong_Kong)
- Round: **re-review 3**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](reasoning.md); [`how.md`](how.md); [`../HANDOFF.md`](../HANDOFF.md) is still a draft pointer and still says design review has not run
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md)
- **Verdict:** no open HIGH. M4 is written into Decided Pick and acceptance item 4. L3 stays open and non-blocking. The proposal is feasible. The design gate passes. Do not implement while INDEX status is `draft`.

## Load-bearing decisions

`reasoning.md` names the approach: cards live in `airwave.addressBook.v1`, not in the vault; the menu replaces the empty placeholder; the 0.13.0 wallet tab and send form stay; reorder, in-place address edit, import/export, private send, a new Activity, a new Gradle dependency, and Mobile Wallet Adapter are dropped. The book file is durable state. The in-flight send stays in memory, as in 0.13.0. A file that does not parse stays on disk. The list and the address-book tab both show `addressCards.unreadable` for that file. The list row uses the existing copy, rename, and trash strokes.

## Findings (this round)

Closed = written into INDEX / HOW. Open = the contract still diverges. Non-blocking = record only. HANDOFF is not the contract. Prior titles and IDs are unchanged.

### HIGH

#### H1 — List row actions have no glyph or content description — **closed**

Unchanged since re-review 2. INDEX List names the copy, check, rename, and trash strokes and their content descriptions.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | closed | Unchanged since re-review 2. |
| M2 | closed | Unchanged since re-review 2. |
| M3 | closed | Unchanged since re-review 2. |
| M4 | closed | INDEX Pick: a file that does not parse shows `addressCards.unreadable` and no row, and the picker does not write the file. It does not show `addressCards.empty` for that case. Acceptance item 4 checks that tab and that the file is unchanged. HOW Storage still leaves unreadable bytes on disk and does not contradict Pick. |

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | closed | Unchanged since re-review 2. |
| L2 | closed | Unchanged since re-review 2. |
| L3 | open | Acceptance item 4 still says “A vault with no cards still shows `addressCards.empty` on that tab.” The book is not the vault. Decided Pick already says a missing or empty file shows that string, and the same item now checks the unreadable book file. Non-blocking. The Pick sentence is the check. |

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `assembleDebug`, `testDebugUnitTest`, `lintDebug` | Yes | None |
| Menu opens Address book with back, plus, and `addressCards.empty` when there are no cards | Yes | None |
| Add stays disabled for an empty or non-Base58 address; invalid shows without a press; a valid address, including an empty name, returns to the list; a duplicate stays on Add | Yes | None |
| Row body does not navigate; copy puts the full address on the clipboard; rename changes only the name; delete cancel keeps the row; confirm removes it; unknown id shows `addressCards.notFound`; process death keeps the file; an unreadable file is shown and not replaced | Yes | None |
| Send → book → Address book fills the full address; wallet tab unchanged; empty book shows `addressCards.empty`; unreadable book shows `addressCards.unreadable` and does not change the file | Yes | “A vault with no cards” is L3, non-blocking |
| Vault file unchanged; MWA sign-and-send unchanged | Yes | Out of the book path by decision |
| Unit tests: trim, empty name, 15-character name, duplicate, append order, unreadable bytes not replaced, no live key | Yes | HOW names the empty-name and unreadable cases and does not repeat the word “trim”; INDEX does |

## Current-code sample

Current code not yet doing this version is not a design HIGH. The sample in re-review 2 still holds: the menu still opens the empty placeholder, the address-book tab still always shows `addressCards.empty`, and no `airwave.addressBook.v1` reader exists. The proposal does not put the book in the vault, does not persist an in-flight approval, and does not schedule Mobile Wallet Adapter. No architecture-ban conflict.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | closed | INDEX List; reasoning paragraph on the list row |
| M1 | MEDIUM | closed | INDEX Store; HOW Storage; acceptance item 3 |
| M2 | MEDIUM | closed | INDEX Add page; HOW Checks; acceptance item 2 |
| M3 | MEDIUM | closed | INDEX acceptance items 2 and 3; HOW Checks |
| M4 | MEDIUM | closed | INDEX Pick; acceptance item 4 |
| L1 | LOW | closed | INDEX Copy |
| L2 | LOW | closed | INDEX Copy |
| L3 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-11-29 | Open H1. Gate does not pass. Proposal is feasible. |
| re-review 2 | 2026-11-29 | H1, M1, M2, M3, L1, L2 closed. Open M4. No open HIGH. Gate does not pass until M4 is written or marked non-blocking. Proposal is feasible. |
| re-review 3 | 2026-11-29 | M4 closed in INDEX Pick and acceptance item 4. L3 remains non-blocking. No open HIGH. Design gate passes. Proposal is feasible. Do not implement while INDEX status is `draft`. |

## Waiver

None.

---

## Re-review 2 record

The titles below are unchanged. Status in this section is re-review 2 only.

- Date: 2026-11-29 (Asia/Hong_Kong)
- Round: **re-review 2**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](reasoning.md); [`how.md`](how.md); [`../HANDOFF.md`](../HANDOFF.md) is still a draft pointer and still says design review has not run
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md)
- Current-code sample: `HomeDestination.EmptyAddressBook`, `SendPickScreen` address-book tab, `AppStrings` `addressCards.empty` / `menu.addressBook`
- **Verdict:** no open HIGH. The proposal is feasible. The review gate does not pass until M4 is written into Decided or marked non-blocking. Do not implement while INDEX status is `draft`.

## Load-bearing decisions

`reasoning.md` names the approach: cards live in `airwave.addressBook.v1`, not in the vault; the menu replaces the empty placeholder; the 0.13.0 wallet tab and send form stay; reorder, in-place address edit, import/export, private send, a new Activity, a new Gradle dependency, and Mobile Wallet Adapter are dropped. The book file is durable state. The in-flight send stays in memory, as in 0.13.0. A file that does not parse stays on disk. The list row uses the existing copy, rename, and trash strokes.

## Findings (this round)

Closed = written into INDEX / HOW. Open = the contract still diverges. Non-blocking = record only. HANDOFF is not the contract.

### HIGH

#### H1 — List row actions have no glyph or content description — **closed**

INDEX List now names `ic_stroke_copy` / `accounts.copy`, the 1.6-second `ic_stroke_check` / `copy.copied` swap, `ic_stroke_rename` / `accounts.rename`, `ic_stroke_trash` / `common.delete`, and that the name and the shortened address are not tap targets. `reasoning.md` states the same row. No architecture-ban conflict.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | closed | INDEX Store and HOW Storage: unreadable bytes stay on disk, the list shows `addressCards.unreadable`, add / rename / delete are withheld, and a write happens only after a parse succeeds. Acceptance item 3 and the unit-test sentence cover it. |
| M2 | closed | INDEX Add page, HOW Checks, and acceptance item 2: `addressCards.invalid` shows while the trimmed address is non-empty and not a Base58 public key; the button stays disabled; a press is not required. |
| M3 | closed | Acceptance item 2 includes an empty name. Item 3 checks that the name and shortened address do not navigate, that copy places the full address and shows the check, and that an unknown `id` shows `addressCards.notFound` and does not write. INDEX and HOW unit tests include an empty name and unreadable bytes left in place. |
| M4 | open | The list locks the unreadable file. Pick does not. Pick says a missing or empty file shows `addressCards.empty`, and acceptance item 4 only checks that empty tab. A file that exists but does not parse can be drawn as an empty book, as `addressCards.unreadable`, or as a crash, and still match the Pick sentences. |

Write this into the Pick row of Decided (one option):

When `airwave.addressBook.v1` exists but does not parse, the address-book tab shows one line `addressCards.unreadable` and no row. It does not show `addressCards.empty`. The picker still does not add, rename, or delete, and it does not replace the file. The wallet tab is unchanged.

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | closed | INDEX Copy: `addressCards.empty` stays as shipped in 0.13.0. `empty.addressBook` is the placeholder key this version stops using. |
| L2 | closed | INDEX Copy: the dialog title and the delete button use the same words. `common.delete` stays Delete / 刪除 / 删除. |
| L3 | open | Acceptance item 4 says “A vault with no cards still shows `addressCards.empty` on that tab.” The book is not the vault. Decided Pick already says the empty file shows that string. The hand-test sentence can be read as a check of the vault. Non-blocking if the Pick sentence is the check. |

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `assembleDebug`, `testDebugUnitTest`, `lintDebug` | Yes | None |
| Menu opens Address book with back, plus, and `addressCards.empty` when there are no cards | Yes | None. Row glyphs are in Decided (H1 closed) |
| Add stays disabled for an empty or non-Base58 address; invalid shows without a press; a valid address, including an empty name, returns to the list; a duplicate stays on Add | Yes | None (M2 closed) |
| Row body does not navigate; copy puts the full address on the clipboard; rename changes only the name; delete cancel keeps the row; confirm removes it; unknown id shows `addressCards.notFound`; process death keeps the file; an unreadable file is shown and not replaced | Yes | The unreadable check is the list, not the picker (M4) |
| Send → book → Address book fills the full address; wallet tab unchanged; empty book shows `addressCards.empty` | Yes | Picker body when the file does not parse is M4. “A vault with no cards” is L3 |
| Vault file unchanged; MWA sign-and-send unchanged | Yes | Out of the book path by decision |
| Unit tests: trim, empty name, 15-character name, duplicate, append order, unreadable bytes not replaced, no live key | Yes | HOW names the empty-name and unreadable cases and does not repeat the word “trim”; INDEX does |

## Current-code sample

Current code not yet doing this version is not a design HIGH.

- `HomeDestination.EmptyAddressBook` and the menu row push `EmptyScreen` with `empty.addressBook`. The proposal replaces that route. No conflict with a second store.
- `SendPickScreen` tab 1 always shows `addressCards.empty` and does not read a book file. The proposal fills that tab from `airwave.addressBook.v1`. The wallet tab already lists other local accounts, omits the active account, and writes `row.address` then pops. That matches the “wallet tab unchanged” decision.
- `addressCards.empty` and `common.add` already exist. `ic_stroke_copy`, `ic_stroke_check`, `ic_stroke_rename`, and `ic_stroke_trash` already exist. `addressCards.unreadable` does not.
- No `airwave.addressBook.v1` reader or writer exists. The vault file and in-memory send draft are separate. The proposal does not put the book in the vault, does not persist an in-flight approval, does not broadcast a result, does not use `double` for amounts, and does not schedule Mobile Wallet Adapter. No architecture-ban conflict.

Backlog and the Chrome extension are not this contract. Reorder stays unscheduled, as INDEX says.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | closed | INDEX List; reasoning paragraph on the list row |
| M1 | MEDIUM | closed | INDEX Store; HOW Storage; acceptance item 3 |
| M2 | MEDIUM | closed | INDEX Add page; HOW Checks; acceptance item 2 |
| M3 | MEDIUM | closed | INDEX acceptance items 2 and 3; HOW Checks |
| M4 | MEDIUM | open | — |
| L1 | LOW | closed | INDEX Copy |
| L2 | LOW | closed | INDEX Copy |
| L3 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-11-29 | Open H1. Gate does not pass. Proposal is feasible. |
| re-review 2 | 2026-11-29 | H1, M1, M2, M3, L1, L2 closed. Open M4. No open HIGH. Gate does not pass until M4 is written or marked non-blocking. Proposal is feasible. |

## Initial round record

The titles below are unchanged. Status in this section is the initial round only.

### HIGH

#### H1 — List row actions have no glyph or content description — **open** (initial)

The list screen ships in this version, and the design pack has no management frame. Decided names a copy control, a rename control, and a delete control, and it names the plus stroke, but it does not name the three row glyphs or their content descriptions. Two builds can draw different icons and still match the words “copy”, “rename”, and “delete”. That is a screen-spec miss (rows, glyphs, titles).

Write this into the List row of Decided (one option):

Each card row, in file order, shows the name (blank when the stored name is empty), then the address shortened with `BurnerKeys.short` (four, ellipsis, four), then `ic_stroke_copy` (content description `accounts.copy`; after a successful copy it swaps to `ic_stroke_check` with `copy.copied` for 1.6 seconds, same as `CopyIcon`, and copies the full address), then `ic_stroke_rename` (content description `accounts.rename`, pushes the rename page for that `id`), then `ic_stroke_trash` (content description `common.delete`, opens the delete dialog). The name and the shortened address are not tap targets. No drag handle.

### MEDIUM (initial)

| ID | Status | Basis |
|----|--------|--------|
| M1 | open | HOW treats an unreadable file as an empty list, then a successful add, rename, or remove writes the whole array. INDEX only says a missing file is an empty list. A parse failure followed by a successful write replaces the bytes and drops the previous cards. Lock one behavior: leave unreadable bytes untouched and show one short error, or state that a later successful write replaces them. |
| M2 | open | `addressCards.invalid` is specified, and the Add button stays disabled until the trimmed address is a Base58 public key. Acceptance checks the disabled button and the duplicate string, not when `addressCards.invalid` is visible. Lock one sentence: the string shows under the fields while the trimmed address is non-empty and not a Base58 public key, and the button stays disabled; a press is not required. |
| M3 | open | The hand-test does not check rename of an unknown `id` (`addressCards.notFound`), copy of the full address, or that the list row body does not navigate. Add those three checks once H1 is written. Unit tests named in INDEX and HOW cover trim, the 15-character limit, duplicate address, and append order. HOW also says an empty name is allowed; INDEX acceptance does not. Keep the unit-test list as the store check. |

### LOW (initial)

| ID | Status | Basis |
|----|--------|--------|
| L1 | open | Copy says this version adds `addressCards.empty`. That key and the three locale strings already shipped in 0.13.0 and are already in `AppStrings`. Say the key stays as shipped. `empty.addressBook` is a different key (with a period) used by the placeholder this version removes. |
| L2 | open | `common.delete` is new. `addressCards.deleteTitle` and `common.delete` are both “Delete” / 「刪除」 / 「删除」. That is consistent; no change required unless the dialog button should differ from the title. |

## Waiver

None.

## Load-bearing decisions

`reasoning.md` names the approach: cards live in `airwave.addressBook.v1`, not in the vault; the menu replaces the empty placeholder; the 0.13.0 wallet tab and send form stay; reorder, in-place address edit, import/export, private send, a new Activity, a new Gradle dependency, and Mobile Wallet Adapter are dropped. The book file is durable state. The in-flight send stays in memory, as in 0.13.0.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

#### H1 — List row actions have no glyph or content description — **open**

The list screen ships in this version, and the design pack has no management frame. Decided names a copy control, a rename control, and a delete control, and it names the plus stroke, but it does not name the three row glyphs or their content descriptions. Two builds can draw different icons and still match the words “copy”, “rename”, and “delete”. That is a screen-spec miss (rows, glyphs, titles).

Write this into the List row of Decided (one option):

Each card row, in file order, shows the name (blank when the stored name is empty), then the address shortened with `BurnerKeys.short` (four, ellipsis, four), then `ic_stroke_copy` (content description `accounts.copy`; after a successful copy it swaps to `ic_stroke_check` with `copy.copied` for 1.6 seconds, same as `CopyIcon`, and copies the full address), then `ic_stroke_rename` (content description `accounts.rename`, pushes the rename page for that `id`), then `ic_stroke_trash` (content description `common.delete`, opens the delete dialog). The name and the shortened address are not tap targets. No drag handle.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | open | HOW treats an unreadable file as an empty list, then a successful add, rename, or remove writes the whole array. INDEX only says a missing file is an empty list. A parse failure followed by a successful write replaces the bytes and drops the previous cards. Lock one behavior: leave unreadable bytes untouched and show one short error, or state that a later successful write replaces them. |
| M2 | open | `addressCards.invalid` is specified, and the Add button stays disabled until the trimmed address is a Base58 public key. Acceptance checks the disabled button and the duplicate string, not when `addressCards.invalid` is visible. Lock one sentence: the string shows under the fields while the trimmed address is non-empty and not a Base58 public key, and the button stays disabled; a press is not required. |
| M3 | open | The hand-test does not check rename of an unknown `id` (`addressCards.notFound`), copy of the full address, or that the list row body does not navigate. Add those three checks once H1 is written. Unit tests named in INDEX and HOW cover trim, the 15-character limit, duplicate address, and append order. HOW also says an empty name is allowed; INDEX acceptance does not. Keep the unit-test list as the store check. |

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | open | Copy says this version adds `addressCards.empty`. That key and the three locale strings already shipped in 0.13.0 and are already in `AppStrings`. Say the key stays as shipped. `empty.addressBook` is a different key (with a period) used by the placeholder this version removes. |
| L2 | open | `common.delete` is new. `addressCards.deleteTitle` and `common.delete` are both “Delete” / 「刪除」 / 「删除」. That is consistent; no change required unless the dialog button should differ from the title. |

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Gradle `assembleDebug`, `testDebugUnitTest`, `lintDebug` | Yes | None |
| Menu opens Address book with back, plus, and `addressCards.empty` when there are no cards | Yes | Plus stroke and back are specified. Row glyphs are H1 |
| Add stays disabled for an empty or non-Base58 address; a valid address returns to the list; a duplicate stays on Add | Yes | When `addressCards.invalid` shows is M2 |
| Rename changes only the name; delete cancel keeps the row; confirm removes it; process death keeps the file | Yes | Unknown-id rename is specified in Decided and missing from the hand-test (M3) |
| Send → book → Address book fills the full address; wallet tab unchanged; empty book shows `addressCards.empty` | Yes | Picker row chrome (dot, name, short address, no pre-selection) is specified and matches `send-pick-address` |
| Vault file unchanged; MWA sign-and-send unchanged | Yes | Out of the book path by decision |
| Unit tests: trim, 15-character name, duplicate, append order, no live key | Yes | HOW adds empty-name allowed; INDEX acceptance does not name that case (M3) |

## Current-code sample

Current code not yet doing this version is not a design HIGH.

- `HomeDestination.EmptyAddressBook` and the menu row push `EmptyScreen` with `empty.addressBook`. The proposal replaces that route. No conflict with a second store.
- `SendPickScreen` tab 1 always shows `addressCards.empty` and does not read a book file. The proposal fills that tab from `airwave.addressBook.v1`. The wallet tab already lists other local accounts, omits the active account, and writes `row.address` then pops. That matches the “wallet tab unchanged” decision. A blank account label currently falls back to the full address (`row.label.ifBlank { row.address }`). The new book rows must show a blank name, which is a different rule and is written in Decided.
- `addressCards.empty` is already “No addresses yet” / 「還沒有地址」 / 「还没有地址」. L1.
- No `airwave.addressBook.v1` reader or writer exists. The vault file and in-memory send draft are separate. The proposal does not put the book in the vault and does not persist the in-flight send. No architecture-ban conflict in the proposal. Addresses in the book file are public strings, not key material.

Backlog and the Chrome extension are not this contract. Reorder stays unscheduled, as INDEX says.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | open | — |
| M1 | MEDIUM | open | — |
| M2 | MEDIUM | open | — |
| M3 | MEDIUM | open | — |
| L1 | LOW | open | — |
| L2 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-11-29 | Open H1. Gate does not pass. Proposal is feasible. |

## Waiver

None.
