# 0.16.0 handoff

Status: `shipped` (2026-12-03). Design gate passed on 2026-12-03. Device hand-test was not walked; `adb devices` was empty.

## Read

1. `dev-docs/roadmap/0.16.0/INDEX.md`
2. `docs/reasoning.md`
3. `docs/how.md`

## Product

Show a version 1 off-chain `sign_messages` body in the existing Sign message card, and sign the original bytes. On `authorize` with `sign_in_payload`, show Sign in and return `SignInResult` from `prepareMessage`. Do not wrap that statement as an off-chain message.

## Tracks

1. Detection and sign-message display.
2. Feature flag, sign-in screen, authorize result.

## Bans

No new Activity. No new dependency. Do not persist the approval. Do not re-encode the off-chain payload. Do not implement `useOffchainMessage`.

## Paste-ready

```text
Implement dev-docs/roadmap/0.16.0. Read INDEX, reasoning, and how. Track 1 then Track 2. Do not commit.
```
