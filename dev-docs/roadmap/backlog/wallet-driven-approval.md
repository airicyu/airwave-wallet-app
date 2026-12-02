# Wallet-driven transaction approval

Idea only. Not a version contract.

## Web wallet (0.61.0, shipped)

Settings has a row, Transaction approval, between Transaction fee and Wallet lock. One switch, wallet-driven transaction auto approval, defaults to on.

On: public Send, Shield, Unshield, private Send, Register, and Merge of 52 notes or fewer sign and submit from the form, then show the confirming spinner. They do not open the transaction-approval screen.

Off: those same actions open today's approval screen, with an action heading (Confirm send, and the matching headings for the other actions).

Close-empty and Merge of 53 or more notes keep their own confirms. Site and dApp sign requests stay on approval.

## App decision

The Android app stays on the auto-approval path for wallet-driven transactions: the form builds, signs, and submits, then shows the confirming wait copy. There is no Settings switch, and there is no transaction-approval page on the main activity.

Keep that until a later version explicitly asks for the off path. That version must add the main-activity approval screen. Do not add the switch before that screen exists.
