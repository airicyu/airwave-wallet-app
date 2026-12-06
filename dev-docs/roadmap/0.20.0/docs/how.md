# 0.20.0 how

Direction only. The requirement is [INDEX.md](../INDEX.md).

## Track 1

- A pure function trims, lowercases, and matches `^[a-z0-9-]{1,32}\.sns$`.
- A pure parser accepts only `s` `ok` plus a 32-byte Base58 `result`.
- The GET is `https://sdk-proxy-v2.sns.id/resolve/` plus the finished name, with no query, 20-second timeout, `HttpURLConnection`.
- The send-form session keeps the timer in memory: cancel on each change and when the form leaves, delay `max(0, 1000 - (now - lastLookupAt))`, stamp `lastLookupAt` when the GET starts, drop a body whose name is no longer the field. Do not write the timer or the resolved address into the book file.

## Track 2

- Under the 0.13.0 recipient field, draw the resolved line from Decided: label, 14dp gap, optional 14dp book glyph, then `-` or the pill.
- A local public key paints the pill with no GET. A finished name schedules the GET. Anything else paints `-`.
- Confirm re-resolves a `.sns` field bound to the trimmed text at that tap. If the field changes before the body is applied, discard it and do not submit, and do not accept another Confirm until that call has applied or been discarded. Submit only when the address equals the pill. A different address updates the pill and does not submit. The transfer builder still receives a Base58 address.

## Track 3

- `AddressCard` is either `address` with no `sns` key, or a non-empty finished `sns` with no `address` key. Both keys, neither key, or an empty `sns` string fails the parse and the whole file stays unreadable. The bad card is not skipped.
- Add writes one key. List, rename subtitle, delete line, and send pick show `sns` or the short address. Copy stays on address cards only.

## Checks

`./gradlew :app:testDebugUnitTest` and `:app:lintDebug`. Then the INDEX hand test on a device.
