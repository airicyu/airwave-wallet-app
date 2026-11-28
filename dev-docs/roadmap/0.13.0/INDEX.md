# 0.13.0 — Send a token

- **Status:** `shipped` (2026-11-28). Matches the roadmap table. Changelog: [`changelog.md`](../../../changelog.md) heading `0.13.0 — 2026-11-28`.
- **Previous:** [0.12.0](../0.12.0/INDEX.md) (token detail, shipped). Assets, accounts, fees, and MWA stay as shipped.
- **Design demo:** [`wallet-overall-v1.html`](../../design-demos/wallet-overall-v1.html) phone frames `send` and `send-pick-address`. The demo's sample amounts and names are not the product data. This version does not draw the muted overflow glyph on `send`. The web send form has no overflow action. Wallet-driven send does not open the approval screen. That screen stays on `MwaActivity`.

## Product

From token detail, a signing account opens a send form for that holding. Confirm builds one unsigned version-1 transfer, shows the tracing-ring wait, signs, and submits. It does not open an approval screen. A confirmed send returns to Home assets. Failure stays on the form. Mobile Wallet Adapter approval is unchanged.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.12.0 INDEX](../0.12.0/INDEX.md) (token detail and who may see Send)
5. [0.9.0 INDEX](../0.9.0/INDEX.md) (sign then submit)
6. [0.7.0 INDEX](../0.7.0/INDEX.md) (approval chrome)

## Decided

| Topic | Decision |
|-------|----------|
| Entry | On token detail, the existing Send control navigates. It pushes `HomeDestination.TokenSend` on the home stack in the main wallet activity. It does not start `MwaActivity`. A watch account still has no Send control. `tokenDetailId` stays set. Lock and process death clear the form and any in-flight send |
| Form | One sub-page. Top bar is `ic_stroke_back` (content description `menu.back`, pops to token detail) and the centered title `send.titleWithSymbol` with that row's `symbol`. No overflow control. Then a balance block: label `send.balance` and the value `BaseUnits.formatBaseUnits` of the row `raw` and `decimals`, one space, then `symbol`. Then the amount row: label `send.amount`, one text field with placeholder `0`, then two chips `50%` and `send.max`. Then the recipient row: label `send.recipient`, one text field with placeholder `send.recipientPlaceholder`, and a 44dp book button. The glyph is the two-path stroke `M4 19.5A2.5 2.5 0 0 1 6.5 17H20` and `M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z`. Its content description is `addressCards.pick`. Tapping it pushes `HomeDestination.SendPickAddress`. A sticky primary button labeled `send.confirm` sits at the bottom. Confirm is disabled until the amount and the recipient both pass the rules below. There is no second confirm step on this page |
| Amount | The field is a decimal string. `50%` sets the field to half the row's `raw` `BigInteger` (integer division by 2), formatted without a thousands separator and without trailing zeros. It is disabled when that half is zero. `send.max` for a non-native row sets the field to the full `raw`. For native SOL it sets `raw` minus `5000` minus the stored `defaultPriorityFeeLamports` parsed as `BigInteger`. It is disabled when that result is not greater than zero. Parsing and formatting use digit strings and `BigInteger` only. This version does not apply a scaled-UI multiplier. Zero and a fraction longer than `decimals` are invalid |
| Recipient | Trimmed text must decode as a 32-byte Ed25519 public key in Base58. Anything else keeps Confirm disabled. The book picker may replace the field |
| Pick address | Phone frame `send-pick-address`. Back pops to the send form and keeps the typed draft. Centered title `addressCards.pick`. No overflow. Two tabs: `addressCards.tabWallet` then `addressCards.tabCards`. On open, the wallet tab is selected. The wallet tab lists every local account except the active one. Each row is one card: a 16dp circle with a 2dp stroke, then the account name, then the address shortened with `BurnerKeys.short` (four characters, an ellipsis, four characters). No row is pre-selected. Tapping a row writes that address into the recipient field and pops to the send form. When that list is empty, the tab shows `send.pickNone` and no row. The address-book tab shows `addressCards.empty` and does not add, edit, or store a contact. This version does not create an address book |
| Build | Confirm, when enabled, builds one unsigned version-1 transaction on the device. Fee payer is the active signing address. Native SOL (`HoldingIds.NATIVE`) is one system transfer of the parsed raw amount. Any other row uses that row's `tokenProgram`: `TransferChecked` of the parsed raw amount and `decimals`, from the sender associated token account to the recipient associated token account. When the recipient account does not exist, the transaction also creates it with the idempotent associated-token instruction, paid by the sender. A row that is not native and has no `tokenProgram` fails the build and stays on the form. Before build, the app reads the confirmed balance: SOL via `getBalance`, a token via that associated account's amount. The amount must fit. Native SOL must also leave at least `5000` plus the stored priority-fee lamports. Creating an account must also leave that reserve plus the rent for a 165-byte token account. Failure shows one line under the fields and does not open approval. Over-balance, a native amount that would leave less than the reserve, and rent that does not fit all use `send.buildFailed`. A non-native row with no `tokenProgram` uses `send.unsupported`. Rent for a missing recipient token account is `getMinimumBalanceForRentExemption` of 165 bytes, parsed as `BigInteger`. The message includes the latest confirmed blockhash. This build follows the web wallet send. The provisional message sets the compute-unit limit to 1,400,000 and the loaded-accounts data size limit to 67,108,864. The priority fee is `settings.defaultPriorityFeeLamports` parsed as `BigInteger`; a missing or negative value is 0. One simulation uses `sigVerify` false and `replaceRecentBlockhash` false. If that simulation fails, the build stops and the form shows `send.rejected`. On success, the compute-unit limit written is `ceil(unitsConsumed × 5 / 4) + 6000`, clamped from 10,000 through 1,400,000. The loaded-accounts data size limit is the smallest positive multiple of 32,768 that covers the measured size; a measured 0 becomes 32,768. Native SOL balance is only the confirmed `getBalance`. A token source account must exist and be owned by that row's token program, or the form shows `send.buildFailed`. Integer math only. No new Gradle dependency |
| Pending | The unsigned bytes, the blockhash expiry height, and any broadcast signature live only in memory on `WalletModel` for this send. They are not written to preferences or a file. A second Confirm replaces them only after the previous send has settled or been rejected. Process death drops them. The UI does not scan disk for them |
| Submit | Confirm does not open an approval screen. While the send is in flight, the screen is the web send-status mark: the 112dp three-arc ring (`#9945ff`, `#5b8cff`, `#14f195`) centered on `AirwaveColors.Bg`, with no title and no extra line. The send form stays underneath. The app builds one unsigned version-1 transfer with the stored default priority fee, signs it with the unlocked vault seed, and submits with the same `sendTransaction` path as 0.9.0, then waits until the signature is `confirmed` or 60 seconds pass. Success clears the form, pops to the assets tab, and refreshes holdings. A build, submit, or confirm failure hides the spinner and shows the error under the fields. The transaction approval screen stays on `MwaActivity` for an external sign or sign-and-send request. This path does not open `MwaActivity` and does not return a result to a dApp |
| Copy | `send.titleWithSymbol`: Send {symbol} / 送出 {symbol} / 发送 {symbol}. `send.balance`: Balance: / 餘額: / 余额:. `send.amount` already exists. `send.max`: Max / 全部 / 全部. `send.recipient`: Recipient / 收款地址 / 收款地址. `send.recipientPlaceholder`: Base58 address / Base58 地址 / Base58 地址. `send.confirm`: Confirm / 確認 / 确认. `addressCards.pick`: Choose address / 選擇地址 / 选择地址. `send.pickNone`: No other wallets / 沒有其他錢包 / 没有其他钱包. `send.buildFailed`: Not enough balance to send this. / 餘額不夠送出。 / 余额不够发送。 `send.unsupported`: This token cannot be sent. / 這個代幣無法送出。 / 这个代币无法发送。 `addressCards.tabWallet`: Wallet / 錢包 / 钱包. `addressCards.tabCards`: Address book / 地址簿 / 地址簿. `addressCards.empty`: No addresses yet / 還沒有地址 / 还没有地址. The `50%` chip is the literal `50%` in every locale |
| Files | New screens under `com.airwave.wallet.home`. Transaction build under `com.airwave.wallet.solana`. `HomeDestination` gains `TokenSend` and `SendPickAddress`. Do not add an Activity. Do not add a Gradle dependency |
| Shared RPC | `SolanaRpc` posts one JSON-RPC call and returns the response text. Send, sign-transaction, and holdings call it. Holdings still parses that text. Sign-transaction still treats a JSON-RPC `error` object as failure. Send still keeps the error message on the result. Every caller uses a 15-second connect timeout and a 15-second read timeout. Token detail and send draw `HomeBackBar`. `SubTopBar` stays the settings and account bar |

