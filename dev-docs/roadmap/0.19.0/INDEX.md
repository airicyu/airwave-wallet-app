# 0.19.0 — Close empty token accounts

- **Status:** `shipped` (2026-12-06). Matches the roadmap table. Changelog: [`changelog.md`](../../../changelog.md) heading `0.19.0 — 2026-12-06`.
- **Previous:** [0.18.0](../0.18.0/INDEX.md) (shipped).
- **Idea:** The backlog file for this idea was removed on ship.
- **Screen:** Phone frames in [`dev-docs/design-demos/0.19.0-close-empty.html`](../../design-demos/0.19.0-close-empty.html). Home chrome that this version does not change stays [0.3.0](../0.3.0/INDEX.md) assets list inside the [overall](../../design-demos/wallet-overall-v1.html) `home-assets` shell: account pill, menu, `home.assets` heading, refresh, bottom tabs.

## Product

On Home Assets, for the account being viewed, the user can select token accounts whose quantity is 0, confirm once, and have the wallet sign and submit. Rent returns as SOL to that token account's owner. A set that does not fit in one transaction is split. One failure does not cancel the others. This is not a dApp method and does not open `MwaActivity`. Wallet-driven sends stay on the auto-approval path from [backlog/wallet-driven-approval.md](../backlog/wallet-driven-approval.md): Close-empty keeps this confirm screen, and Confirm signs and submits in the home session. There is no second approval page.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.13.0 INDEX](../0.13.0/INDEX.md) (version-1 build, simulate, priority fee, in-memory submit)
5. [0.3.0 INDEX](../0.3.0/INDEX.md) (holdings omit a zero balance; this scan is separate)

## Decided

