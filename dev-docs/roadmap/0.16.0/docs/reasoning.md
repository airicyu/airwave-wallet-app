# 0.16.0 reasoning

Mobile Wallet Adapter has no `solana:signOffchainMessage` and no `useOffchainMessage`. A dApp that wants an off-chain message puts the version 1 byte string in `sign_messages`. The app already signs those bytes and shows the whole buffer, so the `0xff` domain is what the user reads.

This version only changes that display. A buffer that matches version 1 shows the UTF-8 body in the existing message card, and the raw disclosure is the body. The signature stays over the original buffer, because the dApp verifies that buffer.

Sign In With Solana on MWA is `sign_in_payload` on `authorize`, feature `solana:signInWithSolana`. `walletlib` 2.1.1 already parses the payload and composes the statement in `SignInWithSolana.Payload.prepareMessage`. The app uses that string. It does not copy the Chrome extension composer, because an Android dApp verifies the `walletlib` sentence, including its newlines. The extension's `useOffchainMessage` flag does not exist on `SignInResult`, so wrapping the statement would make the dApp's check fail.

The sign-in screen follows phone frame `approve-sign-in`: same account pill and message card, title Sign in, no raw row. Connect stays the screen for an authorize that has no payload.

Dropped: a new feature id for off-chain messages, re-encoding or sorting signers, version 0, a sign-in call after connect, and an off-chain wrap of the statement. No Gradle dependency.
