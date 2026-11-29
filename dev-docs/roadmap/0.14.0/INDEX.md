# 0.14.0 — Address book

- **Status:** `shipped` (2026-11-29). Matches the roadmap table. Changelog: [`changelog.md`](../../../changelog.md) heading `0.14.0 — 2026-11-29`.
- **Previous:** [0.13.0](../0.13.0/INDEX.md) (in-wallet send, shipped). The send form and the wallet tab of Choose address stay as shipped. This version fills the address-book tab and replaces the menu placeholder.
- **Design demo:** [`wallet-overall-v1.html`](../../design-demos/wallet-overall-v1.html) phone frame `send-pick-address` for the picker. That frame's sample names are not product data. The pack has no management frame. The list, add, and rename screens below are the layout. Web `airicyu/airwave-wallet` supplies the record shape and the copy. It does not supply popup pixel layout.

## Product

A signing or watch user can save a name and a Solana address, edit the name, and delete the card. The menu opens that list. On send, Choose address → Address book lists the same cards. Tapping one writes the full address into the recipient field and returns to the form. The book does not live in the vault and does not change Mobile Wallet Adapter.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.13.0 INDEX](../0.13.0/INDEX.md) (send form and Choose address)

## Decided

| Topic | Decision |
|-------|----------|
| Store | One file `airwave.addressBook.v1` in the app files directory. The value is a JSON array of cards in display order. Each card is `id` (UUID string), `name` (trimmed string, may be empty), and `address` (trimmed Base58). A missing file is an empty list. Bytes that exist but do not parse as that array are left untouched. The list then shows `addressCards.unreadable` and does not offer add, rename, or delete until the file parses. A later successful write happens only after a parse succeeds, so a bad file is never replaced by an empty array. The UI reads and writes only this file. It does not write the vault file, settings, or account records. Process death keeps the file. There is no second copy |
| Add | Trim the name and the address. The address must decode as a 32-byte Ed25519 public key in Base58, the same check the send recipient uses. A duplicate is the same trimmed address string already in the file. A new card is appended. `name` longer than 15 characters is rejected and not written. An empty name is allowed |
| Rename | Changes `name` only, after the same trim and 15-character rule. The address stays. An unknown `id` does not change the file |
| Remove | Deletes that `id`. An unknown `id` does not change the file |
| Menu | The hamburger row `menu.addressBook` pushes the list. It no longer pushes the empty placeholder |
| List | One sub-page on the home stack. Top bar is `ic_stroke_back` (content description `menu.back`, pops to home) and the centered title `menu.addressBook`. The trailing control is a plus, the same stroke as the accounts add control (`M12 5v14M5 12h14`), content description `common.add`. It pushes the add page. When the file is missing or an empty array, the body is one line `addressCards.empty` and no row. When the file does not parse, the body is one line `addressCards.unreadable`, the plus is hidden, and there are no rows. Otherwise each card is one row, in file order: the name (blank when the stored name is empty), then the address shortened with `BurnerKeys.short` (four, ellipsis, four), then `ic_stroke_copy` (content description `accounts.copy`; after a successful copy it swaps to `ic_stroke_check` with `copy.copied` for 1.6 seconds, the same as `CopyIcon`, and copies the full address), then `ic_stroke_rename` (content description `accounts.rename`, pushes the rename page for that `id`), then `ic_stroke_trash` (content description `common.delete`, opens the delete dialog). The name and the shortened address are not tap targets. No drag handle. Delete opens a dialog titled `addressCards.deleteTitle` whose body is the shortened address, with `common.cancel` and `common.delete`. Cancel closes the dialog. Confirm removes the card and closes the dialog |
| Add page | Top bar is back (pops to the list and does not write) and the centered title `addressCards.add`. Then label `addressCards.name` and one field, placeholder `common.optional`, max 15 characters. Then label `addressCards.address` and one field. A sticky primary button labeled `addressCards.add` sits at the bottom. It stays disabled until the trimmed address is a Base58 public key. While the trimmed address is non-empty and not a Base58 public key, `addressCards.invalid` shows under the fields and a press is not required. Pressing it with a valid new address appends the card and pops to the list. A duplicate shows `addressCards.duplicate` and does not write. Leaving the page without the button does not write |
| Rename page | Top bar is back (pops to the list and does not write) and the centered title `accounts.rename`. Under it, the shortened address. Then label `addressCards.name` and one field filled with the stored name, max 15 characters. A sticky primary button `common.confirm` writes the trimmed name and pops to the list. Confirm stays disabled when the trimmed name is longer than 15 characters. An empty trimmed name is written. An unknown `id` shows `addressCards.notFound`, does not write, and stays on the page |
| Pick | Phone frame `send-pick-address`. The wallet tab is unchanged, including its empty line `send.pickNone`. The address-book tab no longer always shows `addressCards.empty`. When the file has cards, each row is a dot, then the name (blank when empty), then the shortened address. No row is pre-selected. Tapping a row writes that card's full `address` into the send recipient and pops to the form. The shortened text is not the recipient. When the file is missing or an empty array, the tab shows `addressCards.empty`. When the file does not parse, the tab shows `addressCards.unreadable` and no row, and it does not write the file. The picker does not add, rename, or delete |
| Copy | `addressCards.empty` stays as shipped in 0.13.0. `empty.addressBook` is the placeholder key this version stops using. New keys: `addressCards.add`: Add / 加入 / 加入. `addressCards.name`: Name / 名稱 / 名称. `addressCards.address`: Address / 地址 / 地址. `addressCards.deleteTitle`: Delete / 刪除 / 删除. `addressCards.invalid`: Invalid address / 地址無效 / 地址无效. `addressCards.duplicate`: Address already saved / 這條地址已在 / 这条地址已在. `addressCards.notFound`: No longer in the list / 這筆已不在 / 这笔已不在. `addressCards.unreadable`: Address book could not be read. / 地址簿讀不到。 / 地址簿读不到。 `common.delete`: Delete / 刪除 / 删除. The dialog title and the delete button use the same words. `common.optional`, `accounts.copy`, `accounts.rename`, and `copy.copied` already exist. The send picker titles stay as in 0.13.0. `approval.confirming`: Confirming / 確認中 / 确认中. `approval.waitingChain`: Waiting for confirmation / 等待鏈上確認 / 等待链上确认 |
| Files | New address-book types and the file store under `com.airwave.wallet`. List, add, and rename screens under `com.airwave.wallet.shell` or `com.airwave.wallet.home` with the existing home stack. `HomeDestination` gains the list, add, and rename routes and drops the empty address-book route. Do not add an Activity. Do not add a Gradle dependency |
| Send wait | While an in-wallet send is in flight, the full-screen wait stays on the send form. Order is the existing 112dp tracing ring, then `approval.confirming`, then `approval.waitingChain`. The title is centered, semi-bold, about 17sp, 18dp under the ring. The lead is centered, muted, about 14sp, 8dp under the title. There is no signature line and no button. Failure still hides the wait and shows the error on the form. `MwaActivity` is unchanged |

