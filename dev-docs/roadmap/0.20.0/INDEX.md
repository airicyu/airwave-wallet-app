# 0.20.0 — SNS names on send and the address book

- **Status:** `shipped` (2026-12-06). Matches the roadmap table. Changelog: [`changelog.md`](../../../changelog.md) heading `0.20.0 — 2026-12-06`.
- **Previous:** [0.19.0](../0.19.0/INDEX.md) (shipped).
- **Idea:** The backlog note was removed on ship. The UI source is the extension roadmap 0.62.0 (shipped): public and private Send, plus the address book. This app has no private Send. This version is public Send and the address book only.
- **Screen:** Phone frames in [`dev-docs/design-demos/0.20.0-sns-names.html`](../../design-demos/0.20.0-sns-names.html). Send chrome around that line stays [0.13.0](../0.13.0/INDEX.md) Form. Address-book chrome stays [0.14.0](../0.14.0/INDEX.md) and [0.17.0](../0.17.0/INDEX.md). The frames match the extension send screens captured 2026-12-06: placeholder `Address or name.sns`, the line `Address : -`, the pill, and the book mark sitting outside the pill.

## Product

Public Send accepts a Solana address or one finished `.sns` name. The address book can store either. The recipient field keeps the text the user typed. Under it, one line shows the catalog label `send.resolvedTarget` and either `-` or a short address. Confirm sends to a Base58 address. The chain recipient is never the name string.

Resolution uses the SNS SDK Proxy v2 (`https://sdk-proxy-v2.sns.id`). The app does not embed `@solana-name-service/sns-sdk-kit`. The proxy never receives a key, never signs, and never submits.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.13.0 INDEX](../0.13.0/INDEX.md) (send form, confirm, submit)
5. [0.14.0 INDEX](../0.14.0/INDEX.md) (address-book file and add page)
6. [0.17.0 INDEX](../0.17.0/INDEX.md) (card order; unchanged)

## Decided

| Topic | Decision |
|-------|----------|
| Names | Trim, then lowercase, then test `^[a-z0-9-]{1,32}\.sns$`. Resolve and address-book storage use that string. `.sol`, subdomains with an extra dot, and any other suffix are not resolved |
| Proxy | `GET https://sdk-proxy-v2.sns.id/resolve/{domain}` with no query. `{domain}` is the finished name, for example `bonfida.sns`. The proxy reads the name itself. This app does not pass `rpc` and does not send the wallet RPC URL. The app does not log the URL or the response body. Timeout is 20 seconds. No new Gradle dependency. Use `HttpURLConnection`, as holdings and activity already do. Do not call `sdk-proxy.sns.id` |
| Result | HTTP 200 and body `{ "s": "ok", "result": "<base58>" }` where `result` decodes as a 32-byte public key: that address is the target. Any other status, a body whose `s` is not `ok`, a `result` that is not that public key, a timeout, or a transport error: unresolved. The UI does not show the proxy `result` string |
| Rate | The timer and `lastLookupAt` live only in the send-form session, in memory. Leaving the send form cancels the timer and drops the in-flight result. They are not written to the address-book file or to preferences. Every field change cancels the pending timer, so a burst keeps only the latest text. A public key paints at once and schedules nothing. Text that is not a finished `.sns` name clears the line to `-` and schedules nothing. A finished name that is not the name already shown clears the pill at once, then waits `max(0, 1000 − (now − lastLookupAt))` milliseconds, fires one `GET /resolve`, and sets `lastLookupAt` to that fire time. A thousand edits inside one second still leave one timer, and a second GET cannot start until 1000 ms after the previous fire. A response whose name is no longer the field is discarded. Confirm's second resolve does not use this gap. It follows Submit |
| Field | The recipient field keeps the raw text. Placeholder becomes `send.recipientPlaceholder`. Label stays `send.recipient`. The send form uses the web token-send sizes: page inset 16dp; balance is one 17sp row; a 1dp rule sits 18dp below it and 20dp above the amount row; amount label, 40dp field, and 40dp chips share one row with 6dp gaps and 8dp corners; recipient label is 13sp with 28dp above and 10dp below; the field is 40dp and the book control is 34dp, gap 6dp. The resolved line stays 16dp under that row |
| Line | Directly under the field, 10dp margin above, minimum height 28dp. Nothing is left of the label. The label does not move. Muted text, about 13sp. Text is `send.resolvedTarget`, then a 14dp gap, then either `-` or the group below. The group is a row with a 6dp gap. No box around the line. Unresolved, empty, partial, or in-flight: the line is the label, the gap, then the character `-`. Confirm stays disabled |
| Pill | A string the app already accepts as a 32-byte Base58 public key: no proxy call. The group is a pill, background `#d7e9f8`, text `#16324d`, radius fully round, padding 3dp by 10dp. Inside: `BurnerKeys.short` (first 4, ellipsis, last 4), then a 6dp gap, then the existing `CopyIcon` at 16dp tinted `#16324d`. That gap matches the web `.resolved-pill`. The whole pill copies the full address. Content description of the pill is the full address. There is no hover on Android; that description is the full-address readout |
| Book mark | When the trimmed field equals a card `address`, or the finished name equals a card `sns`, a 14dp book glyph sits in the group, immediately before the pill, or immediately before `-` when that `.sns` card has not resolved. It is outside the pill. Tint is the accent blue `#3D9CF0`. The glyph is the same two-path stroke as the send book button. Content description `addressCards.pick`. A partial string has no mark. Typing, pasting, and picking all use this match. A resolved name that is not a stored card has the pill and no mark |
| Submit | Confirm still builds the 0.13.0 transfer to a Base58 address. A field that is already a public key uses that key and does not call the proxy again. A finished `.sns` field calls the proxy again. That call is bound to the trimmed field text at the moment of that tap. If the field changes before that response is applied, discard the response and do not submit. The form does not accept another Confirm until that resolve has applied or been discarded. Submit only when the response is for that same field text and the address equals the address in the pill. If the address differs, the pill updates and this tap does not submit. If resolve fails, the line returns to `-` and this tap does not submit |
| Book record | `airwave.addressBook.v1` stays one JSON array. An address card is `{ id, name, address }` and has no `sns` key. An sns card is `{ id, name, sns }` and has no `address` key. `sns` is a non-empty finished name, including `.sns`. A card with both keys, with neither key, or with an empty `sns` string makes the whole file unreadable. The bad card is not skipped. Old cards have `address` and no `sns` and still load. Do not write the resolved address onto an sns card. A file that does not parse stays unreadable, as 0.14.0 decided. Do not add a second file |
| Book add | The add page keeps the name field, then one target field. The target label stays `addressCards.address`. Its placeholder is `send.recipientPlaceholder`. Save accepts a public key or a finished `.sns` name, not both, and not a partial string. Invalid input shows `addressCards.invalid`. A duplicate `address` or a duplicate `sns` string shows `addressCards.duplicate`. Save does not call the proxy |
| Book list | An address card's second line is `BurnerKeys.short` of `address`, and copy copies that address. An sns card's second line is the stored name, and there is no copy control. The display name row is unchanged. Rename still changes only `name`. The rename subtitle is the short address or the stored `.sns` name. Delete still confirms with `addressCards.deleteTitle` and that same second line. Grip reorder is unchanged |
| Send pick | The wallet tab is unchanged. An address-book row writes `address` or `sns` into the recipient field and pops. The row's second line is the short address or the `.sns` name. A blank display name stays blank, as 0.14.0 decided |
| Copy | `send.recipientPlaceholder`: Address or name.sns / 地址或 name.sns / 地址或 name.sns. `send.resolvedTarget`: Address : / 對象地址 : / 对象地址 :. The dash is the character `-`, not a sentence. No "name not found" string |

