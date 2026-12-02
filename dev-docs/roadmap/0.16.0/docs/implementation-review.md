# Implementation review — 0.16.0

Reviewed at: working tree on `895ee53` (0.16.0 code is uncommitted)
Tracks: 1, 2
Date: 2026-12-03 (Asia/Hong_Kong)
Round: 1
Role: implementation review (does not change code)
Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`how.md`](./how.md), [`reasoning.md`](./reasoning.md), [`../HANDOFF.md`](../HANDOFF.md)
Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4

- **Verdict:** accept. Open HIGH: none. `:app:assembleDebug` passed. `:app:testDebugUnitTest` passed (64 tests, 0 failures). `:app:lintDebug` failed. The report's errors are the existing splash `NewApi` in `themes.xml` and an existing `SuspiciousIndentation` in `WalletSend.kt`. Neither file is in this version's diff. Acceptance items 1–5 were not walked on a device. `adb devices` listed no emulator or device.

## Match to how.md

| how.md step | Result |
|-------------|--------|
| `MwaPayloads` gains a version 1 reader. It returns the body bytes when the INDEX shape matches, and null otherwise. It does not sign. | done. `offchainBody` requires at least 18 bytes, `0xff` plus ASCII `solana offchain`, version byte `1`, a signer count from 1 through 255, a full `count × 32` signer section, and a non-empty remainder. |
| The sign-message offer uses that body for `messageUtf8` and `messageHex` when the body is strict UTF-8. `approve` still signs `payloads[0]`. | done. `signMessageDisplay` uses `display` on the body only when that decode succeeds. Otherwise it uses `display` on the whole payload. `signMessage` still signs the original `bytes`. |
| `MwaOffers.authorize` reads `getSignInPayload()`. Null keeps today's `completeWithAuthorize` with a null `SignInResult`. Non-null builds the statement with `prepareMessage(publicKey)` and, on approve, passes `SignInResult`. | done. A null payload leaves `messageUtf8` null and passes a null `SignInResult`. A present payload calls `prepareMessage` with the active account's 32-byte key. Approve builds `SignInResult(publicKey, utf8Bytes, signature, "ed25519")`. |
| Track 1 unit tests: a valid preamble and body, a version byte other than 1, a truncated signer section, an empty body, and a body that is not UTF-8. | done in `MwaPayloadsTest`. Fixtures are byte arrays. No live key. |
| Add `solana:signInWithSolana` to the feature array in `MwaHostViewModel`. | done. The previous three feature strings stay. |
| When the payload is present, `MwaSession` shows the sign-in composable after the existing connect unlock, instead of `ConnectApproval`. | done. Unlock still uses `UnlockConnect`. `showConnect` sets `SignInApproval` when `messageUtf8` is non-null. `MwaActivity` shows `SignInBody` for that step. No new Activity. |
| The composable follows the INDEX row order and does not draw the raw disclosure. | done in code. Order is `AccountChip`, centered `mwa.signIn.title`, `SiteLine`, `mwa.message.payload` (not uppercased), one card, then `mwa.reject` and `mwa.approve`. No raw row, no back glyph, no lock glyph. See L1. |
| `AppStrings` gains `mwa.signIn.title`. | done. en `Sign in`, zh-Hant `登入`, zh-Hans `登录`. |
| A failed `prepareMessage` declines before `offer`. | done. `signInStatement` returns null on `RuntimeException`, and `authorize` calls `completeWithDecline` and returns null before `model.offer`. A null `domain` throws inside `prepareMessage` (`IllegalStateException`) and takes that path. The unit test asserts a null domain yields null. |

Phone frames `approve-sign-message` and `approve-sign-in` in `dev-docs/design-demos/wallet-overall-v1.html` were read as HTML, not walked on a device. The sign-in frame is pill, centered title, site line, payload label, one card, reject then approve, with no raw row. `SignInBody` matches that order. The sign-message frame puts the title above the site line. The INDEX keeps the shipped `SignMessageBody` order (pill, site line, title) and limits this version to card text and raw disclosure. That order difference is not a HIGH. `SignMessageBody` did not gain a row, a glyph, or a back or lock control.

## Findings

### HIGH

None.

### MEDIUM

None.

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | open, non-blocking | `SignInBody` uses the shipped `AccountChip` and `SiteLine`. Both also draw a copy control. The Sign-in screen row names the avatar and account name, and one site line, and does not name those controls. Design review L2 already recorded the pill copy as non-blocking. No new vector XML was added. |

