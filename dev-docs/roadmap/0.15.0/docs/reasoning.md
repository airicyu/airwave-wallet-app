# 0.15.0 reasoning

The web wallet 0.60.0 shows Token-2022 Scaled UI Amount so a mint such as an xStock after a split matches Jupiter. The Android home, token detail, send form, activity list, and sign-approval deltas still divide raw by `10^decimals`. A multiplier other than 1 makes those numbers disagree with the web wallet and understates the USD total, because Jupiter's `usdPrice` is per scaled unit.

This version copies that conversion and nothing else from 0.60.0. Display is `trunc(raw × multiplier) / 10^decimals` toward zero. Send parses the typed scaled text with `floor(ui × 10^decimals / multiplier)`. The transfer, the balance check, and the fee reserve stay in raw `BigInteger`. A multiplier of exactly 1 is ignored so an ordinary mint does not change.

The multiplier is a `BigDecimal` parsed from the mint JSON. `Double` is banned for amounts in this repo, and a Java `double` would not match a long decimal multiplier. `BigDecimal` with `RoundingMode.DOWN` is the same trunc-toward-zero rule the web wallet applies with `big.js`.

The map is fetched when holdings, enhanced activity, or a sign approval needs it. It is not a new store. A failed mint is omitted and the row stays unscaled, which is what the web fetch does.

Dropped: a side-by-side raw line, a historical multiplier for old activity, private-balance scaling, SNS names, and the 0.61.0 approval switch. No Gradle dependency. The phone frames do not gain a control.
