# Implementation review — 0.18.0 Airwave Wallet App

- Date: 2026-12-05 (Asia/Hong_Kong)
- Round: **initial**
- Role: implementation review (does not change code)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`how.md`](how.md); [`reasoning.md`](reasoning.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4
- Working tree: uncommitted edits on `646c961` in `ActivityMap.kt`, `ActivityModel.kt`, `ActivityMapTest.kt`, plus the 0.18.0 docs and roadmap table rows
- **Verdict:** cannot ship. Open HIGH: none. `:app:testDebugUnitTest` passed (67 tests, 0 failures). `:app:lintDebug` failed on errors outside this version's diff. Acceptance items 1–4 were not walked. `emulator-5554` was attached and showed Wallet locked. No password was entered.

## Findings

### HIGH

None.

### MEDIUM

None.

### LOW

| ID | Status | Basis |
|----|--------|-------|
| L1 | open, non-blocking | The sentinel is a `LazyColumn` item. `LaunchedEffect(activity.rows.size)` calls `loadOlder` when that item is composed. Compose can prefetch the item slightly before it is the visible bottom. The item is not a button, and `loadOlder` still requires `ActivityPhase.List`, `hasMore`, a cursor, and no in-flight request. |

`mergeActivityPage` sits beside the mapper in `ActivityMap.kt`. `ActivityModel.start` is the only caller. `HomeActivityScreen` does not merge rows. A first-page failure (`append = false`) returns `ActivityListPhase.Error`, no rows, and `hasMore` false. A later-page failure keeps the existing rows and cursor, `hasMore` true, and `olderError` true. `hasMore` is true only when `rawCount == 20` and at least one mapped signature is new. The cursor written back is `ActivityMapped.cursor`, which `mapArray` sets to the last non-empty `signature` in the JSON array. `ActivityFetch.page` still sends that value as `before`, limit 20, and does not fall back from Helius to the signature list.

`enter` drops rows, cursor, and `hasMore`, then loads with `before = null`. Its `LaunchedEffect` keys are the active address, cluster, RPC URL, and Helius field. A response whose generation does not match returns before it writes. `lock()` calls `activity.clear()`. Rows are not written to the vault, preferences, or a second file. No Gradle dependency was added. `versionName` and `versionCode` are unchanged, which matches Files: `versionName` becomes `0.18.0` on ship. No new catalog key. The list footer still uses the 18dp indicator with content description `activity.loadingOlder`, or `error.activityOlderLoad`. After an older-page error, `needLeave` blocks another request until the sentinel item leaves composition and enters again.

No architecture-ban break found in this diff. Amounts stay on the existing mapper. There is no hard-coded password and no pending-approval disk scan.

## Acceptance cross-check

| INDEX acceptance sentence | Result | Evidence |
|---------------------------|--------|----------|
| `./gradlew :app:testDebugUnitTest :app:lintDebug` from `android/` | unit tests pass; lint fails on existing issues | See Test results. The two lint errors are not in files this version changed. |
| 1. Opening Activity shows at most 20 rows, with the 0.11.0 row chrome. The bottom sentinel is not a button. | not walked | Mapper still caps mapped rows at 20 (`PAGE`). `HomeActivityScreen` row chrome is unchanged in this diff. The sentinel item draws a progress indicator, the older-error line, or an empty `Box`. Device flow not observed. |
| 2. With more than 20 signatures, scrolling until the bottom enters the list appends older rows. A page shorter than 20 does not request another page. | not walked | `mergeFullShortDuplicateAndFailures` asserts a 20-row page sets `hasMore` and a 19-row page clears it. `loadOlder` is the sentinel's request. Device flow not observed. The 18dp loading indicator was not seen on a device. |
| 3. A failed older page keeps the rows and shows Couldn't load older activity. Staying at the bottom does not request again. Leaving the bottom and scrolling back does. | not walked | The same test keeps rows, cursor, `hasMore`, and `olderError` on a later-page failure. `ActivityModel` sets `Older.Error` and `needLeave`. English catalog string is `Couldn't load older activity`. Device flow not observed. |
| 4. Switching the active account replaces the list with a new first page. Locking and killing the process does not restore the previous rows without a new load. | not walked | `enter` clears and starts with `before = null`. `lock()` calls `activity.clear()`. Rows stay on the session model. Not observed by switching an account or killing the process. |
| Unit tests cover the pure merge: a full page sets another page, a short page does not, a full page of signatures already on screen stops, a failed later page keeps the previous rows and the same cursor, and a first-page failure returns the error phase and no rows. | pass | `ActivityMapTest.mergeFullShortDuplicateAndFailures`. No network. Fixtures are synthetic signatures (`Sig%02d`), not personal addresses. |

## Test results

Command (INDEX), from `android/`, `JAVA_HOME` `/Applications/Android Studio.app/Contents/jbr/Contents/Home`:

```text
./gradlew :app:testDebugUnitTest :app:lintDebug
```

Exit code 1. `testDebugUnitTest` completed: 67 tests, 0 failures, 0 errors, 0 skipped. `ActivityMapTest` includes `mergeFullShortDuplicateAndFailures`.

`lintDebug` failed. `lint-results-debug.txt` has two errors. One is `themes.xml:10` `android:windowSplashScreenBackground` `NewApi` (min SDK 26, API 31). The other is `WalletSend.kt:32` `SuspiciousIndentation`. `git diff` does not include either file. The text report does not name `mergeActivityPage`.

Manual check: acceptance items 1–4 were **not walked**. Device: `emulator-5554`. `adb exec-out screencap -p` was written to `dev-docs/.ui-captures/0.18.0-review-lock.png` and read. The image shows the Airwave logo, the words Wallet locked, a Password field, and the keyboard. That capture is a lock check, not a walk of Activity. No password was typed. The Activity flow was not walked.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| L1 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| — | — | No earlier implementation review for 0.18.0 |
| initial | 2026-12-05 | No HIGH. Cannot ship: unit tests passed, lint failed on pre-existing errors, Activity items 1–4 not walked because `emulator-5554` was Wallet locked |
