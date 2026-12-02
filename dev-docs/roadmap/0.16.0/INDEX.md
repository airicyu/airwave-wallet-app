# 0.16.0 — Off-chain message display and Sign in

- **Status:** `shipped` (2026-12-03). Matches the roadmap table.
- **Previous:** [0.15.0](../0.15.0/INDEX.md) (shipped). Holdings, activity, send, and transaction approval stay on those screens.
- **Design demo:** [`wallet-overall-v1.html`](../../design-demos/wallet-overall-v1.html) phone frames `approve-sign-message` and `approve-sign-in`. The sign-message frame's row order, glyphs, title, and buttons stay as already shipped. This version changes only the card text and the raw-byte disclosure when the payload is a version 1 off-chain message. The sign-in frame is a new approval. The designer note that says the sign-message screen does not parse an off-chain header is replaced by the Off-chain display row below.
- **Changelog:** [`changelog.md`](../../../changelog.md) heading `0.16.0 — 2026-12-03`.

## Product

A `sign_messages` payload that is a version 1 Solana off-chain message still signs the original bytes. The message card shows the UTF-8 body, and the raw disclosure shows that body, so the preamble is not the thing the user reads.

An `authorize` request that carries `sign_in_payload` opens a Sign in approval. The card shows the SIWS statement `walletlib` composes for this account. Approve returns that statement's UTF-8 bytes and one ed25519 signature on the same `authorize` result. There is no off-chain wrap.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.6.0 INDEX](../0.6.0/INDEX.md) (sign-message approval, original-byte signing)
5. [0.5.0 INDEX](../0.5.0/INDEX.md) (connect approval and `authorize`)

## Decided

| Topic | Decision |
|-------|----------|
| Off-chain method | There is no new MWA method and no new feature id. Detection runs on the one payload `sign_messages` already accepts. The signed bytes stay that payload. A payload that is not version 1 keeps today's UTF-8 or hex display |
| Off-chain shape | Version 1 means: length at least 18; bytes 0–15 are `0xff` plus the ASCII bytes of `solana offchain`; byte 16 is `1`; byte 17 is a signer count from 1 through 255; the following `count × 32` bytes exist; the remainder is a non-empty body. Any other shape is not version 1 |
| Off-chain display | When the body is strict UTF-8 under the same decoder `MwaPayloads.display` already uses, the card text is that body and the collapsed raw hex is the lowercase hex of that body. The preamble is not in the card and not in the raw hex. When the body is not strict UTF-8, the screen uses `MwaPayloads.display` on the whole payload, as it does today. The user does not see a signer list |
| Sign-message screen | Phone frame `approve-sign-message` keeps the chrome already on `SignMessageBody`: account pill, site line, centered title `mwa.signMessage.title` (Sign message / 簽署訊息 / 签署讯息), label `mwa.message.payload`, one message card, collapsed `mwa.message.raw`, then `mwa.reject` and `mwa.approve`. This version does not add a row, a glyph, or a back or lock control |
| Sign-in method | `solana:signInWithSolana` is added to the optional-feature array passed to `MobileWalletAdapterConfig`. `authorize` with a null `sign_in_payload` stays the 0.5.0 connect approval and still completes with a null sign-in result. `reauthorize` is unchanged and does not sign a statement |
| Sign-in bytes | The wallet calls `SignInWithSolana.Payload.prepareMessage` with the active account's 32-byte public key. That call replaces any address in the payload. `domain` stays the payload's domain. The card text and the signed bytes are the UTF-8 of that string. The result is `SignInResult(publicKey, utf8Bytes, signature, "ed25519")` on `completeWithAuthorize`. A null domain, or any throw from `prepareMessage`, declines the authorize before a screen is offered |
| Sign-in screen | Phone frame `approve-sign-in`. Top: the account pill (avatar and account name). Then the centered title `mwa.signIn.title` (Sign in / 登入 / 登录). Then one site line, the label `mwa.site` plus the identity URI, or the identity name when the URI is empty. Then the label `mwa.message.payload`. Then one card with the composed statement. Absent SIWS fields are absent from that string because `prepareMessage` omits them. There is no raw-byte row, no back glyph, and no lock glyph. Sticky bottom: `mwa.reject` then `mwa.approve`. No new vector XML |
| Sign-in session | The request is the same in-memory `WalletOperationRequest` as connect, with kind `Authorize`. Unlock uses the existing connect unlock step, then this screen. Reject calls `completeWithDecline` for the whole authorize. A second request still fails and does not replace the first. Lock and process death fail it. The result returns only to that request. The statement is not written to disk or to preferences |
| Copy | One new catalog key, `mwa.signIn.title`, in en, zh-Hant, and zh-Hans, as named above. Other labels stay |
| Files | Version 1 detection lives next to `MwaPayloads`. Sign-in composition and `SignInResult` live in `MwaOffers.authorize`. The sign-in body is a composable `MwaActivity` shows for that step. Do not add an Activity. Do not add a Gradle dependency |

## Still to decide before implementation

(empty)

## Not this version

| Item | Where it goes |
|------|----------------|
| `useOffchainMessage` and `signedMessageFormat` | Not this version. MWA `SignInResult` has no format field. Sign in always signs the SIWS UTF-8 |
| Re-encoding an off-chain message or sorting signers inside the wallet | Not this version. The dApp's payload is signed as received |
| Off-chain message version 0 | Not this version. It uses the existing UTF-8 or hex display |
| A separate Sign in method after connect | Not this version. Sign in is the optional payload on `authorize` |
| Verifying another party's signature | Not this version |
| Persisting an in-flight approval | Forbidden |

## Acceptance

From `android/`, set `JAVA_HOME` to the Android Studio JBR:

```text
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Hand-test on one Android emulator with the Mobile Wallet Adapter playground, or another dApp that can send `sign_messages` and `authorize` with `sign_in_payload`. Do not paste a key or an address into the repo.

1. A version 1 off-chain `sign_messages` payload opens Sign message. The card shows the UTF-8 body. The collapsed raw hex is the lowercase hex of that body and nothing in front of it: no domain, no version byte, no signer count, and no signer keys. Approve returns a signature over the original payload, preamble included. Decline returns the decline.
2. A readable `sign_messages` payload that is not version 1 still shows its UTF-8. A non-UTF-8 payload still shows the binary label and lowercase hex of the whole payload.
3. `authorize` with a `sign_in_payload` opens Sign in, not the connect screen. The screen is the account pill, the centered title `mwa.signIn.title`, one site line, the label `mwa.message.payload`, and one card. The card is the statement from `prepareMessage` for the active account, including that account's address. There is no raw-byte row, no back glyph, and no lock glyph. The bottom buttons are `mwa.reject` then `mwa.approve`. Approve completes authorize and returns `sign_in_result` whose signed message is that UTF-8. Decline does not authorize.
4. `authorize` without `sign_in_payload` still shows Connect and completes with no sign-in result.
5. Killing the process during either approval does not resurrect it.

Unit tests, with no live key, cover: version 1 detection and body slicing; a short or version-0 prefix is not version 1; a non-UTF-8 body is not shown as a body; `prepareMessage` output is what the sign-in path would sign. The Gradle command above is the check.

## Tracks

1. Version 1 detection and the sign-message card and raw hex, with unit tests.
2. `solana:signInWithSolana`, the sign-in statement, the sign-in screen, and the authorize result.
