# Implementation review — 0.14.0

Reviewed at: working tree on `df40ab6` (0.14.0 files are uncommitted)
Tracks: A, B, C
Date: 2026-11-29 (Asia/Hong_Kong)
Round: 1
Role: implementation review (does not change code)
Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`how.md`](./how.md), [`reasoning.md`](./reasoning.md), [`../HANDOFF.md`](../HANDOFF.md)
Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md)

- **Verdict:** accept. Open HIGH: none. `:app:assembleDebug` passed. `:app:testDebugUnitTest` passed (52 tests, 0 failures). `:app:lintDebug` failed. The report's errors are the existing splash `NewApi` in `themes.xml` and an existing `SuspiciousIndentation` in `WalletSend.kt`. Neither file is in this version's diff. No address-book path appears in that lint report. Acceptance items 1–5 were not walked on a device.

## Match to how.md

| how.md step | Result |
|-------------|--------|
| File `context.filesDir` / `airwave.addressBook.v1` is a JSON array of `id`, `name`, `address`. A missing file is an empty list. Bytes that do not parse stay on disk. The list shows `addressCards.unreadable` and hides add, rename, and delete. | done in code. `AddressBookStore` and `AddressBookListScreen`. `load` does not write. The unreadable unit test leaves the fixture bytes in place. `write` itself does not re-parse; see L1. |
| Do not read or write `airwave.vault.v1` or `airwave.settings.v1` on this path. Write the whole array only after the current bytes have parsed and the action succeeds. A rejected add, rename, or remove leaves the file bytes unchanged. | done on the UI path. `addAddressCard`, `renameAddressCard`, and `removeAddressCard` return before `write` when the in-memory book is `Unreadable` or the rule rejects. No vault or settings call in the address-book package. |
| `id` is `java.util.UUID.randomUUID()`. | done. `addAddressCard` passes `UUID.randomUUID().toString()`. |
| Add writes only when the trimmed address decodes to 32 bytes, no card has that address string, and the trimmed name length is at most 15. Otherwise show `addressCards.invalid` or `addressCards.duplicate`, or leave Add disabled. | done. The Add button stays disabled until `TokenSendRules.isPubkey` is true. A non-empty invalid address shows `addressCards.invalid` without a press. A duplicate sets `addressCards.duplicate` and does not pop. The field keeps at most 15 characters. |
| Rename writes a known `id` with trimmed name length at most 15, including empty. Unknown `id` shows `addressCards.notFound`. A name longer than 15 leaves the button disabled. | done in code. Unknown `id` shows `addressCards.notFound`, hides Confirm, and does not write. The field cannot hold more than 15 characters, so Confirm is not offered in that state. An empty trimmed name is written. |
| Remove writes a known `id` after dialog confirm. Cancel, or an unknown `id`, does not write. | done in code. Cancel only clears the dialog. Confirm calls `removeAddressCard`. |
| Display order is array order for the list and the picker. | done. Both screens iterate `cards` in list order. No drag handle. |
| Menu `menu.addressBook` opens the list. Plus opens add. Rename opens rename for that `id`. Delete opens the dialog, then remove. | done in code. The hamburger row pushes `HomeDestination.AddressBook`. `EmptyAddressBook` is gone. |
| Send book button stays `HomeDestination.SendPickAddress`. The address-book tab reads this file. A tap sets the send recipient to `address` and pops. | done in code. `SendPickScreen` tab 1 calls `updateSendRecipient` with `card.address` and `pop`. The wallet tab still filters out the active account and still uses `send.pickNone`. |

Phone frame `send-pick-address` in `dev-docs/design-demos/wallet-overall-v1.html` was read as HTML, not walked on a device. The address-book rows are a dot, a name, and a shortened address, in file order, with no row pre-selected. That matches the INDEX Pick sentence. The frame's first sample row uses a selected style; the INDEX says no row is pre-selected, and the code does not pre-select.

List, add, and rename have no demo frame. Static reading of `AddressBookScreens.kt`: back plus centered title, plus only when the file parsed, empty or unreadable as one line, each card as name, `BurnerKeys.short`, `CopyIcon`, rename, trash. Add and rename use a bottom primary label. Name and shortened address on the list have no click handler.

## Findings

### HIGH

None.

### MEDIUM

None.

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | open | `AddressBookStore.write` replaces the file without reading it again. The screen path only calls it after an in-memory `Cards` load and a successful rule. A file that becomes unreadable after that load can still be replaced. The unit test covers load, not this later write. |
| L2 | open | A name longer than 15 characters is rejected with `addressCards.invalid`. The Add and rename fields stop at 15 characters, so that key is not shown for a long name. |

