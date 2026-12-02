# 0.15.0 — Token-2022 Scaled UI Amount

- **Status:** `shipped` (2026-12-02). Matches the roadmap table. Changelog: [`changelog.md`](../../../changelog.md) heading `0.15.0 — 2026-12-02`.
- **Previous:** [0.14.0](../0.14.0/INDEX.md) (address book and send-wait copy, shipped). Holdings, activity, token detail, in-wallet send, and MWA sign approval stay on those screens. This version changes only how a Token-2022 Scaled UI Amount is shown and how a send amount is parsed.
- **Design demo:** [`wallet-overall-v1.html`](../../design-demos/wallet-overall-v1.html) phone frames `home-assets`, `home-activity`, `token-detail`, `send`, and `approve-sign-tx`. Those frames keep their row order, glyphs, titles, and buttons. The sample amounts in the HTML are not product data. This version does not add a control. Web `airicyu/airwave-wallet` 0.60.0 supplies the conversion. It does not supply popup pixel layout.
- **Changelog:** [`changelog.md`](../../../changelog.md) heading `0.15.0 — 2026-12-02`.

## Product

A Token-2022 mint with `scaledUiAmountConfig` is shown in scaled units, the same conversion the web wallet uses, so a split or a reinvested dividend lines up with a Jupiter-style balance. The chain transfer and the stored balance stay in raw smallest units. The user types the scaled amount. The app floors that text to raw before it builds the transfer.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.13.0 INDEX](../0.13.0/INDEX.md) (send amount, 50%, Max, and the raw transfer)
5. [0.11.0 INDEX](../0.11.0/INDEX.md) (Home Activity and the Helius key rule)
6. [0.7.0 INDEX](../0.7.0/INDEX.md) (sign-approval expected changes)

## Decided

