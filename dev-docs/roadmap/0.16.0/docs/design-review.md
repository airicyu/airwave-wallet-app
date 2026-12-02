# Design review — 0.16.0 Airwave Wallet App

- Date: 2026-12-03 (Asia/Hong_Kong)
- Round: **2** (initial round kept below)
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](reasoning.md); [`how.md`](how.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4
- Current-code sample: `MwaPayloads`, `MwaOffers.authorize` / `signMessage`, `SignMessageBody`, `MwaHostViewModel` feature array, phone frames `approve-sign-message` and `approve-sign-in`
- **Verdict:** proceed. No open HIGH. No open MEDIUM. The review gate passes. The proposal is feasible.

## Findings (initial round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

None.

### MEDIUM

| ID | Status | Basis |
|----|--------|--------|
| M1 | **open** | Acceptance step 1 says the collapsed raw hex is the body "without the 16-byte domain". The Off-chain display row says the hex is the body only, so the version byte, the signer count, and the signer keys are also absent. A hand-test can pass while those bytes are still in the disclosure. Rewrite step 1 so the hex is the lowercase hex of the body and nothing in front of it. |
| M2 | **open** | Acceptance step 3 names Sign in, the `prepareMessage` card, and the authorize result. It does not name the frame chrome the screen row already locks: centered `mwa.signIn.title`, one site line, `mwa.message.payload`, no raw-byte row, no back glyph, no lock glyph, then `mwa.reject` and `mwa.approve`. Add that check to the hand-test. |

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | non-blocking | HOW Track 2 says a failed `prepareMessage` declines before offer. The Sign-in bytes row also declines a null `domain` before a screen. Keep that null-domain check next to the throw when implementing; the INDEX already locks it. |
| L2 | non-blocking | The sign-in frame pill is avatar plus account name. Shipped `AccountChip` also draws a copy control. The sign-in row does not add that control. |

## Acceptance cross-check (initial round)

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Version 1 `sign_messages` opens Sign message; card is the UTF-8 body; raw hex is that body without the 16-byte domain; approve signs the original payload; decline returns the decline | Yes, on an emulator with a dApp that can send `sign_messages` | M1: "without the 16-byte domain" does not require the signer section to be absent |
| A readable non-version-1 payload still shows UTF-8; a non-UTF-8 payload shows the binary label and lowercase hex of the whole payload | Yes | The version-1 body that is not strict UTF-8 is in the unit-test sentence (`MwaPayloads.display` on the whole payload), not in this hand-test step. The unit-test line covers it |
| `authorize` with `sign_in_payload` opens Sign in, not Connect; the card is `prepareMessage` for the active account, including that address; approve returns that UTF-8 as `sign_in_result`; decline does not authorize | Yes | M2: row chrome from the Sign-in screen row is not in the hand-test |
| `authorize` without `sign_in_payload` still shows Connect and completes with no sign-in result | Yes | None |
| Killing the process during either approval does not resurrect it | Yes | None |
| Unit tests: version 1 detection and body slicing; a short or version-0 prefix is not version 1; a non-UTF-8 body is not shown as a body; `prepareMessage` output is what the sign-in path would sign. Gradle command is the check | Yes, no live key | None |

## Current-code sample

Current code does not implement 0.16.0. That is not a design HIGH.

- `MwaPayloads.display` decodes the whole buffer. A version 1 payload would show the `0xff` preamble in the card and in `messageHex`. The proposal replaces that display and still signs `payloads[0]`.
- `MwaOffers.authorize` calls `completeWithAuthorize` with a null sign-in result and does not read `sign_in_payload`. The feature array in `MwaHostViewModel` is `solana:signMessages`, `solana:signTransactions`, and `solana:signAndSendTransaction`.
- `SignMessageBody` order is account pill, site line, title, payload label, card, collapsed raw, reject then approve. The HTML frame puts the title above the site line. The INDEX keeps the shipped `SignMessageBody` chrome and limits this version to card text and raw-byte disclosure, so that frame order difference is not a HIGH.
- `approve-sign-in` matches the Sign-in screen row: pill, centered title, site line (`mwa.site` plus identity URI), `mwa.message.payload` (catalog value "Message payload", not the uppercased sign-message label), one statement card, no raw row, no back, no lock, reject then approve. The designer note that Sign message does not parse an off-chain header is the note the INDEX replaces. The sign-in note that `useOffchainMessage` does not change the screen matches "Not this version".
- 0.15.0 is shipped Scaled UI Amount display. It is not this contract. No backlog item is decided here.

Architecture: the approval stays on the in-memory `WalletOperationRequest`, the result goes back through that request's `completeWithAuthorize` or `completeWithDecline`, and the statement is not stored. No second store, no hardcoded password, no amount math, no new dependency, no new Activity. MWA is the path this version schedules.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| M1 | MEDIUM | closed | INDEX acceptance step 1: raw hex is the lowercase hex of the body and nothing in front of it (no domain, version byte, signer count, or signer keys) |
| M2 | MEDIUM | closed | INDEX acceptance step 3: account pill, centered `mwa.signIn.title`, one site line, `mwa.message.payload`, one card, no raw-byte row, no back glyph, no lock glyph, `mwa.reject` then `mwa.approve` |
| L1 | LOW | non-blocking | INDEX Sign-in bytes already states the null-domain decline |
| L2 | LOW | non-blocking | — |
| L3 | LOW | non-blocking | INDEX Sign-in screen already uses the identity name when the URI is empty |

## Round 2

Reviewed the current INDEX acceptance against the initial findings. Closed an ID only where that INDEX now contains the required sentence. Phone frames `approve-sign-message` and `approve-sign-in` were read again. `how.md` still says read the INDEX first. No scope was added. Architecture bans are unchanged: in-memory `WalletOperationRequest`, result only on that request, statement not stored, no new Activity, no new dependency, no amount math.

### HIGH

None.

### MEDIUM

None open. M1 and M2 are closed.

### LOW

| ID | Status | Basis |
|----|--------|--------|
| L1 | non-blocking | Unchanged. HOW Track 2 names a failed `prepareMessage` only. The Sign-in bytes row still declines a null `domain` before a screen. |
| L2 | non-blocking | Unchanged. The sign-in frame pill is avatar plus account name. Shipped `AccountChip` also draws a copy control. The sign-in row does not add that control. |
| L3 | non-blocking | The Sign-in screen row says an empty identity URI shows the identity name. Acceptance step 3 says "one site line" and does not name that fallback. The Decided sentence already locks it. A playground identity URI still exercises the primary line. |

## Acceptance cross-check (round 2)

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| Version 1 `sign_messages` opens Sign message; the card is the UTF-8 body; raw hex is the lowercase hex of that body and nothing in front of it (no domain, version byte, signer count, or signer keys); approve signs the original payload; decline returns the decline | Yes | M1 closed |
| A readable non-version-1 payload still shows UTF-8; a non-UTF-8 payload shows the binary label and lowercase hex of the whole payload | Yes | A version 1 body that is not strict UTF-8 is also in the unit-test sentence |
| `authorize` with `sign_in_payload` opens Sign in, not Connect; chrome is the account pill, centered `mwa.signIn.title`, one site line, `mwa.message.payload`, one card, no raw-byte row, no back glyph, no lock glyph, `mwa.reject` then `mwa.approve`; the card is `prepareMessage` for the active account; approve returns that UTF-8; decline does not authorize | Yes | M2 closed. L3: empty-URI identity name is not a separate hand-test sentence |
| `authorize` without `sign_in_payload` still shows Connect and completes with no sign-in result | Yes | None |
| Killing the process during either approval does not resurrect it | Yes | None |
| Unit tests and the Gradle command in the INDEX | Yes, no live key | None |

Sign-message chrome stays the shipped `SignMessageBody` order. The HTML frame still puts the title above the site line. This version still changes only card text and raw disclosure, so that order difference is not a HIGH. The sign-in frame matches the Sign-in screen row.

## Waiver

None. No open HIGH. No open MEDIUM left to waive.

## Verdict: proceed

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-12-03 | No HIGH. Gate passes. Proposal is feasible. M1 and M2 should be written into acceptance before implementation. |
| 2 | 2026-12-03 | M1 and M2 closed in the current INDEX acceptance. No open HIGH. No open MEDIUM. Gate passes. Proposal is feasible. Verdict: proceed. |
