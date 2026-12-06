# 0.21.1 — Sign-transaction expected-change row

- **Status:** `shipped` (2026-12-07). Matches the roadmap table. Changelog: [`changelog.md`](../../../changelog.md) heading `0.21.1 — 2026-12-07`.
- **Previous:** [0.21.0](../0.21.0/INDEX.md) (shipped).
- **Screen:** The sign and sign-and-send approval stays [0.7.0](../0.7.0/INDEX.md) Screen and [0.9.0](../0.9.0/INDEX.md) Screen, including the 0.21.0 failure sheet. This patch changes only the expected-change rows and the approval column's scroll indicator.

## Product

On the sign-transaction and sign-and-send approval, each expected balance change shows a small shield, a small token icon, the symbol, and the signed amount. A token row puts the shortened mint on a second line with a copy control. The approval column draws a scrollbar when its content is taller than the viewport. The thumb is not a drag handle.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.7.0 INDEX](../0.7.0/INDEX.md) (expected changes, refresh, instructions)
5. [0.21.0 INDEX](../0.21.0/INDEX.md) (failure sheet, unchanged)

## Decided

| Topic | Decision |
|-------|----------|
| Which screens | Sign transaction and sign-and-send share `SignTxBody`. Both get this row and this scrollbar. Home assets, token detail, and the failure sheet do not |
| Row order | Left to right: shield slot 18dp, token icon 20dp, text column, then the signed amount. The amount is semibold, 15sp, green when the change is positive and danger when it is negative. The symbol is semibold 14sp. Vertical padding of the row is 2dp and the gap between parts is 6dp |
| Shield | Native SOL always shows `HoldingShield` with no score, at 18dp. An SPL row shows it at 18dp only when Jupiter marked the mint verified, and then the score is the same organic-score label as 0.3.0. Home assets keep the 26dp shield |
| Icon | Each row stores `iconUrl`. On Mainnet, Jupiter token search supplies it. Native SOL uses the wrapped-SOL mint `So11111111111111111111111111111111111111112`. An SPL row uses that mint's icon. The image is the existing `TokenIcon` circle. Devnet does not call Jupiter, so those icons stay empty circles. A missing or non-https icon stays an empty circle |
| Name | The first line is the symbol. When Jupiter returns a symbol, the row name and symbol are that symbol. When that symbol is empty, the first line is `BurnerKeys.short` of the mint, and the mint line still shows that same shortening plus copy. The shortened mint is not appended on the symbol line. Native SOL keeps the label `SOL` and an empty mint. The 15sp amount is still the sign, the magnitude, and the symbol |
| Mint line | When the mint is non-empty, a second line shows `BurnerKeys.short` of the mint at 12sp muted, then the existing `CopyIcon` at 14dp. Copy writes the full mint. Content descriptions stay `accounts.copy` and `copy.copied`. Native SOL has an empty mint and no second line |
| Scrollbar | The approval column above Reject and Approve scrolls as it does today. The indicator is drawn on the viewport, outside the scrolled content, so it stays at the right edge. It is hidden when the content fits. When it shows, a 4dp track at 12% white and a thumb at 72% white sit 2dp from the right and from the top and bottom. The thumb is at least 36dp and moves with the scroll offset. A strip as wide as the track plus the 2dp inset consumes pointer events and does not change the scroll offset. A drag that starts outside that strip scrolls the column. No other screen gains this indicator |
| versionCode | Stays `1`. `versionName` becomes `0.21.1` on ship |

## Still to decide before implementation

None.

## Out of scope

- Dragging the scrollbar
- A local SOL bitmap when Jupiter has no icon
- Devnet token metadata
- Instruction-list copy buttons, fee-card type size, and the 0.21.0 failure sheet
- v0 address-lookup resolution (`SignTxLookups`, `loadedAddresses`). That work is in the tree and is not this patch. It is listed in [`unversioned.md`](../unversioned.md)
- A new storage key, Gradle dependency, or Mobile Wallet Adapter method

## Acceptance

1. On Mainnet, a native SOL change shows the wrapped-SOL icon and a shield with no score. An SPL change shows that mint's Jupiter icon. A verified SPL mint shows the shield and score. The symbol is one line. The amount is 15sp.
2. An SPL row shows the shortened mint on a second line and a copy control. Copy writes the full mint. Native SOL has no mint line.
3. When the approval content is taller than the viewport, a scrollbar stays on the right of that viewport and moves with the scroll offset. It is absent when the content fits. A drag that starts on the track strip does not change the scroll offset. A drag that starts elsewhere still scrolls.
4. Home asset rows still use the 26dp shield. `versionCode` stays 1.
5. On Devnet, SOL and SPL rows keep empty icon circles. SOL still shows the scoreless 18dp shield. An SPL row shows the 18dp slot with no shield.

## Hand test

On a device or emulator, open a Mainnet sign approval that changes SOL and at least one SPL mint, with the instruction list long enough to scroll. Each row shows the small shield slot, a round icon, the symbol, and a 15sp signed amount. The SPL row shows the shortened mint and a copy icon; copying pastes the full mint. SOL has no mint line. Scrolling the approval by dragging the content moves a thumb on the right edge. A drag that starts on that edge strip does not move the list. When the content fits, no thumb is drawn. On Devnet the same rows show empty icon circles, SOL still has the scoreless shield, and the SPL slot has no shield. `./gradlew :app:testDebugUnitTest` and `:app:lintDebug` pass. There is no new unit test: the change is layout and a Jupiter icon field.

## Tracks

1. Store `iconUrl` on each expected-change row. Native SOL keeps the symbol `SOL` and an empty mint, and takes its icon from wrapped SOL.
2. Draw the smaller row, the mint line, and the viewport scrollbar.
