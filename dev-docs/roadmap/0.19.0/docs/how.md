# 0.19.0 how

INDEX wins on conflict. Version-1 budget and priority fee follow [0.13.0](../../0.13.0/INDEX.md) and `SignTxMath.v1SendLimit`.

## Scan

For each signing address of the active account, call `getTokenAccountsByOwner` twice: legacy `TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA` and Token-2022 `TokenzQdBNbLqP5VEhdkAS6EPFLC1PHnBqCXEpPxuEb`. Parse amount, mint, owner, state, lamports, extensions, and close authority with digit strings. Keep a row only when amount is `0`, state is not frozen, owner equals the scanned address, and close authority is absent or equals that owner. Drop Token-2022 when any extension is present. `rentLamports` is that account's lamports as `BigInteger`.

## Close transaction

Fee payer is the owner. Each Close instruction is program-specific. Accounts, in order: the token account (writable), the owner as destination (writable), the owner as authority (signer). Instruction data is the single byte `9`. Compute-budget instructions use the same version-1 write path as send. One `getLatestBlockhash` (`confirmed`) may be shared by the wave. `lastValidBlockHeight` is stored with the unsigned bytes.

## Pack

Group by owner and token program. Add Close instructions until the next one would make the serialized version-1 transaction longer than 1232 bytes. Output is the list of groups. Pick and confirm both call it.

## Submit

Sign with that owner's seed from the vault session. Submit every signed transaction without cancelling siblings. Poll `getSignatureStatuses` until `confirmed` or `finalized`, or until 60 seconds, and treat a passed `lastValidBlockHeight` as expired. Do not add a Gradle dependency.

## Routes

Home stack destinations: pick, confirm, sending, result. They are not Activities.
