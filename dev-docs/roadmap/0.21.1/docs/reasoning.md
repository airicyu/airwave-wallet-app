# 0.21.1 reasoning

The phone approval is narrower than the web sign panel. Putting `SYMBOL · mint` on one line crowds the signed amount, and an empty icon box hides which mint moved.

The symbol stays on the first line. The mint moves under it because that is the only extra identity the user needs before approving, and copy belongs next to the mint rather than on the amount.

Native SOL has no mint in the simulation delta. Its icon is the wrapped-SOL Jupiter icon, the same image Home already uses for SOL. Devnet skips Jupiter, matching the existing holdings lookup, so this patch does not add a second metadata source.

The scrollbar is an indicator. Android scroll views do not treat the thumb as a control. Drawing it inside `verticalScroll` would translate it with the content, so it is drawn on the viewport. The painted strip consumes touches so a drag on the thumb does not scroll the column underneath.

Home keeps the 26dp shield. Only the approval row asks for 18dp, through a size argument, so asset rows do not shrink.
