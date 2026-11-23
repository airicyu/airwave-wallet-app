# 0.12.0 reasoning

Home already lists SOL, SPL, and Token-2022 balances. The phone frame `token-detail` is the next screen on that list: one holding, read from the snapshot the assets tab already holds. Send stays off this version because the send frames need a destination, an amount, and a built transaction. Drawing the Send control keeps the frame without starting that flow.

The page follows the web `TokenDetailView`: send only when that account can sign, a shortened mint with copy, and no overflow. The web privacy Shield button stays out because this app has no private balance. Dropped for this version: a second fetch, USD, the trust shield, address book, and any submit path. The amount stays the formatted base units already computed for the row.
