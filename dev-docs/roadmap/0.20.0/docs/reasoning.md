# 0.20.0 reasoning

## What ships

Public Send and the address book accept one `.sns` name the same way the extension 0.62.0 does for public Send. The field keeps the typed text. A line under it shows the address that Confirm will use. The book stores the name, not the resolved address.

## Why a proxy

The extension resolves with `@solana-name-service/sns-sdk-kit` `resolve` on the selected cluster RPC, inside the service worker. That package is JavaScript and needs `@solana/kit`. This app is Kotlin and already talks to HTTP with `HttpURLConnection`. SNS documents the v2 SDK Proxy for an integration that cannot run the JS SDK: `GET https://sdk-proxy-v2.sns.id/resolve/:domain`. The original host `sdk-proxy.sns.id` is deprecated.

The call is `GET /resolve/{domain}` and nothing else. The proxy returns `{ "s": "ok" | "error", "result": ... }` and does not sign. The wallet RPC stays on send and balance. It is not a query on this GET.

`safe-resolve` is for `.sol` agreement with SRS. 0.62.0 left `.sol` out. This version does too. Reverse lookup is a different route and is not on the send line.

## What was dropped

Private Send is in the extension 0.62.0 acceptance. This app has no private balance yet, so that path stays in the backlog. Register and transfer instructions exist on the proxy and are not this screen. The unused catalog key `addressCards.targetSns` is not added; the add page keeps the address label and only changes the placeholder, matching the extension add screen.

## Dependency

No Gradle package. The proxy is one GET with no query. It does not see keys. The app does not log the URL.

The sketch may hide one book glyph from assistive tech. The INDEX content description is the one to implement. That sketch difference does not change the screen.