| Topic | Decision |
|-------|----------|
| Where it shows | Home asset quantity, that row's USD total and sort key, token-detail amount, Home Activity lines built from a Helius enhanced payload, the send balance and the 50% and Max chips, and an SPL expected-change row on the MWA sign-approval screen. Native SOL and a mint with no usable multiplier stay on `BaseUnits.formatBaseUnits`. Signature-list activity rows stay unscaled. A watch account uses the same labels |
| Layout | No new row, glyph, title, or button. The five frames below keep the chrome already shipped. The HTML sample amounts are not product data. The muted overflow glyph on the `token-detail` and `send` frames is not drawn; 0.12.0 and 0.13.0 already omit it, and this version does not add it. This version changes only the quantity strings named in Where it shows |
| Home assets | Phone frame `home-assets`. Top row: the account pill (avatar, account name, copy) and the menu button. Then the section title `home.assets` (Assets / 資產 / 资产) and the refresh glyph. Then one row per holding, in the existing order: trust shield to the left of the token icon, the name, the quantity and symbol under the name, and the USD total at the end. Then the bottom tabs `home.assets` and `home.activity` (Activity / 活動 / 活动), with Assets selected. An empty list stays `home.noAssets`. This version changes the quantity and the USD text of a scaled mint only |
| Token detail | Phone frame `token-detail`, without the overflow button. Top bar is `ic_stroke_back` (`menu.back`) and the centered token name. Then a centered hero: the token icon, the token name, and `tokenDetail.send` (Send / 送出 / 发送) only when that account can sign. Then two rows: label `tokenDetail.amount` (Amount / 數量 / 数量) with the quantity and symbol, then label `tokenDetail.mint` (Mint / 鑄造 / 铸造) with Native or the shortened mint. This version changes only the amount value |
| Send | Phone frame `send`, without the overflow button. Top bar is back and the centered title `send.titleWithSymbol` (Send {symbol} / 送出 {symbol} / 发送 {symbol}). Then label `send.balance` (Balance: / 餘額: / 余额:) and the quantity plus symbol. Then label `send.amount` (Amount / 數量 / 数量), the amount field, and chips `50%` and `send.max` (Max / 全部 / 全部). Then label `send.recipient` (Recipient / 收款地址 / 收款地址), the address field, and the book button. A sticky button `send.confirm` (Confirm / 確認 / 确认) sits at the bottom. This version changes the balance text, the chip fills, and the Confirm parse. The buttons and the field order stay |
| Home activity | Phone frame `home-activity`. The same account pill and menu as Home assets. Then the section title `home.activity`. Then one row per transaction: token icons, kind (`activity.kind.send` Send / 送出 / 发送, `activity.kind.receive` Receive / 收到 / 收到, `activity.kind.swap` Swap / 互換 / 互换, or `activity.kind.tx` Transaction / 交易 / 交易), local time, the detail line, and the Orb glyph (`activity.openOrb`). Then the same two tabs, with Activity selected. This version changes only a scaled amount inside an enhanced send, receive, or swap detail. A Transaction row that is only a signature stays as it is |
| Sign approval | Phone frame `approve-sign-tx`. Account pill, site line, title `mwa.signTx.title` (Sign transaction / 簽署交易 / 签署交易). The expected-changes block is titled `mwa.signTx.changes` (Expected changes / 預期變動 / 预期变动). Each row keeps the trust shield, the token icon, the name, and one amount. The amount prefix is the existing `+` or `−` already drawn outside the number. Then the fee row and the instruction disclosure. Bottom buttons stay `mwa.reject` and `mwa.approve`. This version changes only an SPL amount's digits. Decline still returns the decline. The approval is not written to disk. The AI card on that frame stays as shipped in 0.7.0 and is not a new analysis path |
| Decimal type | The multiplier and the scaled quotient are `BigDecimal`. Raw chain units stay `BigInteger` built from digit strings. This version does not use `Double` or `Float` for an amount, a balance, a fee, a simulation delta, or a multiplier |
| Config | From `getAccountInfo` with `encoding` `jsonParsed` and `commitment` `confirmed`, read `result.value.data.parsed.info.extensions`. The entry whose `extension` is `scaledUiAmountConfig` supplies `state.multiplier`, `state.newMultiplier`, and `state.newMultiplierEffectiveTimestamp`. Each multiplier is a JSON number or a string matching `^\d+(\.\d+)?$`, parsed as `BigDecimal`, and kept only when it is greater than zero. The timestamp is a JSON number or a digit string, truncated toward zero to a whole second. A missing piece, a non-positive multiplier, or a failed parse omits that mint. There is no second extension |
| Current multiplier | Compare the device unix time in whole seconds with `newMultiplierEffectiveTimestamp`. When the clock is greater than or equal to that timestamp, the current multiplier is `newMultiplier`. Otherwise it is `multiplier`. A current multiplier that is not greater than zero is omitted. A current multiplier that compares equal to `1` is treated as absent, so the existing unscaled formatter stays |
| Fetch | Holdings asks only for mints whose token program is Token-2022. Activity asks for every mint string in that enhanced payload. Sign approval asks for every SPL delta mint. A chunk is up to 20 separate `getAccountInfo` calls with `encoding` `jsonParsed`, each through the existing `SolanaRpc` 15-second timeout. This is not `getMultipleAccounts`. One mint's failure or a missing extension omits that mint and does not fail the page. An empty mint list does not call RPC. The map lives in memory for that refresh or that approval. It is not written to a file or to preferences |
| Display | For a positive multiplier other than `1`: take the absolute raw, multiply by the multiplier with `BigDecimal`, round toward zero to a whole number (`RoundingMode.DOWN`), then divide by `10^decimals` with scale `decimals` and `RoundingMode.DOWN`. Format that magnitude like `BaseUnits.formatBaseUnits`: no thousands separator and no trailing zeros. The label itself has no leading minus. Activity and the sign-approval row keep the existing `+` or `−` prefix outside that label. A caller that passes a negative raw and does not add its own prefix may keep one leading minus. Decimals below 0 yield `0`. A raw of 0 yields `0`. A holdings row whose scaled label is `0` is omitted, matching the web skip of a zero UI amount |
| USD | Jupiter `usdPrice` is the price of one scaled unit. Multiply that price by the scaled quotient above, then half-up to two decimal places for the label and for the sort key. A mint with no multiplier still uses raw divided by `10^decimals`. A missing price still leaves the USD slot empty |
| Send | The balance line, 50%, and Max use the display rule on the row's stored raw. 50% is half that raw toward zero (`divide` by 2) and is disabled when that half is not greater than zero. Max for a token is the full raw. Max for native SOL is unchanged and does not use a multiplier. The typed text is still digits with one optional fraction. A fraction longer than `decimals` is invalid. When the row has a current multiplier other than `1`, Confirm parses with `ui × 10^decimals ÷ multiplier`, rounded toward zero to a whole `BigInteger`. Zero and an unparsable string stay invalid. The version-1 transfer, the balance check, and the fee reserve still use that raw integer. A row with no multiplier keeps the 0.13.0 digit parse |
| Activity | Only a Mainnet enhanced row applies the map. A send, receive, or swap leg scales `rawTokenAmount.tokenAmount` when that field is integer digits. A leg that has only a decimal `tokenAmount` string stays unscaled. Native SOL legs stay lamports divided by `10^9`. The existing `−` or `+` stays outside the scaled magnitude. The multiplier is the current one. This version does not look up the multiplier at the transaction's block time |
| Sign | After simulation, each SPL delta with a mint, an absolute raw digit string, and decimals replaces the magnitude when that mint is in the map. The existing `+` or `−` stays outside that magnitude. Native lamports stay on `formatBaseUnits` with 9 decimals. A fetch failure leaves the unscaled magnitude. The signed bytes do not change |
| Copy | No new catalog key. Existing amount labels stay |
| Files | Conversion and config parsing live next to `BaseUnits` under `com.airwave.wallet.holdings`. The mint fetch is a separate type that calls `SolanaRpc`. Holdings, activity mapping, send rules, and the sign-approval delta label call those types. Do not add an Activity. Do not add a Gradle dependency |