No architecture-ban break found in this diff. The book is the one file `airwave.addressBook.v1`. The in-flight send stays on `WalletModel` and is not written into the book. There is no hard-coded password and no new Gradle dependency. Amounts are not computed with `double` on this path. `MwaActivity` is not in the diff. `empty.addressBook` remains in the catalogs and has no caller, which is the placeholder key the INDEX says this version stops using.

## Acceptance cross-check

| INDEX acceptance sentence | Result | Evidence |
|---------------------------|--------|----------|
| Gradle `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:app:lintDebug` from `android/` | assemble and unit tests pass; lint fails on existing issues | See Test results. Address-book sources are not in the lint error list. |
| 1. Menu Address book opens that title, with back and plus. With no cards, the body is `addressCards.empty`. | not walked | `menuRow` pushes `AddressBook`. `HomeBackBar` uses `ic_stroke_back` and `menu.back`. Plus uses `ic_stroke_plus` (`M12,5v14M5,12h14`) and `common.add`, and is hidden when the file is `Unreadable`. An empty `Cards` list shows `addressCards.empty`. |
| 2. Plus opens Add. The button stays disabled for an empty address. A non-empty non-key shows `addressCards.invalid` without a press. A valid address and an optional name, including empty, returns to the list. A second add of the same address stays on Add and shows `addressCards.duplicate`. | not walked | `AddressBookAddScreen` matches those branches. `AddressBookTest.emptyNameAppends` covers trim and an empty name. Device flow not observed. |
| 3. Name and shortened address do not navigate. Copy places the full address on the clipboard and shows the check. Rename changes only the name. Delete cancel keeps the row; confirm removes it. A missing rename id shows `addressCards.notFound` and does not write. Process death keeps the file. An unreadable file shows `addressCards.unreadable` and is not replaced. | not walked | List text has no click. `CopyIcon` copies its text argument and swaps to `ic_stroke_check` for 1.6 seconds. Rename copies `name` only. Dialog cancel does not call remove. `rename` returns `addressCards.notFound` for an unknown id and the screen hides Confirm. The file is under `filesDir`, so a new process reloads it. `unreadableBytesStay` asserts the fixture text is unchanged after `load`. Not observed on a device. |
| 4. On a signing account, Send → the book button → Address book lists the cards. A tap fills the recipient with the full address and returns to the form. The wallet tab still lists other local accounts and omits the active account. No cards shows `addressCards.empty`. An unreadable file shows `addressCards.unreadable` and does not change the file. | not walked | `SendPickScreen` tab 1 uses `AddressBookPickRows` and `updateSendRecipient(card.address)`. Tab 0 is unchanged aside from that branch. The picker does not call `write`. Not observed on a device. |
| 5. The vault file is unchanged by add, rename, and delete. MWA sign-and-send still behaves as in 0.9.0. | not walked | Address-book code does not call `persistVault` or open `airwave.vault.v1`. No MWA file is in the diff. Sign-and-send was not exercised. |
| Unit tests cover trim, an empty name, the 15-character name limit, duplicate address, append order, and unreadable bytes left in place, without a live key. | pass | `AddressBookTest`: 3 tests, 0 failures. Fixtures are labels and public-key strings. No mnemonic or private key. |

## Test results

Command (INDEX), from `android/`, `JAVA_HOME` `/Applications/Android Studio.app/Contents/jbr/Contents/Home`:

```text
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Exit code 1. `assembleDebug` completed. `testDebugUnitTest` completed: 52 tests, 0 failures, 0 errors, 0 skipped. `AddressBookTest` 3. Other suites: `ActivityMapTest` 9, `HoldingRulesTest` 6, `MwaPayloadsTest` 6, `SignTxPlanTest` 5, `RpcResolverTest` 4, `SignAndSendGateTest` 4, `SettingsModelsTest` 3, `TokenSendRulesTest` 3, `TokenDetailMintTest` 3, `CombinedVaultTest` 2, `VaultCipherTest` 2, `SecretImportRulesTest` 1, `SendMessageTest` 1.

`lintDebug` failed. `lint-results-debug.txt` has two errors. One is `themes.xml:10` `android:windowSplashScreenBackground` `NewApi` (min SDK 26, API 31). The other is `WalletSend.kt:32` `SuspiciousIndentation`. `git diff` does not include either file. The text report does not name `addressbook`, `AddressBook`, or `ic_stroke_plus`.

Manual check: acceptance items 1–5 were **not walked** on a device. This session did not use an emulator. No device name is recorded. A static screenshot was not taken and would not count.

## Fix log

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| L1 | LOW | open | — |
| L2 | LOW | open | — |
