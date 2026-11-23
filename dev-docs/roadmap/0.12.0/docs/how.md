# 0.12.0 how

## Track A — Route and screen

1. Add `TokenDetail` to `HomeDestination` in `android/app/src/main/kotlin/com/airwave/wallet/shell/ShellRoute.kt`. Add `tokenDetailId: String?` on `WalletModel`. The assets-row tap sets that field, then calls `push(TokenDetail)`. `pop` and `lock` set it to null. `HomeShell` shows `TokenDetailScreen` for that destination.
2. In `HomeAssetsScreen.kt`, the Ready and Idle row is clickable and performs that tap. Other phases stay as they are. Lift `TokenIcon` to `internal` and add a size argument: 40dp on the asset row, 64dp on the detail hero. Do not add a second icon composable.
3. Add `TokenDetailScreen.kt` under `com.airwave.wallet.home`. It reads `holdings.snapshot` for `tokenDetailId`. While the phase is Loading, it keeps the page. When the phase is Ready, Idle, Failed, Guide, or Skipped and no row has that id, it pops.
4. Layout matches the INDEX Screen row. Draw `ic_stroke_back` and, when Send is shown, `ic_stroke_send`. Do not call `SubTopBar` and do not draw `ic_kebab`. Send uses an empty click handler. A non-native mint row uses `CopyIcon` on the full id and shows the 4 + ellipsis + 4 shortening.
5. Add the INDEX copy keys to `AppStrings.kt` for the three locales. Do not split that file.

Check: `assembleDebug` succeeds. On an emulator, acceptance items 1 and 2 match the chrome. Item 3 is a regression pass after Track B.

## Track B — Label mapping

1. Add a pure function in a new file under `com.airwave.wallet.home` that, given a `HoldingRow`, returns the mint-row value key or the raw id: `tokenDetail.native` when `id` is `HoldingIds.NATIVE`, otherwise the id string. The screen calls this function. It does not format the amount. Amount formatting stays `BaseUnits.formatBaseUnits`.
2. Unit-test that function: native id returns the key `tokenDetail.native`; a mint pubkey id returns the first 4 characters, an ellipsis, and the last 4; raw units stay `BigInteger`. Also test Send shown for a signing account and a combined account whose current address is a signing account, and hidden for a watch account. The localized word Native is checked on the device, not in this test.

Check: `:app:testDebugUnitTest` covers those cases. Then run the INDEX acceptance command from `android/`.
