# Private balance on the Default Ring

Idea only. Not a version contract.

## Web wallet (0.59.0, shipped)

A signing account can keep a private balance on Helius's permissionless Default Ring. Home gains a private-balance tab. The user registers once, then sees decrypted totals, shields public tokens in, sends to another registered address, merges notes, and unshields back to a public address. Custom Rings are out of scope. 0.59.1 shows private amounts with mint decimals. 0.61.0's auto-approval covers Shield, Unshield, private Send, Register, and a small Merge when that switch exists.

## App

The Android app has public holdings, public send, and the Jupiter trust shield on a row. It has no private-balance tab and no register, shield, unshield, private send, or merge. A later version would add that Default Ring loop. Do not add the 0.61.0 approval switch in the same slice unless that version also adds the main-activity approval screen. See [wallet-driven approval](./wallet-driven-approval.md).
