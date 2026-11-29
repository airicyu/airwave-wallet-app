# 0.14.0 — Address book HOW

Contract: [INDEX](../INDEX.md). This file is the shape and the path.

## Storage

File: `context.filesDir` / `airwave.addressBook.v1`.

```text
[{ "id": "<uuid>", "name": "<trimmed, 0–15>", "address": "<trimmed base58>" }]
```

A missing file is an empty list. Bytes that do not parse stay on disk. The list shows `addressCards.unreadable` and hides add, rename, and delete. Do not replace those bytes with an empty array. Do not read or write `airwave.vault.v1` or `airwave.settings.v1` on this path. Write the whole array only after the current bytes have parsed and the action succeeds. A rejected add, rename, or remove leaves the file bytes unchanged.

`id` is `java.util.UUID.randomUUID()`.

## Rules

| Action | Write | Do not write |
|--------|--------|----------------|
| Add | Trimmed address decodes to 32 bytes, no card has that address string, trimmed name length ≤ 15 | Otherwise. Show `addressCards.invalid` or `addressCards.duplicate` or leave Add disabled |
| Rename | Known `id`, trimmed name length ≤ 15, including empty | Unknown `id` → `addressCards.notFound`. Name longer than 15 → button disabled |
| Remove | Known `id` after the dialog confirm | Cancel, or unknown `id` |

Display order is array order. The picker and the list use that order.

## Screens

- Menu `menu.addressBook` → list.
- List plus → add. List rename → rename with that `id`. List delete → dialog, then remove.
- Send book button stays `HomeDestination.SendPickAddress`. The address-book tab reads this file. A tap sets the send recipient to `address` and pops.

## Checks

Unit tests: empty name allowed, 16-character name rejected, duplicate address rejected, append order, unreadable bytes left in place. No live key. The Add screen shows `addressCards.invalid` while the trimmed address is non-empty and not a public key. The button stays disabled. A press is not required.

Gradle, from `android/` with Android Studio JBR:

```text
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```