## Still to decide before implementation

None.

## Out of scope

- Private Send, register, renew, transfer, reverse lookup, `safe-resolve`, `.sol`, `.eth`
- Saving a typed resolution into the address book automatically
- Mobile Wallet Adapter, a new Gradle dependency, and an SNS Kotlin SDK
- Changing 0.13.0 amount rules, fee reserve, or the tracing-ring wait

## Acceptance

1. Paste a valid address on public Send. The pill shows first 4 and last 4 with no proxy call. Confirm uses that address.
2. Type `alice` or `alice.s`. The line stays the label plus `-`. No proxy call. Confirm stays disabled.
3. Enter a finished `name.sns` that resolves on the selected RPC. The pill shows the short resolved address and no book mark unless that name is a stored card. Confirm uses that address. If the confirm-time resolve returns a different address, the pill updates and that tap does not send. A name that does not resolve stays on `-` and Confirm stays disabled. A picked `.sns` card that does not resolve shows the book mark before `-`. One thousand field edits inside one second leave a single timer. A second `GET /resolve` does not start until 1000 ms after the previous fire. The request URL has no query string.
4. Change the field while a lookup is in flight. The stale address is not shown.
5. Pick, type, or paste a stored address or `.sns` name. The book mark appears. Change the field away from that target and the mark disappears.
6. Add both kinds of card. Restart the app. Both remain. An old address-only card still loads. An sns card's list line is the name, with no copy control and no resolved address in the file.
7. The pill copies the full address. Its content description is the full address.

## Hand test

On a device or emulator: public Send for the five field states (empty, partial, address, resolved name, unresolved name), then add both card kinds, reopen the book, and pick each kind back into Send. `./gradlew :app:testDebugUnitTest` covers the name test, the proxy body parser, the timer (one timer after a burst, 1000 ms before the next fire, stale body dropped), the confirm-time mismatch (a different address updates the pill and does not submit; a field change before the response applies does not submit), and address-book read of an old card, an sns card, and a file that becomes unreadable when one card has both keys, neither key, or an empty `sns`. `:app:lintDebug` passes.

## Tracks

1. Name test, proxy GET, stale-result rule. No screen change.
2. Send recipient line, book mark, and confirm-time resolve.
3. Address-book record, add, list, rename subtitle, and send pick.
