# Close empty token accounts

Idea only. Not a version contract.

## Web wallet (0.21.0, shipped)

On Home, for the account being viewed, the user can select token accounts whose quantity is 0, confirm once, and have the wallet sign and submit. Rent comes back as SOL. A set that does not fit in one transaction is split. One failure does not cancel the others. This is not a dApp method and does not use the site approval popout. Close-empty keeps its own confirm, including when wallet-driven auto-approval is on.

## App

The Android app has no close-empty screen. Holdings already omit a zero balance. A later version would add the picker, the confirm, and the reclaim transfer on the main activity.
