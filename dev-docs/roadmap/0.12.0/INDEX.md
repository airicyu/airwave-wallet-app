# 0.12.0 — Token detail

- **Status:** `shipped` (2026-11-27). Matches the roadmap table. Changelog: [`changelog.md`](../../../changelog.md) heading `0.12.0 — 2026-11-27`.
- **Previous:** [0.11.0](../0.11.0/INDEX.md) (home activity and the settings fee page, shipped). Assets, accounts, and MWA stay as shipped.
- **Design demo:** [`wallet-overall-v1.html`](../../design-demos/wallet-overall-v1.html) phone frame `token-detail`. The back control, centered token name, 64dp icon, the name again under the icon, the send control, and the two meta rows are the visual contract. The demo's Solana sample is not the product data. The muted overflow glyph is drawn. This version does not open the `send` frame.

## Product

Tapping an asset row on Home opens a read-only detail page for that in-memory holding. The page shows the name, icon, formatted amount, and either Native or the mint. It does not fetch, sign, or send.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)

## Decided

| Topic | Decision |
|-------|----------|
| Entry | On the assets tab, when the phase is Ready or Idle and at least one row is shown, the whole asset row is one hit target. Tapping it sets `WalletModel.tokenDetailId` to that row's `id` and pushes `HomeDestination.TokenDetail`. A later tap replaces `tokenDetailId` before the push. Guide, skipped, loading, and failed phases do not navigate. The activity tab does not open this page |
| Id | `tokenDetailId` is one nullable string on `WalletModel`, in memory only. It is not written to preferences or to a file. `pop` and `lock` clear it. `HomeShell` branches to `TokenDetailScreen` when the top destination is `TokenDetail` |
| Row | The page reads the current `HoldingsSnapshot` in memory and shows the row whose `id` equals `tokenDetailId`. It does not write the vault, preferences, or a second file. It does not start a holdings fetch. While the phase is Loading, the page stays even if the row list is empty. When the phase is Ready, Idle, Failed, Guide, or Skipped and no row has that id, the page pops to Home. Locking or process death drops the snapshot as it does today, and the page is not restored |
| Account | The row is the one Home assets already shows for the active account, including a combined account's current-wallet address. A watch account may open the page. The page does not sign. The Send control is shown only when the active account can sign, matching the web `canWalletSendFromActiveAccount` rule: a non-combined account shows it when `canSign()` is true; a combined account shows it when the account row whose address equals the combined account's current address `canSign()`. A watch account, and a combined account whose current address is a watch account, do not show Send |
| Screen | One sub-page on the existing home stack. Do not use `SubTopBar`. The top bar is the existing back glyph `ic_stroke_back` (content description `menu.back`, pops to Home) and the token `name` centered. There is no overflow control. The web `TokenDetailView` has no overflow, so this page does not draw `ic_kebab`. Then a centered hero: `TokenIcon` at 64dp, the same composable the asset row uses at 40dp. Under the icon, the token `name` again. The amount is not drawn in the hero. Under that name, when Send is shown, a stroke button with the web send glyph (`ic_stroke_send`, paths `M5 19L19 5` and `M9 5h10v10`) and the label `tokenDetail.send`. Its tap does nothing. Then two full-width rows. Each row is a muted label on the left and a value on the right. The first label is `tokenDetail.amount` and the value is `BaseUnits.formatBaseUnits` of that row's `raw` and `decimals`, one space, then `symbol`. The second label is `tokenDetail.mint`. When `id` is `HoldingIds.NATIVE`, the value is `tokenDetail.native` and there is no copy control. Otherwise the value is the first 4 characters, `…`, and the last 4 characters of `id`, and the existing `CopyIcon` copies the full `id`. No USD line, no trust shield, no privacy shield, no third row |
| Copy | Back keeps the existing `menu.back` (Back / 返回 / 返回). `tokenDetail.send` matches web `send.action`: Send / 送出 / 发送. `tokenDetail.amount` matches web `send.amount`: Amount / 數量 / 数量. `tokenDetail.mint` matches web `token.mint`: Mint / 鑄幣 / 铸币. `tokenDetail.native` matches web `token.native`: Native / 原生 / 原生. Copy uses the existing `accounts.copy` and `copy.copied` |
| Amount | The displayed amount uses the existing `BaseUnits.formatBaseUnits` on the row's `BigInteger` raw units and integer decimals. This version does not add, subtract, multiply, or divide that amount, and does not parse it with `double` |
| Files | The screen is a new file under `com.airwave.wallet.home`. `HomeDestination` gains `TokenDetail`. `AppStrings.kt` gains the keys above and is not split. Do not add a Gradle dependency. Do not add an Activity |

## Still to decide before implementation

(empty)

## Not this version

| Item | Where it goes |
|------|----------------|
| Send SOL or send a token, including the `send` and `send-pick-address` frames | Unscheduled |
| Address book, connected sites, about | Unscheduled. Those menu rows stay the existing empty pages |
| The web privacy Shield action on this page | Unscheduled. This app has no private-balance flow |
| Combined-account merged balances | Unscheduled. This page uses the current assets row only |
| AI on this page | Unscheduled |
| A new network read for this page | Not this version |

## Acceptance

From `android/`, set `JAVA_HOME` to the Android Studio JBR (this machine: `C:\Program Files\Android\Android Studio\jbr`):

```text
java -classpath gradle\wrapper\gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Hand-test on one Android emulator with an account whose assets tab already shows native SOL and one SPL or Token-2022 row. Do not paste a key or an address into the repo.

1. On a signing account, tapping the SOL row opens a page whose title is the SOL row's name, with back, a 64dp icon or the empty icon slot, that name again, a Send button with the send glyph, then Amount with the same formatted balance the assets row shows, and Mint with Native and no copy control. Tapping Send does not leave the page. Back returns to the assets list. A watch account opens the same page without the Send button.
2. Tapping a token row shows that row's name, the same formatted amount and symbol, and Mint as the first 4 and last 4 characters of the mint with a copy control. Copy places the full mint on the clipboard. The page does not show a sign flow.
3. Assets, activity, accounts, and MWA sign-and-send still behave as in 0.11.0. Killing the process does not restore this page without opening the assets row again.

Unit tests assert the mint-row key `tokenDetail.native` for a native row, the 4 + ellipsis + 4 shortening for a non-native row, and whether Send is shown for a signing account, a watch account, and a combined account, using `BigInteger` raw units. The hand-test asserts the localized Native label. Do not put a live key in a test. The Gradle command above is the check. The Windows JBR path is only an example of where `JAVA_HOME` may point.