## Still to decide before implementation

(empty)

## Not this version

| Item | Where it goes |
|------|----------------|
| Saving, editing, or deleting address-book contacts | Unscheduled. The address-book tab stays empty |
| Private send, shield, and unshield | Unscheduled |
| A change to Mobile Wallet Adapter methods or to `MwaActivity` | Not this version |
| Scaled UI amount | Not this version. The form uses the row `decimals` |
| Optional AI on the approval screen | Unscheduled |

## Acceptance

From `android/`, set `JAVA_HOME` to the Android Studio JBR:

```text
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Hand-test on one Android emulator with a signing account that can show native SOL and one SPL or Token-2022 row. Do not paste a key or an address into the repo.

1. On token detail for SOL, Send opens a page titled with that symbol, with back, the formatted balance, amount, `50%`, Max, recipient, the book button, and Confirm. Confirm stays disabled for an empty amount, for `0`, and for a recipient that is not a Base58 public key. Max on SOL sets the field to the raw balance minus 5000 minus the stored priority fee. Back returns to token detail.
2. The book button opens Choose address with the wallet tab selected. Each other local account is a circle, a name, and a four-plus-four address. Tapping one fills the recipient and returns to the form. The address-book tab shows the empty line and does not save a contact. A vault with only the active account shows `send.pickNone` on the wallet tab.
3. On a token row, Confirm with an amount above the holding stays on the form and shows `send.buildFailed`. It does not open approval.
4. A valid SOL amount within the balance, after Confirm, opens the existing approval screen on the main activity with site `Airwave` and no Apply control. Reject returns to the form with the same amount and recipient. Approve submits. After confirmation the app is back on the assets tab. Killing the process during approval does not restore that pending send.
5. A token row with a `tokenProgram` builds a transfer for that program. A watch account still has no Send control. MWA sign-and-send still behaves as in 0.9.0.

Unit tests cover amount parsing, half and max with `BigInteger`, the SOL reserve, and whether Confirm is enabled, without a live key. The Gradle command above is the check.
