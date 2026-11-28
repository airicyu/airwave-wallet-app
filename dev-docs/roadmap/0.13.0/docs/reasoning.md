# Reasoning — 0.13.0

Token detail already shows Send and does not navigate. The web wallet's next step is one form, then an in-memory unsigned transfer, then the same approval chrome as a dApp sign, then submit and confirm. This version does that closed loop inside the main wallet activity.

The form follows the web send form and the phone frames `send` and `send-pick-address`: balance, amount, 50%, max, recipient, book, confirm. The overflow glyph on the `send` frame is not drawn, because the web form has no overflow action. The address-book tab is drawn and stays empty. This app has no contact store, and adding one is a separate product.

The transaction matches the web `buildWalletSendTransaction` rules that this app can already express: version 1, fee payer is the signer, native SOL is a system transfer, any other holding is `TransferChecked` on the row's token program, and a missing recipient token account is created in the same transaction. Amounts stay `BigInteger`. The priority fee is the value already stored for v1. This build writes the compute-unit limit and the loaded-accounts data size the same way the web wallet send does, after one simulation. A failed simulation does not submit. The approval screen does not offer Apply. Pending bytes stay in memory. Process death drops the send.

Approval reuses `SignTxBody` on the home stack. `MwaActivity` stays the dApp path. Approve signs and submits the way 0.9.0 already submits. Reject returns to the form. Success returns to assets and refreshes holdings.

Dropped: a saved address book, private balances, scaled UI amounts, a new Activity, a new Gradle dependency, and any MWA capability change.
