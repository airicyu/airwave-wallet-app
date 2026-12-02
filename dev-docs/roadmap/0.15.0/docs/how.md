# 0.15.0 how

Read the INDEX first. This file is the order of work.

## Types

- `ScaledUiConfig` holds `multiplier`, `newMultiplier`, and `newMultiplierEffectiveTimestamp` seconds. It does not call RPC.
- `ScaledUiAmount` parses that config from a mint `info` JSON object, picks the current multiplier, formats a raw `BigInteger` to a scaled label, and parses a scaled decimal string back to raw. It does not draw a row.
- `ScaledUiMints` loads current multipliers for a list of mint addresses through `SolanaRpc` `getAccountInfo` `jsonParsed`. It does not aggregate balances.

Holdings keep `raw` as the chain integer. They may keep the current multiplier on the in-memory row so send can format and parse without a second fetch. A process restart refetches. Do not add a preferences key.

## Track 1

Implement config parsing, `scaledUiCurrentMultiplier`, `formatScaledUiAmountLabel`, and `parseScaledUiAmountToRaw` as the INDEX states. Unit tests use fixture JSON and digit strings only.

## Track 2

After the existing Token-2022 balance parse, collect those mints, fetch the map, and format the quantity, the USD label, and the USD sort key from the scaled quotient. A mint missing from the map uses `BaseUnits` for all three.

## Track 3

Token detail and the send balance use that label. 50% and Max format the same raw halves the 0.13.0 rules already compute. Confirm uses the scaled parse only when the row's multiplier is present and not 1. `SendMessage` still receives the raw `BigInteger`.

## Track 4

When enhanced activity rows are built, collect mint strings from the payload and fetch the map. Scale a leg only when `rawTokenAmount.tokenAmount` is integer digits. A decimal `tokenAmount` with no integer raw stays unscaled. Keep the existing `+` or `−` outside the magnitude. Signature-list mapping does not call the fetch.

## Track 5

On the sign-approval screen, after SPL deltas exist, fetch multipliers for those mints and replace the unsigned magnitude. Leave the existing `+` or `−` prefix outside that magnitude. Do not change the unsigned bytes or write the approval to disk.

## Check

The Gradle command in the INDEX. Then the four hand-test steps on an emulator.
