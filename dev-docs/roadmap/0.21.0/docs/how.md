# 0.21.0 how

No new storage key and no new Gradle dependency. `simulateTransaction` and `isBlockhashValid` stay the 0.7.0 calls. `replaceRecentBlockhash` stays false.

| Path | Change |
|------|--------|
| `android/app/src/main/kotlin/com/airwave/wallet/mwa/tx/SignTxRpc.kt` | Read `logs` from the simulate value. Keep the last 20 lines on `TxSimulation`. Keep `err` as the raw JSON text the snapshot pretty-prints |
| `android/app/src/main/kotlin/com/airwave/wallet/mwa/tx/SignTxRun.kt` | On-chain failure sets the short reason and the snapshot string. `TX_UNPARSEABLE` and `SIM_RPC` set neither snapshot and do not show the button. A send-submit failure keeps the 0.9.0 inline disclosure and does not open this sheet |
| `android/app/src/main/kotlin/com/airwave/wallet/ui/mwa/MwaSignTxScreen.kt` | The button opens the sheet over the approval, including Refresh, Apply, Reject, and Approve. The sheet holds the string from the tap. A result that returns while the sheet is open paints the card only. System Back closes the sheet before reject |
| `android/app/src/main/kotlin/com/airwave/wallet/i18n/AppStrings.kt` | `mwa.signTx.closeFailDetails` |

The snapshot string and the open flag live in the approval composition, in memory. Process death drops them with the approval.

Check: `./gradlew :app:testDebugUnitTest` and `:app:lintDebug` from `android/`. Hand-test the sheet on a device or emulator.

## Tracks

1. Keep simulation `err` and the last 20 logs, and build the short reason and the snapshot string. `TX_UNPARSEABLE`, `SIM_RPC`, and a send-submit failure do not build that snapshot.
2. Replace the in-card disclosure with the button and the full-screen sheet. The sheet covers Refresh and Apply. System Back closes the sheet before reject.