## Still to decide before implementation

(empty)

## Not this version

| Item | Where it goes |
|------|----------------|
| Drag reorder | Unscheduled. The web wallet can reorder. This version keeps file order |
| Private send using the same picker | Unscheduled |
| A change to Mobile Wallet Adapter or to `MwaActivity` | Not this version |
| Editing a saved address in place | Not this version. Delete and add again |
| Import or export of the book | Not this version |

## Acceptance

From `android/`, set `JAVA_HOME` to the Android Studio JBR:

```text
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Hand-test on one Android emulator. Do not paste a key or an address into the repo.

1. The menu row Address book opens a page titled with that name, with back and a plus. With no cards, the body is `addressCards.empty`.
2. Plus opens Add. The button stays disabled for an empty address. A non-empty address that is not a Base58 public key keeps the button disabled and shows `addressCards.invalid` without a press. A valid address and an optional name, including an empty name, returns to the list and shows the name and a four-plus-four address. A second add of the same address stays on Add and shows `addressCards.duplicate`.
3. On a list row, the name and the shortened address do not navigate. Copy places the full address on the clipboard and shows the check. Rename changes only the name. Delete asks for confirmation; cancel keeps the row; confirm removes it. Opening rename for an id that is no longer in the file shows `addressCards.notFound` and does not write. Killing the process and unlocking again still shows the saved cards. A file that does not parse shows `addressCards.unreadable` and is not replaced.
4. On a signing account, Send → the book button → Address book lists those cards. Tapping one fills the recipient with the full address and returns to the form. The wallet tab still lists other local accounts and does not list the active account. A vault with no cards still shows `addressCards.empty` on that tab. A book file that does not parse shows `addressCards.unreadable` on that tab and does not change the file.
5. The vault file is unchanged by add, rename, and delete. MWA sign-and-send still behaves as in 0.9.0.

Unit tests cover trim, an empty name, the 15-character name limit, duplicate address, append order, and that unreadable bytes are not replaced, without a live key. The Gradle command above is the check.
