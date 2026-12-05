# SNS names on send and the address book

Idea only. Not a version contract.

## Web wallet (0.62.0, shipped)

Public Send and private Send accept a `.sns` name as well as a Solana address. The address book can store an address or a `.sns` target. The resolved address stays visible. The field keeps the name the user typed. Confirm uses the resolved address.

## App

0.13.0 send and 0.14.0 address book accept a Base58 address only. A later version would resolve a finished `.sns` name on the selected cluster and show that address before confirm. Private Send depends on [private balance](./private-balance.md) and is not part of a public-send-only slice.
