# Implementation review — 0.20.0 Airwave Wallet App

- Date: 2026-12-06 (Asia/Hong_Kong)
- Round: **initial**
- Role: implementation review (does not change code)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`how.md`](how.md); [`reasoning.md`](reasoning.md); [`../HANDOFF.md`](../HANDOFF.md); phone frames [`../../../design-demos/0.20.0-sns-names.html`](../../../design-demos/0.20.0-sns-names.html)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4
- Working tree: uncommitted edits on `750315a`. New `sns/` sources and tests, `ResolvedRecipientLine.kt`, and edits to the address book, send form, `WalletSend`, `WalletModel`, and `AppStrings`. Docs for 0.20.0 are untracked.
- **Verdict:** cannot ship. Open HIGH: none. `:app:testDebugUnitTest` passed (75 tests, 0 failures). `:app:lintDebug` failed on one error outside this version's diff. The public Send and address-book hand test was not walked. `emulator-5554` was on Wallet locked / Password. No password was entered.

## Findings

### HIGH

None.

### MEDIUM

| ID | Status | Basis |
|----|--------|-------|
| M1 | closed | The line now uses `padding(top = 10.dp)` and `heightIn(min = 28.dp)`. |

### LOW

| ID | Status | Basis |
|----|--------|-------|
| L1 | open, non-blocking | `sendRecipient` no longer has `private set`. A direct write would skip `updateSendRecipient` and `armSnsResolve`. Current send and pick call sites still go through `updateSendRecipient`. |
| L2 | open, non-blocking | `SnsResolveTest.burstKeepsOneTimerAndTheGap` drives `SnsSchedule.Timer`. The send form does not call that class. It cancels `resolveJob`, waits with `SnsSchedule.waitMs`, and drops a body when `sendGen` or the finished name no longer matches. On reading, that path keeps one timer, waits 1000 ms after `lastLookupAt`, and does not paint a stale address. |
| L3 | open, non-blocking | The pill sets `contentDescription` to the full address and copies that address on click. `CopyIcon` inside the pill is its own control, so the pill is not a single semantics node. |

`SnsName.finished` trims, lowercases, and matches `^[a-z0-9-]{1,32}\.sns$`. `SnsProxy` builds `GET https://sdk-proxy-v2.sns.id/resolve/{domain}?rpc={rpc}` with `HttpURLConnection`, 20-second connect and read timeouts, and `parse` accepts only `s` `ok` plus a 32-byte Base58 `result`. Other statuses, a bad `result`, and thrown transport errors return null. The proxy URL and body are not logged. No SNS Gradle dependency was added. `clearSendForm` runs when the send destination is left: it cancels the job, bumps `sendGen`, and clears the pill. `lastLookupAt` stays on `WalletModel`. Confirm of a public key calls `startSend` with that key and does not call the proxy. Confirm of a finished name sets `sendConfirmHeld`, resolves again, and `SnsSchedule.confirm` submits only when the parsed address equals the pill. A different address updates the pill. A null parse clears the pill. A changed field or generation drops the body. The button stays disabled while `sendConfirmHeld` is true.

An address card is `{ id, name, address }` with no `sns` key. An sns card is `{ id, name, sns }` with no `address` key. `readCard` returns null for both keys, neither key, an empty `sns`, or an `sns` that is not finished, and `parse` then fails the whole file. Rename copies only `name`. List, delete, rename subtitle, and send pick use `line()` / `target()`. Copy is drawn only when `address` is non-null. Add does not call the proxy. The book mark uses `ic_stroke_book` at 14dp, tint `AirwaveColors.Accent` (`#3D9CF0`), content description `addressCards.pick`, and sits before the pill or before `-`. Catalog strings match the decided English, zh-Hant, and zh-Hans lines.

No architecture-ban break found in this diff. Amounts stay `BigInteger`. There is no hard-coded password, no second address-book file, and no disk scan for a pending approval. `versionName` was not part of this diff.

## Acceptance cross-check