| Topic | Decision |
|-------|----------|
| Empty | A token account still exists and its amount is the digit string `0`. A positive balance is not closed. The native SOL account is not in the list. Wrapped SOL mint `So11111111111111111111111111111111111111112` with amount `0` may be closed. The reclaimed lamports are that token account's lamports |
| Who | Only accounts whose owner equals a signing address of the account being viewed. A signing account scans that address. A combined account scans each signing member and skips watch members. A watch account, or a combined account with no signing member, has no control. A close authority that exists and is not that owner is omitted |
| Token-2022 | No extensions, not frozen, amount `0`, owner matches: included. Any extension, or frozen: omitted. Legacy Token with amount `0`, not frozen, and matching owner: included |
| Scan | `getTokenAccountsByOwner` on the current RPC for the legacy token program and for Token-2022, for each signing address. Holdings rows stay as 0.3.0 left them and are not the source of this list. A full failure hides the control. A partial failure shows the accounts that were read. The list lives in memory on the home session. Refresh of holdings also refreshes this scan. Switching the active account, cluster, or RPC drops the list and scans again |
| Entry | Only on the Assets heading row, immediately left of the existing refresh control. `ic_stroke_recycle` copies the six `path` `d` values from web `IconRecycle` (`StrokeIcon.tsx`), 24 viewport, stroke 1.8, round caps and joins. When the count is greater than 0 the tint is `#3DDC84`, a badge shows the count, and a tap opens Pick. The dim glyph and the absent glyph do not navigate. When the count is 0 and at least one signing address exists, the same glyph stays at 32% opacity, shows no badge, and does not navigate. The glyph is absent when there is no signing address, while the scan has not finished, or when every `getTokenAccountsByOwner` call for every signing address failed. Any other mix shows the accounts that were read, including the dim glyph when that set is empty. Activity does not show it. The top bar does not show it |
| Pick | `HomeBackBar` with `closeEmpty.pickTitle`. No menu on this bar. Back pops to Home Assets and keeps the in-memory checks. First row is select-all. It is checked only when every listed row is checked. One tap checks all. The next tap clears all. Each account row is a checkbox, the display name, the token-account address as first 4, ellipsis, last 4, and the rent in SOL. A combined list inserts, before that member's rows, one heading line: member name, middle dot, member address as first 4, ellipsis, last 4. That heading is the group line in the Pick phone frame. A single signing account has no group headings. The dock reads `closeEmpty.selected` with the selected count and the transaction count from the pack function. Next is disabled when nothing is selected. Selecting more than one transaction can hold is allowed. A member who is a watch account, or who has no vault signing seed, is not scanned |
| Confirm | `HomeBackBar` with `closeEmpty.confirmTitle`. The hero is `+` plus the selected rent sum in SOL, tint `AirwaveColors` success green used by positive amounts, then `closeEmpty.summary` with the account count and the transaction count. The fee card has three rows: `closeEmpty.fee` (signature plus priority, suffixed ` SOL`), `closeEmpty.signatureFee`, `closeEmpty.priorityFee`. Under that, one heading per transaction, `closeEmpty.txGroup` with the 1-based index and the account count in that transaction, then the same name, short address, and rent as the pick row, without checkboxes. The dock button is `closeEmpty.confirm`. Back returns to pick and keeps the checks |
| Fees | Each transaction has one required signature. Signature fee is `5000` lamports times the transaction count. Priority fee for one transaction is `settings.defaultPriorityFeeLamports` parsed as `BigInteger`, or 0 when missing or negative, matching [0.13.0](../0.13.0/INDEX.md). The card sums those across transactions. Lamports use `BigInteger`. SOL text is `BaseUnits.formatBaseUnits(lamports, 9)`. The hero uses `AirwaveColors.Ok` (`#4ECB8D`). The hero rent is not reduced by fees |
| Compute | Entering confirm builds each unsigned version-1 message with compute-unit limit `1400000`, simulates each once with `sigVerify` false and `replaceRecentBlockhash` false, then writes `SignTxMath.v1SendLimit` and the stored priority fee the same way send does. A failed simulation leaves the fee rows as `closeEmpty.unknown` and disables Confirm. Confirm does not simulate again and does not replace the written limit |
| Pack | One transaction holds Close instructions for one owner and one token program. Destination is that owner. Legacy and Token-2022 are not mixed. Greedy fill stops before the serialized transaction would pass 1232 bytes, then starts another transaction. The dock count and the confirm groups call this pure function. The count is not hardcoded |
| Submit | Confirm signs every transaction first, with no RPC inside the sign loop, using the seed of that owner. If a selected owner's seed is missing, abort with no signature and no submit and show `closeEmpty.stale`. It then submits them together. One rejection, expiry, or on-chain error does not cancel the others. The wait screen stays until every transaction is classified. This does not open an approval route and does not call Mobile Wallet Adapter |
| Wait | The wait body is the same tracing ring as in-wallet send: `SendAurora`, then `closeEmpty.confirming` at 17sp, then `closeEmpty.waiting` at 14sp, centered on `AirwaveColors.Bg`. There is no back bar and no single green circle. The screen opens as soon as Confirm is pressed, including while the stale read and signing run. Back does nothing. A stale result pops back to Confirm |
| Result | Title `closeEmpty.resultTitle`. Back does nothing. Hero is `+` plus lamports of transactions that landed and succeeded, in SOL. Subtitle is `closeEmpty.txCount` with the transaction count. Three rows: `closeEmpty.confirmed`, `closeEmpty.failed` (landed with an error), `closeEmpty.expired` (not landed: rejected, preflight failure, blockhash expiry, or timeout). Dock `closeEmpty.done` pops to Home Assets and refreshes holdings and the scan. There is no retry button |
| Stale | Before the sign loop, each selected account is read again. Missing, amount not `0`, owner mismatch, frozen, a new Token-2022 extension, a changed `defaultPriorityFeeLamports`, or a missing owner seed aborts the wave with no signature and no submit. One line of `closeEmpty.stale` sits under the hero. The fee card and groups stay. Confirm stays enabled. A later tap runs the stale read again. No signature until that read passes |
| Memory | The list, the checks, the unsigned bytes, and the result stay in the home session. They are not written to the vault or to preferences. Process death drops them. Locking clears the checks and the unsigned bytes and does not unsend a transaction already broadcast |
| Copy | New keys in all three catalogs. English: Reclaim rent; No empty accounts to close; Reclaim rent; Select all; {n} selected · {m} transactions; Next; Confirm reclaim; {n} accounts · {m} transactions; Network fee; Signature fee; Priority fee; Transaction {i} · {n}; Confirm; Confirming; Waiting for this wave to finish; Reclaim result; {m} transactions; Confirmed; Failed on-chain; Expired; Done; Unknown; This list is out of date. Go back and choose again. Traditional Chinese: 收回租金; 沒有可收回的空帳戶; 收回租金; 全選; 已選 {n} · {m} 筆交易; 下一步; 確認收回; {n} 個帳戶 · {m} 筆交易; 手續費; 簽名費; 優先費; 交易 {i} · {n}; 確認; 確認中; 等待這一波結束; 收回結果; {m} 筆交易; 已確認; 鏈上失敗; 已過期; 完成; 未知; 清單已過期，請返回重選。 Simplified Chinese: 收回租金; 没有可收回的空账户; 收回租金; 全选; 已选 {n} · {m} 笔交易; 下一步; 确认收回; {n} 个账户 · {m} 笔交易; 手续费; 签名费; 优先费; 交易 {i} · {n}; 确认; 确认中; 等待这一波结束; 收回结果; {m} 笔交易; 已确认; 链上失败; 已过期; 完成; 未知; 清单已过期，请返回重选。 Keys in order: `closeEmpty.reclaim`, `none`, `pickTitle`, `selectAll`, `selected`, `next`, `confirmTitle`, `summary`, `fee`, `signatureFee`, `priorityFee`, `txGroup`, `confirm`, `confirming`, `waiting`, `resultTitle`, `txCount`, `confirmed`, `failed`, `expired`, `done`, `unknown`, `stale` |
| Names | A mint that matches a current holding row uses that row's symbol. Wrapped SOL with no row uses `wSOL`. Any other mint uses first 4, ellipsis, last 4. No extra name lookup |
| Files | Pure pack and fee functions, a scan that is not `HoldingsFetch`, and Compose routes on the existing home stack. No new Activity. No new Gradle dependency. Do not change `versionCode`. On ship, `versionName` becomes `0.19.0` |

