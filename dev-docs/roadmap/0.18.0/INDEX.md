# 0.18.0 — Activity older rows

- **Status:** `shipped` (2026-12-05). Matches the roadmap table. Changelog: [`changelog.md`](../../../changelog.md) heading `0.18.0 — 2026-12-05`.
- **Previous:** [0.17.0](../0.17.0/INDEX.md) (shipped). Address book, send, and MWA stay as shipped.
- **Idea:** The backlog file for this idea was removed on ship.
- **Screen:** This version adds no control and does not change row order, glyphs, titles, or navigation. The Activity tab stays the [0.11.0](../0.11.0/INDEX.md) screen: heading `common.activity`, then the guide, skipped block, loading line, empty line, first-page error, or the list. A row stays icons, kind, local `YYYY-MM-DD HH:MM:SS`, detail, and `ic_stroke_external`. The phone frame is [`wallet-overall-v1.html`](../../design-demos/wallet-overall-v1.html) `home-activity`, already specified there. While an older page loads, the same 18dp progress indicator sits under the list, content description `activity.loadingOlder`, with no extra sentence. An older-page failure shows `error.activityOlderLoad` in that same place.

## Product

Home Activity still starts with the latest page of at most 20 rows for the active account's exposed address. Reaching the bottom of that list appends the next older page from the same Helius or signature-list source [0.11.0](../0.11.0/INDEX.md) already uses. Rows stay in memory.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.11.0 INDEX](../0.11.0/INDEX.md) (source, row shape, screen)

## Decided

| Topic | Decision |
|-------|----------|
| First page | Unchanged from 0.11.0. No cursor. At most 20 mapped rows. A first-page failure still replaces the list with `error.activityLoad`. A short first page, or an empty one, does not request another page |
| Next page | Another page exists only when the latest response's JSON array length is 20 and at least one mapped signature was not already on screen. The request sends `before` as the signature of the last array element that has a non-empty signature. Mapped rows whose signature is already on screen are not appended. When the array length is 20 and every mapped signature was already on screen, stop. A later page uses the same enhanced or signature-list call, the same 20-second timeout, and the same rule that a Helius failure does not fall back to the signature list |
| Trigger | The list bottom is one sentinel under the rows. It requests the next page only when that sentinel is in the visible list, `hasMore` is true, and no older request is in flight. A full first page whose sentinel is still off screen stays at those rows. The sentinel does not use a Load more button |
| Older failure | A failed later page keeps every row already shown, keeps the list phase, and keeps `hasMore`. It shows `error.activityOlderLoad` under the list and does not call again while the sentinel stays visible. The next request happens only after the sentinel leaves the visible list and enters it again, with the same `before` |
| Reset | Leaving the Activity tab and coming back, or changing the active account, cluster, RPC URL, or Helius field, drops the list and loads the first page again. A response from an older load does not replace the current list |
| Store | Rows stay in memory on the home session. They are not written to the vault, to preferences, or to a second file |
| Copy | No new catalog key. `activity.loadingOlder` and `error.activityOlderLoad` stay the 0.11.0 strings |
| Files | The page-merge rule is a pure function beside the existing activity mapper. `ActivityModel` is the only caller. The list composable does not merge rows. Do not add an Activity. Do not add a Gradle dependency. Do not change `versionCode`. On ship, `versionName` becomes `0.18.0` |

## Still to decide before implementation

(empty)

## Not this version

| Item | Where it goes |
|------|----------------|
| Raising the page size above 20, or loading the whole history in one call | Not this version |
| A Load more button as the main control | Not this version |
| Writing history to disk | Not this version |
| Changing kind rules, amount text, Orb links, or token icons | [0.11.0](../0.11.0/INDEX.md) already shipped those |
| One timeline for every member of a combined account | Not this version. The list stays the current-wallet address |
| Close empty token accounts, private balance, wallet-driven approval, SNS names | [backlog/INDEX.md](../backlog/INDEX.md) |

## Acceptance

From `android/`:

```text
./gradlew :app:testDebugUnitTest :app:lintDebug
```

Hand-test on one Android emulator. Use a devnet account that already has more than 20 signatures. Do not paste a key or an address into the repo.

1. Opening Activity shows at most 20 rows, with the 0.11.0 row chrome. The bottom sentinel is not a button.
2. With more than 20 signatures, scrolling until the bottom enters the list appends older rows under the ones already shown. A page shorter than 20 does not request another page.
3. A failed older page keeps the rows and shows Couldn't load older activity. Staying at the bottom does not request again. Leaving the bottom and scrolling back does.
4. Switching the active account replaces the list with a new first page. Locking and killing the process does not restore the previous rows without a new load.

Unit tests cover the pure merge: a full page sets another page, a short page does not, a full page of signatures already on screen stops, a failed later page keeps the previous rows and the same cursor, and a first-page failure returns the error phase and no rows.