## Still to decide before implementation

(empty)

## Not this version

| Item | Where it goes |
|------|----------------|
| Raw and scaled shown side by side | Not this version |
| Historical multiplier at the activity row's block time | Not this version. Activity uses the current multiplier |
| Private balances, Shield, Unshield, private send | Unscheduled. This app has no private-balance flow |
| SNS recipient names | Not this version |
| Wallet-driven approval switch | [backlog/wallet-driven-approval.md](../backlog/wallet-driven-approval.md). This version does not add it |
| A new settings row or a new storage file for multipliers | Not this version |
| Persisting an in-flight MWA approval | Forbidden. The multiplier map for an approval stays in memory |

## Acceptance

From `android/`, set `JAVA_HOME` to the Android Studio JBR:

```text
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Hand-test on one Android emulator with a Mainnet signing account that holds one Token-2022 mint whose current multiplier is not 1, plus one mint that has no `scaledUiAmountConfig`. Do not paste a key, an address, or an API key into the repo.

1. On Home assets, the scaled mint's quantity matches the web wallet's scaled label for the same raw and multiplier, within the shared trim. Its USD total uses that scaled quantity, so it is not short by the multiplier. The unscaled mint and native SOL still match `formatBaseUnits`.
2. Token detail for the scaled mint shows that same quantity. Send shows it as the balance. 50% and Max fill the scaled label of half the raw and of the full raw. Confirm builds a transfer whose token amount is the floored raw, not the scaled decimal text.
3. Home Activity on Mainnet, with a stored Helius API key, shows scaled amounts on enhanced send, receive, or swap lines for that mint. A signature-list row on another cluster stays unscaled.
4. An MWA sign approval whose simulation changes that mint shows the scaled amount on the expected-change row. Native SOL on that screen stays in lamports. Declining still returns the decline. The approval is not written to disk.

Unit tests, with no live key, cover: timestamp picks `newMultiplier` or `multiplier`; a multiplier of `1` and a failed mint omit scaling; display truncates toward zero; parse floors to raw and rejects zero; USD uses the scaled quotient; activity and a sign delta keep the minus sign. The Gradle command above is the check.

## Tracks

1. Pure config, current multiplier, display, and parse, with unit tests.
2. Mint fetch and holdings quantity plus USD.
3. Token detail and send balance, chips, and Confirm parse. The transfer amount stays raw.
4. Enhanced activity labels.
5. MWA sign-approval SPL delta labels.