No architecture-ban break found in this diff. The approval stays on the in-memory `WalletOperationRequest`. `SignInApproval` is included in `abandonOperation`, and `lock()` still calls `onMwaInterrupted`. The statement is not written to disk or preferences. The result goes back through that request's `completeWithAuthorize` or `completeWithDecline`. `reauthorize` is unchanged and does not sign a statement. A second request still declines in `offerAuthorize` when an operation is in progress. There is no hard-coded password, no amount math, and no new Gradle dependency. `build.gradle` is not in the diff. The signed off-chain bytes stay `payloads[0]`. Sign in signs the `prepareMessage` UTF-8 and does not wrap it.

## Acceptance cross-check

| INDEX acceptance sentence | Result | Evidence |
|---------------------------|--------|----------|
| Gradle `:app:assembleDebug`, `:app:testDebugUnitTest`, and `:app:lintDebug` from `android/` | assemble and unit tests pass; lint fails on existing issues | See Test results. This version's sources are not in the lint error list. |
| 1. A version 1 off-chain `sign_messages` payload opens Sign message. The card shows the UTF-8 body. The collapsed raw hex is the lowercase hex of that body and nothing in front of it. Approve signs the original payload. Decline returns the decline. | not walked | `signMessageDisplay` returns the body text and the body's lowercase hex when the body is strict UTF-8. `approve` signs the original buffer. `finish` declines unless the result is signature bytes. `version1BodyIsTheCardAndTheRawHex` covers the body text and hex. Device flow not observed. |
| 2. A readable non-version-1 payload still shows its UTF-8. A non-UTF-8 payload still shows the binary label and lowercase hex of the whole payload. | not walked | A non-match falls through to `display` on the whole buffer. A non-UTF-8 version 1 body does the same. `nonUtf8BodyKeepsTheWholePayload` asserts a null UTF-8 and hex of the whole payload. The card uses `mwa.message.hex` when `messageUtf8` is null. Device flow not observed. |
| 3. `authorize` with `sign_in_payload` opens Sign in, not Connect. Chrome is the account pill, centered `mwa.signIn.title`, one site line, `mwa.message.payload`, and one card. No raw-byte row, no back glyph, no lock glyph. Buttons are `mwa.reject` then `mwa.approve`. The card is `prepareMessage` for the active account. Approve returns that UTF-8. Decline does not authorize. | not walked | `showConnect` chooses `SignInApproval` only when `messageUtf8` is set. `SignInBody` matches that chrome, plus the copy controls in L1. `signInStatement` is `prepareMessage` on the active 32-byte key, which replaces the payload address. Approve signs that string's UTF-8 and returns it as `signedMessage`. Reject calls `completeWithDecline`. Device flow not observed. |
| 4. `authorize` without `sign_in_payload` still shows Connect and completes with no sign-in result. | not walked | A null payload leaves `messageUtf8` null, so the step stays `ConnectApproval`, and `signIn` passed to `completeWithAuthorize` is null. Not observed on a device. |
| 5. Killing the process during either approval does not resurrect it. | not walked | The step and the statement live on `MwaSession` and `WalletOperationRequest`. No new disk or preference write. Not observed by killing a process. |
| Unit tests cover version 1 detection and body slicing; a short or version-0 prefix is not version 1; a non-UTF-8 body is not shown as a body; `prepareMessage` output is what the sign-in path would sign. | pass | Six new tests in `MwaPayloadsTest`. `signInStatementMatchesPrepareMessage` asserts the string `authorize` stores and later signs. The approve lambda itself is not invoked by a test. No mnemonic or private key. |

## Test results

Command (INDEX), from `android/`, `JAVA_HOME` `/Applications/Android Studio.app/Contents/jbr/Contents/Home`:

```text
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Exit code 1. `assembleDebug` completed. `testDebugUnitTest` completed: 64 tests, 0 failures, 0 errors, 0 skipped. `MwaPayloadsTest` 12. Other suites: `ActivityMapTest` 9, `HoldingRulesTest` 6, `ScaledUiAmountTest` 6, `SignTxPlanTest` 5, `RpcResolverTest` 4, `SignAndSendGateTest` 4, `AddressBookTest` 3, `SettingsModelsTest` 3, `TokenSendRulesTest` 3, `TokenDetailMintTest` 3, `CombinedVaultTest` 2, `VaultCipherTest` 2, `SecretImportRulesTest` 1, `SendMessageTest` 1.

`lintDebug` failed. `lint-results-debug.txt` has two errors. One is `themes.xml:10` `android:windowSplashScreenBackground` `NewApi` (min SDK 26, API 31). The other is `WalletSend.kt:32` `SuspiciousIndentation`. `git diff` does not include either file. The text report does not name `offchainBody`, `SignInBody`, or `mwa.signIn.title`.

Manual check: acceptance items 1–5 were **not walked** on a device. `adb devices` printed an empty list. No emulator or device name is recorded. A static screenshot was not taken and would not count.

## Fix log

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| L1 | LOW | open | — |
