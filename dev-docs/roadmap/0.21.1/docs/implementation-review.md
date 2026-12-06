# Implementation review — 0.21.1 Airwave Wallet App

- Date: 2026-12-07 (Asia/Hong_Kong)
- Round: **initial**
- Role: implementation review (does not change code)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`how.md`](how.md); [`reasoning.md`](reasoning.md); [`../HANDOFF.md`](../HANDOFF.md). Previous screen: [0.7.0](../../0.7.0/INDEX.md) and [0.9.0](../../0.9.0/INDEX.md), plus the 0.21.0 failure sheet, which this patch does not restyle.
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4
- Working tree: uncommitted edits on `62e7cb9`. Compared `MwaSignTxScreen.kt`, `SignTxUi.kt`, `SignTxRun.kt`, and the `HoldingShield` size change in `HomeAssetsScreen.kt`.
- **Verdict:** cannot ship. Open HIGH: none. `:app:testDebugUnitTest` passed (81 tests, 0 failures). `:app:lintDebug` failed on one error outside this version's diff. The sign-transaction hand test was not walked.

## Match to how.md

| how.md step | Result |
|-------------|--------|
| `SignTxDelta.iconUrl` | Done. Optional `String?`, default null. |
| Mainnet `labelTokens` asks Jupiter for row mints plus `HoldingIds.WRAPPED` | Done. Devnet leaves `hits` null. |
| Empty mint copies the wrapped-SOL `iconUrl` and keeps symbol `SOL` and an empty mint | Done. `deltas` still constructs `"SOL"` with `mint = ""`. `labelTokens` only copies `iconUrl` onto that row. |
| SPL hit sets `name` and `symbol` to the Jupiter symbol, or `BurnerKeys.short` when the symbol is empty, and copies `iconUrl` | Done. `verified` and `organicScoreLabel` are copied with the hit. |
| `DeltaRow` is 18dp shield slot, 20dp `TokenIcon`, 14sp symbol, mint line with 14dp `CopyIcon` when `mint` is non-empty, 15sp signed amount | Done. Row padding is 2dp and the row gap is 6dp. Amount text is the sign, the magnitude, and the symbol, `Ok` or `Danger`. |
| `HoldingShield(size)` defaults to 26dp. Home does not pass a size | Done. `TrustSlot` still calls `HoldingShield` with only the score. |
| Approval column is `signTxScrollbar` outside `verticalScroll`. `maxValue == 0` draws nothing. The right strip consumes pointers and does not change `ScrollState` | Done. The scrolling column is `fillMaxSize().signTxScrollbar(scroll).verticalScroll(scroll)` inside a `weight(1f)` box. The 6dp strip (4dp track plus 2dp inset) is a sibling on that viewport and consumes the gesture. |
| No new preference, file, or string key. Copy uses `accounts.copy` and `copy.copied` | Done for the row. |

`how.md` does not describe `loadedAddresses`. That wiring is M1.

## Findings

### HIGH

None.

### MEDIUM

| ID | Status | Basis |
|----|--------|-------|
| M1 | open | The same diff threads v0 address-lookup resolution through `SignTxRun`, `SignTxUi.loadedAddresses`, and `SignTxWire.compiled` on the instruction card. INDEX Screen says this patch changes only the expected-change rows and the approval column's scroll indicator. Instruction-list behavior is out of scope. The row and scrollbar themselves match Decided. |

### LOW

| ID | Status | Basis |
|----|--------|-------|
| L1 | closed | Thumb height uses `coerceAtMost(viewport).coerceAtLeast(minOf(minBar, viewport))`, so a viewport shorter than 36dp does not throw. |
| L2 | open, non-blocking | The symbol `Text` does not set `maxLines = 1`. Acceptance 1 says the symbol is one line. The mint is a separate line. A long symbol can wrap inside the text column. |

No architecture-ban break found in this diff. Expected-change amounts stay `BigInteger` digit strings (`raw` from `change.abs().toString()`, then `BigInteger(row.raw)`). Scroll geometry uses float pixels. That is not a balance or a fee. There is no hard-coded password, no new Gradle dependency, no new storage key, and no disk write of the pending approval. `versionCode` stays `1`. `versionName` is still `0.21.0`; INDEX changes it to `0.21.1` on ship.

