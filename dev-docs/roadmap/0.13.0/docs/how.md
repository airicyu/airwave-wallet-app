# HOW — 0.13.0

INDEX wins on conflict. Approval chrome and submit behavior follow 0.7.0 and 0.9.0 except where this file says the request is in-wallet.

## Track A — Form

1. Add `HomeDestination.TokenSend` and `HomeDestination.SendPickAddress`.
2. Token detail Send pushes `TokenSend` when the control is shown.
3. Keep the amount string and the recipient string in memory on `WalletModel`. `pop` off the send page, `lock`, and process death clear them.
4. Draw the INDEX Form and Pick address layouts. Do not draw an overflow control. Do not write an address book.
5. Enable Confirm only when the amount parses to a positive `BigInteger` with at most `decimals` fractional digits, and the recipient is a 32-byte Base58 public key. Half and max follow the INDEX Amount row. Use `BigInteger` only.

Track A is done when the hand-test items 1 and 2 can be walked and Confirm does not yet build a transaction. Unit tests cover parse, half, max, and the enabled rule.

## Track B — Build

1. On Confirm, read the confirmed balance for the active address on the selected cluster RPC.
2. Build the unsigned version-1 message in `com.airwave.wallet.solana` with no new dependency. Native SOL: system transfer. Otherwise: associated-token create when the destination is missing, then `TransferChecked` for `SplToken` or `Token2022` as the row says.
3. Apply the INDEX balance and rent checks before opening approval. On failure, show the message under the fields and stay on the form.
4. Follow the web wallet send. Priority fee is `settings.defaultPriorityFeeLamports` as `BigInteger`, or 0 when missing or negative. The provisional message uses compute-unit limit 1,400,000 and loaded-accounts data size 67,108,864. Simulate once with `sigVerify` false and `replaceRecentBlockhash` false. A failed simulation stops the build and shows `send.rejected`. On success, write `SignTxMath.v1SendLimit` (`ceil(units × 5 / 4) + 6000`, clamped from 10,000 through 1,400,000) and round the measured loaded-accounts data size up to a positive multiple of 32,768. Native SOL uses only `getBalance`. A token source must exist and be owned by the row's token program. Rent for a missing recipient token account is `getMinimumBalanceForRentExemption` of 165 bytes as `BigInteger`. Over-balance, reserve, rent, a missing source, and a source owned by the wrong program use `send.buildFailed`. A missing `tokenProgram` uses `send.unsupported`. Store the unsigned bytes and the last valid block height only in memory.

Track B is done when a valid form opens approval and an over-balance amount stays on the form with an error. A unit test builds a native transfer message from fixture pubkeys and checks the fee payer and the transfer amount. Do not put a live secret in the test.

## Track C — Approve and submit

1. Do not open an approval screen and do not call `MwaActivity`. While the send is in flight, cover the form with the web send-status mark: the 112dp three-arc ring centered on `AirwaveColors.Bg`, and no extra text.
2. Sign the unsigned bytes with the unlocked seed and call the existing send-transaction RPC. Wait for `confirmed` or 60 seconds.
3. Success clears the form, pops to the assets tab, and refreshes holdings. Failure hides the spinner and shows the error on the form. The MWA approval screen stays the external sign path.
5. MWA `sign_and_send_transactions` is unchanged.

Track C is done when hand-test items 3 and 4 pass.

## Track D — Shared RPC and back bar

1. `SolanaRpc.post` is the only JSON-RPC POST. It returns the response body text, or null when the URL is blank or the call fails. Connect and read time out at 15 seconds.
2. `SolanaJsonRpc` and `SignTxRpc` parse that text. `SignTxRpc` still returns null when the JSON has an `error` object. `HoldingsHttp.rpc` returns the same text so holdings scanning is unchanged.
3. `HomeBackBar` is the back-and-centered-title bar for token detail, the send form, and the address picker. `SubTopBar` is unchanged.

## Check

From `android/`:

```text
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```
