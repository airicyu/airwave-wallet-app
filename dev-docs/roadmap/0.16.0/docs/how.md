# 0.16.0 how

Read the INDEX first. This file is the order of work.

## Types

- `MwaPayloads` gains a version 1 reader. It returns the body bytes when the INDEX shape matches, and null otherwise. It does not sign.
- The sign-message offer uses that body for `messageUtf8` and `messageHex` when the body is strict UTF-8. `approve` still signs `payloads[0]`.
- `MwaOffers.authorize` reads `getSignInPayload()`. Null keeps today's `completeWithAuthorize` with a null `SignInResult`. Non-null builds the statement with `prepareMessage(publicKey)` and, on approve, passes `SignInResult`.

## Track 1

Implement the reader and point the sign-message display at the body. Unit tests use byte arrays only: a valid preamble and body, a version byte other than 1, a truncated signer section, an empty body, and a body that is not UTF-8.

## Track 2

Add `solana:signInWithSolana` to the feature array in `MwaHostViewModel`. When the payload is present, `MwaSession` shows the sign-in composable after the existing connect unlock, instead of `ConnectApproval`. The composable follows the INDEX row order and does not draw the raw disclosure. `AppStrings` gains `mwa.signIn.title`. A failed `prepareMessage` declines before `offer`.

## Check

The Gradle command in the INDEX. Then the five hand-test steps on an emulator.
