# 0.22.0 how

Do not start Track 1 until the INDEX status is `in progress` and **Still to decide before implementation** is empty. 0.21.0 is still `in progress`.

## Native library

Build `libairwave_spr.so` for `aarch64-linux-android` and `x86_64-linux-android`. Link with `-Wl,-z,max-page-size=16384`. Ship both ABIs under `jniLibs`. Load it with `System.loadLibrary`. UniFFI generates the Kotlin types. The crate depends on `spr-client` 0.10.0 (`solana-rpc` feature), `spr-keypair` 0.10.0, `spr-transaction` 0.10.0, `spr-interface` 0.10.0, and `spr-prover-tee` 0.10.0.

Construct `SprClient` with the cluster host and the stored Helius key:

- RPC: `https://{mainnet|devnet}.helius-rpc.com/?api-key=`
- Indexer and prover: `https://{mainnet|devnet}.helius-rpc.com/v1/spr?api-key=`
- Prover: `SignedTeePolicy` for that network before the first prove call

Do not log the key, the seed, the viewing key, or the witness.

## Call boundary

| Kotlin call | Native work | Returns |
|-------------|-------------|---------|
| `sync` | Indexer history for this account's view tag, then `decrypt_spendable` | Registered flag, and per-mint base-unit totals as digit strings |
| `registrationTransaction` | Unsigned register transaction | Unsigned bytes |
| `depositTransaction` | Shield witness, remote prove, unsigned transaction | Unsigned bytes |
| `transferTransaction` | Recipient must already be registered. Private-send witness, remote prove | Unsigned bytes |
| `mergeTransaction` | Merge witness, remote prove | Unsigned bytes |
| `withdrawalTransaction` | Unshield witness, remote prove | Unsigned bytes |
| `acknowledge` | Sync again at the confirmed slot | Same shape as `sync` |

The unlocked seed is copied into the native call and zeroized there before the call returns. Kotlin signs the unsigned bytes with the existing vault signer and submits on the existing send path. A watch-only account never calls these functions.

Amounts that cross the boundary are digit strings. Kotlin parses them with `BigInteger`.

## Not in this file yet

Screen rows, catalog strings, and the hand-test script wait on the phone frame and the mint scope in the INDEX.