| INDEX acceptance sentence | Result | Evidence |
|---------------------------|--------|----------|
| 1. Paste a valid address on public Send. The pill shows first 4 and last 4 with no proxy call. Confirm uses that address. | not walked | `armSnsResolve` sets `sendPill` from `TokenSendRules.isPubkey` and returns before `SnsProxy.resolve`. `confirmTokenSend` calls `startSend` with that trimmed key. `BurnerKeys.short` is the pill text. Device flow not observed. |
| 2. Type `alice` or `alice.s`. The line stays the label plus `-`. No proxy call. Confirm stays disabled. | not walked | `SnsName.finished` returns null for both. `armSnsResolve` clears the pill and does not launch a job. `confirmEnabled` is false when the recipient is neither a public key nor a finished name with a resolved key. `SnsResolveTest.finishedName` and `confirmMismatch`. Device flow not observed. |
| 3. Enter a finished `name.sns` that resolves on the selected RPC. The pill shows the short resolved address and no book mark unless that name is a stored card. Confirm uses that address. If the confirm-time resolve returns a different address, the pill updates and that tap does not send. A name that does not resolve stays on `-` and Confirm stays disabled. A picked `.sns` card that does not resolve shows the book mark before `-`. One thousand field edits inside one second leave a single timer. A second `GET /resolve` does not start until 1000 ms after the previous fire, and `rpc` is the selected RPC. | not walked | Proxy URL includes `rpc=`. `matchesBook` is the book glyph. `SnsSchedule.confirm` covers submit, update-pill, and fail. `SnsResolveTest.burstKeepsOneTimerAndTheGap` covers `SnsSchedule.Timer` (see L2). The live form cancels `resolveJob` on each edit and waits with `waitMs`. Device flow not observed. A unit test is not a wallet-flow proof. |
| 4. Change the field while a lookup is in flight. The stale address is not shown. | not walked | After the GET, `armSnsResolve` returns without writing `sendPill` when `sendGen` changed or the finished name no longer matches. A name change clears the pill before the wait. Device flow not observed. |
| 5. Pick, type, or paste a stored address or `.sns` name. The book mark appears. Change the field away from that target and the mark disappears. | not walked | `matchesBook` compares the trimmed field to `address` or the finished name to `sns`. Send pick writes `target()`. Device flow not observed. |
| 6. Add both kinds of card. Restart the app. Both remain. An old address-only card still loads. An sns card's list line is the name, with no copy control and no resolved address in the file. | not walked | `AddressBookRules.add` stores `sns` or `address`, not both. `write` emits one of those keys. `AddressBookTest.snsCardAndBadFile` reads an old card, an sns card, both keys, neither key, and an empty `sns`. Restart was not observed. |
| 7. The pill copies the full address. Its content description is the full address. | not walked | The pill `clickable` copies `sendPill`, and `semantics` sets `contentDescription` to that address. See L3. Device flow not observed. |
| Hand test: `./gradlew :app:testDebugUnitTest` and `:app:lintDebug`, then the five field states, both card kinds, reopen, and pick each kind back into Send. | unit tests pass; lint fails outside this diff; device hand test not walked | See Test results. |

## Test results

Commands (INDEX Hand test), from `android/`, `JAVA_HOME` `/Applications/Android Studio.app/Contents/jbr/Contents/Home`:

```text
./gradlew :app:testDebugUnitTest :app:lintDebug
```

Exit code 1. `testDebugUnitTest` completed: 75 tests, 0 failures, 0 errors, 0 skipped. `SnsResolveTest` covers the finished-name rule, the proxy body parser, the timer helper, and confirm-time mismatch. `AddressBookTest.snsCardAndBadFile` covers the card read rules. These tests do not open a socket and do not walk Send.

`lintDebug` failed. `lint-results-debug.txt` has one error: `themes.xml:10` `android:windowSplashScreenBackground` `NewApi` (min SDK 26, API 31). `git diff` does not include `themes.xml`. The text report does not name the new `sns` files or `ResolvedRecipientLine`.

Manual check: the five Send field states and both address-book card kinds were **not walked**. Device: `emulator-5554`, already on the lock screen (Wallet locked / Password). The vault password is not available, so the send flow was not opened and no password was typed. No `adb exec-out screencap` of Send or the address book was taken. A unit test is not proof that a wallet flow was tested.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| M1 | MEDIUM | closed | `ResolvedRecipientLine` minimum height |
| L1 | LOW | open | — |
| L2 | LOW | open | — |
| L3 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| — | — | No earlier implementation review for 0.20.0 |
| initial | 2026-12-06 | No HIGH. Cannot ship: unit tests passed, lint failed on a pre-existing `themes.xml` error, Send and the address book were not walked because `emulator-5554` was Wallet locked |
