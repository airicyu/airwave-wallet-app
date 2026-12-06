# 0.22.0 — Private balance on the Default Ring

- **Status:** `draft`. Matches the roadmap table. Do not implement while 0.21.0 is `in progress`, and do not implement while **Still to decide before implementation** is non-empty.
- **Previous:** [0.21.0](../0.21.0/INDEX.md) (`in progress`). This version is opened because the user named it.
- **Idea:** [Private balance](../backlog/private-balance.md). Web wallet 0.59.0. This app adds the Default Ring loop. It does not add the 0.61.0 wallet-driven approval switch. See [wallet-driven approval](../backlog/wallet-driven-approval.md).

## Product

A signing account can register once on Helius's permissionless Default Ring, then read a decrypted private balance, shield public tokens in, send privately to another registered address, merge notes, and unshield back to a public address. Custom Rings are out of scope.

The protocol runs in-process as a Rust native library (`spr-client` 0.10 and the matching `spr-*` crates), loaded from the APK. Kotlin does not reimplement Poseidon, note encryption, witness layout, or Groth16. The library calls the three Helius services with the stored Helius API key: Solana RPC, the privacy indexer, and the remote prover. Decryption stays on the device. The prover receives the witness under Helius's signed TEE policy. The existing vault signer signs the unsigned transaction the library returns. The seed and the viewing key are not logged and are not written to preferences.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.3.0 INDEX](../0.3.0/INDEX.md) (Helius key and public holdings)
5. [0.13.0 INDEX](../0.13.0/INDEX.md) (in-wallet sign and submit)

## Decided

| Topic | Decision |
|-------|----------|
| Ring | Default Ring only. Custom Rings, auditors, and delegated decryption are out. The viewing key stays in the native library for the length of the call |
| Library | One crate compiled with `cargo-ndk` to `libairwave_spr.so`, linked with 16 KB page alignment (`max-page-size=16384`). Pack `arm64-v8a` and `x86_64`. Do not pack `armeabi-v7a`. UniFFI generates the Kotlin binding. Crate pin is `spr-client` 0.10.0 with the matching 0.10.0 `spr-keypair`, `spr-transaction`, `spr-interface`, and `spr-prover-tee`. `spr-hasher` stays at the version those crates require (0.8.0 in the 0.10.0 release) |
| Services | One stored Helius API key, the same key 0.3.0 and 0.11.0 already persist. Mainnet uses `https://mainnet.helius-rpc.com/?api-key=`. Devnet uses `https://devnet.helius-rpc.com/?api-key=`. Indexer and prover use that host's `/v1/spr` base. The prover client sets `SignedTeePolicy` for that network before any prove request. No second key, no key in a log |
| Calls | Kotlin passes the unlocked signing seed only into the native call, then the native side zeroizes its copy. The native API is `sync`, `registrationTransaction`, `depositTransaction`, `transferTransaction`, `mergeTransaction`, `withdrawalTransaction`, and `acknowledge`. Each transaction call returns unsigned transaction bytes. Kotlin signs with the existing vault signer and submits with the existing RPC send path. `acknowledge` re-syncs to the confirmed slot. `sync` reports whether the account is registered and the decrypted per-mint totals as digit strings |
| Amounts | Private totals are chain base units in digit strings, then `BigInteger`. Display decimals come from the same mint metadata the public row already uses. No `Double` or `Float` |
| Accounts | Only a signing account. A watch-only account has no private tab actions |

## Still to decide before implementation

- Phone frame: where the private-balance tab sits on Home, and the row order, titles, and glyphs for register, balance, shield, private send, merge, and unshield. No design-demo HTML exists yet. Do not invent that chrome in this draft.
- Which public mints this version can shield. SOL only, or SOL plus the SPL and Token-2022 mints the public list already shows.
- Whether merge is a visible action or only runs when the library says the note count requires it.
- Devnet versus Mainnet for the first hand test, and whether a missing Helius key reuses the 0.3.0 RPC guide.

## Out of scope

- Custom Rings and on-device Groth16 proving (`zopro`, the Flutter mobile SDK)
- Reimplementing the protocol in Kotlin
- The 0.61.0 wallet-driven approval switch and a new main-activity approval page
- Private-balance history UI
- Changing public holdings, public send, or the activity tab's data source

## Acceptance

Not writable until the phone frame and the mint scope above are decided. The hand test must then walk register, decrypted balance, shield, private send to a second registered address, merge when this version shows it, and unshield, on a device or emulator, with screenshots. `./gradlew :app:testDebugUnitTest` and `:app:lintDebug` will be named once the native boundary has unit tests that do not embed a real key.

## Tracks

1. Native library, UniFFI boundary, and Helius client wiring. No screen.
2. Private-balance screen and the six actions, after the phone frame is decided.