## Still to decide before implementation

(empty)

## Not this version

| Item | Where it goes |
|------|----------------|
| Closing an account that still has a balance, or burning tokens | Not this version |
| Closing the native SOL account | Not this version |
| Token-2022 accounts that have any extension | Not this version |
| Sweeping rent from several owners into one address | Not this version |
| A Settings switch, or a second approval page, for wallet-driven transactions | [backlog/wallet-driven-approval.md](../backlog/wallet-driven-approval.md) |
| Private balance, SNS names | [backlog/INDEX.md](../backlog/INDEX.md) |
| Changing send, Activity paging, or MWA approval | Their shipped INDEXes |

## Tracks

### Track 1 — Scan and entry

Scan closable accounts and draw the recycle control on Assets. The live tap is not wired in this Track. Check: the green or dim glyph matches the entry sentence, and Pick does not open yet.

### Track 2 — Pack, pick, confirm

Pure pack and fee functions, pick, and confirm. A tap on the live glyph opens Pick. The dim glyph does not. Confirm does not sign or submit. Check: Pick and Confirm render as the frames, the live glyph opens Pick, and Confirm does not sign.

### Track 3 — Sign, submit, result

Stale check, sign, submit, wait, result, then refresh. No approval route. Check: acceptance item 3.

## Acceptance

From `android/`:

```text
./gradlew :app:testDebugUnitTest :app:lintDebug
```

Hand-test on one Android emulator. Do not paste a key or an address into the repo.

1. Assets with at least one empty token account shows the green recycle glyph and a count, left of refresh. Tapping it opens Pick. Activity does not show the glyph. A watch account does not show the glyph. Zero closable accounts on a signing account shows the dim glyph with no badge, and tapping it does not open Pick.
2. Pick can select all. Next stays disabled with nothing selected. The dock transaction count matches the confirm groups. Two programs for one owner are not in the same transaction.
3. Confirm shows rent before fees, and fee rows equal `5000` lamports per transaction plus the stored priority fee per transaction. Confirm signs and submits without an approval screen. One failed transaction does not cancel the others. The result shows confirmed, failed, and expired counts. Done returns to Assets and the closed account is gone from a new scan.
4. A stale account or a changed priority fee does not sign. Locking or killing the process drops the unsigned bytes.

Unit tests cover the pack function: same owner and program stay together until 1232 bytes, a second program starts a new transaction, two calls return the same groups, and the fee sum is signature plus priority with `BigInteger`.
