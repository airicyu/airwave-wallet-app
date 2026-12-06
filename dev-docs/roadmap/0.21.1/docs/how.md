# 0.21.1 how

`SignTxDelta` gains `iconUrl`. `SignTxRun.labelTokens` always asks Jupiter on Mainnet for the row mints plus `HoldingIds.WRAPPED`. A row with an empty mint copies the wrapped-SOL icon and keeps symbol `SOL` and an empty mint. An SPL hit sets `name` and `symbol` to the Jupiter symbol, or to `BurnerKeys.short` of the mint when the symbol is empty, and copies `iconUrl`. The mint line still shows that shortening and copy. Devnet leaves `hits` null, so icons stay empty and only native SOL shows a shield. Row type sizes, padding, and scrollbar paint are the Decided rows in the INDEX, not a second spec.

`DeltaRow` in `MwaSignTxScreen` draws an 18dp `HoldingShield` (no score for native SOL; score only when verified), `TokenIcon` at 20dp, the symbol, the mint line with `CopyIcon` when `mint` is non-empty, and the signed amount at 15sp.

`HoldingShield` takes `size` with default 26dp and scales its icon, corner, and score badge from that size. Home does not pass a size.

The approval `Column` is `weight(1f).signTxScrollbar(scroll).verticalScroll(scroll)`. `signTxScrollbar` reads `ScrollState.value` and `maxValue` during composition and draws the track and thumb after the content, in viewport coordinates. `maxValue == 0` draws nothing. When `maxValue` is greater than 0, a strip on the right, as wide as the 4dp track plus the 2dp inset, consumes pointer events and does not change `ScrollState`. Drags that start outside that strip scroll the column.

No preference, file, or new string key. Copy uses `accounts.copy` and `copy.copied`.
