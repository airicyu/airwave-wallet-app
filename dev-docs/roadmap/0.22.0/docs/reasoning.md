# 0.22.0 reasoning

The web wallet already integrates `@heliuslabs/spr`. This app has public holdings and public send only. Private balance is a UTXO note set, not an SPL token account. Reading it requires a viewing key and Poseidon. Spending it requires a Groth16 witness that matches the on-chain verifying key. Those crates are Rust (`spr-client` 0.10 and `spr-transaction`). A Kotlin rewrite would have to track circuit and byte-layout changes that already moved from 0.6 to 0.10 without migrating old notes.

The client and the Helius APIs are one path. The library, inside the app process, calls Solana RPC, the `/v1/spr` indexer, and the remote prover with the Helius key the app already stores. The indexer returns ciphertext. Decryption stays on device. The prover returns a proof for a witness; the spending key does not leave the device. `finish_unsigned` returns bytes the existing vault signer can sign, so the vault format and the Kotlin signer stay the source of custody.

Android loads that code as a normal native library. `cargo-ndk` emits `arm64-v8a` and `x86_64` shared objects. `minSdk` 26 is enough for that NDK target. 32-bit ARM is not packed. The link uses 16 KB page alignment so Android 15 devices with 16 KB pages load the same binary as 4 KB devices.

Dropped for this version: on-device proving, the Flutter `privacy-ring-mobile-sdk`, a JavaScript runtime for the TypeScript SDK, Custom Rings, and the wallet-driven approval switch. The switch needs the main-activity approval screen, which is still backlog.

A new Gradle-visible surface is the generated UniFFI binding plus the packed `.so`. That dependency is the published `spr-*` crates named in the INDEX, not a Kotlin SDK.