Shield rules in code: native SOL (`mint` empty) always draws `HoldingShield` at 18dp with a null score. An SPL row draws it at 18dp only when `verified` is true, and then the score is `organicScore`. The 18dp slot is always reserved. `TokenIcon` stays an empty circle unless `iconUrl` starts with `https:`. On Devnet, `hits` is null, so both icons stay empty and only the native SOL row draws a shield.

## Acceptance cross-check

| INDEX acceptance sentence | Result | Evidence |
|---------------------------|--------|----------|
| 1. On Mainnet, native SOL shows the wrapped-SOL icon and a scoreless shield. An SPL change shows that mint's Jupiter icon. A verified SPL mint shows the shield and score. The symbol is one line. The amount is 15sp. | not walked | `labelTokens` copies `HoldingIds.WRAPPED` `iconUrl` onto an empty mint and the mint's `iconUrl` onto an SPL hit. `DeltaRow` draws the scoreless shield when `mint` is empty, the scored shield when `verified`, the symbol at 14sp, and the amount at 15sp. See L2. Device flow not observed. |
| 2. An SPL row shows the shortened mint on a second line and a copy control. Copy writes the full mint. Native SOL has no mint line. | not walked | The second line is `BurnerKeys.short(row.mint)` plus `CopyIcon(row.mint, accounts.copy, copy.copied)` when `mint` is non-empty. Device flow not observed. |
| 3. Tall content shows a viewport scrollbar that moves with the offset. Fitting content draws none. A drag that starts on the track strip does not change the scroll offset. A drag that starts elsewhere still scrolls. | not walked | `max <= 0` returns before paint, and the strip is composed only when `maxValue > 0`. Thumb `y` uses `state.value / maxValue`. The strip consumes pointer changes and does not write `ScrollState`. `verticalScroll` remains on the column. Device flow not observed. |
| 4. Home asset rows still use the 26dp shield. `versionCode` stays 1. | code matches; home row not walked | `HoldingShield` default is `26.dp`. `TrustSlot` omits `size`. `android/app/build.gradle` has `versionCode 1`. |
| 5. On Devnet, SOL and SPL rows keep empty icon circles. SOL still shows the scoreless 18dp shield. An SPL row shows the 18dp slot with no shield. | not walked | Non-Mainnet skips `jupiter`, so `solIcon` is null and SPL `verified` stays false. Device flow not observed. |
| Hand test: Mainnet SOL plus one SPL, scroll and edge-strip drag, content-fits, Devnet icons and shields, then `:app:testDebugUnitTest` and `:app:lintDebug`. No new unit test. | unit tests pass; lint fails outside this diff; device hand test not walked | See Test results. A unit test is not proof that a wallet flow was tested. |

## Test results

Commands (INDEX Hand test), from `android/`, `JAVA_HOME` `/Applications/Android Studio.app/Contents/jbr/Contents/Home`:

```text
./gradlew :app:testDebugUnitTest :app:lintDebug
```

Exit code 1. `testDebugUnitTest` was UP-TO-DATE. The HTML report shows 81 tests, 0 failures, 0 skipped. INDEX says this version adds no unit test. These tests do not open a sign approval.

`lintDebug` failed. `lint-results-debug.txt` has one error: `themes.xml:10` `android:windowSplashScreenBackground` `NewApi` (min SDK 26, API 31). `git diff HEAD` does not include `themes.xml`. The text report also has `UseKtx` warnings in `HomeAssetsScreen.kt` and `MwaSignTxScreen.kt`. Those are warnings, not the failure. The `MwaSignTxScreen.kt` warning is the existing inspector `Uri.parse`, not the new row.

Manual check: the Mainnet and Devnet sign approvals were **not walked**. Device: `emulator-5554` (`sdk_gphone64_arm64`). `adb exec-out screencap` showed the Nexus launcher (Play Store, Gmail, Photos, YouTube, search bar). Focus was `NexusLauncherActivity`. The wallet was not opened, no approval was requested, and no password was entered. A static launcher screenshot is not the hand test.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| M1 | MEDIUM | non-blocking | INDEX Out of scope names v0 address-lookup resolution and points at unversioned.md. This patch does not claim that behavior. |
| L1 | LOW | open | — |
| L2 | LOW | open | — |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| — | — | No earlier implementation review for 0.21.1 |
| initial | 2026-12-07 | No HIGH. Cannot ship: unit tests passed, lint failed on a pre-existing `themes.xml` error, and the sign approval was not walked because `emulator-5554` was on the launcher |
