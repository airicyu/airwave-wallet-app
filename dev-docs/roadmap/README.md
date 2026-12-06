# Airwave Wallet App roadmap

Version contracts for **airwave-wallet-app**. Start here with no chat history.

**Language:** new roadmap prose is English (see the repo-root `AGENTS.md`). Paths, type names, JSON keys, and commands stay English. Shipped docs through 0.4.0 stay as they were written.

The Chrome extension roadmap in `airicyu/airwave-wallet` does not apply here.

Versions proceed one named INDEX at a time. Do not open the next number unless the user names it. Phone sketches live in [`../design-demos/`](../design-demos/README.md).

| File | Answers |
|------|---------|
| [GUIDELINES.md](./GUIDELINES.md) | How to write a self-sufficient version INDEX |
| [agent-workflow.md](./agent-workflow.md) | Design review, HANDOFF, Tracks, ship checklist |
| [../code-design.md](../code-design.md) | Kotlin file responsibility, Activities, shared lock, MWA session |
| [../DOMAIN.md](../DOMAIN.md) | Domain terms |
| [../design-principles.md](../design-principles.md) | Screen rules when INDEX is silent |
| [unversioned.md](./unversioned.md) | Code changes not yet assigned to a version |
| [../../.agents/skills/version-delivery/](../../.agents/skills/version-delivery/SKILL.md) | Deliver one version |

| Version | Status | Summary |
|---------|--------|---------|
| [0.1.0](./0.1.0/INDEX.md) | shipped | Native Android MVP: app password, generate burner, home + widget, empty tabs, MWA |
| [0.2.0](./0.2.0/INDEX.md) | shipped | Hamburger menu (empty rows + Settings + Lock); settings hub; mobile UI + blue theme |
| [0.3.0](./0.3.0/INDEX.md) | shipped | Home assets: SOL, SPL, Token-2022, Jupiter shield |
| [0.4.0](./0.4.0/INDEX.md) | shipped | Account list: 12-word, burner, import, watch. Combined row does not create |
| [0.5.0](./0.5.0/INDEX.md) | shipped | MWA connect on `MwaActivity`; unlock stays on that session; sign methods decline |
| [0.6.0](./0.6.0/INDEX.md) | shipped | MWA `sign_messages` on `MwaActivity`; no off-chain message format |
| [0.7.0](./0.7.0/INDEX.md) | shipped | MWA `sign_transactions`: legacy, v0, and v1 approval; no submit; no AI |
| [0.8.0](./0.8.0/INDEX.md) | shipped | Combined wallet account UI, matching the local web create and manage flow |
| [0.9.0](./0.9.0/INDEX.md) | shipped | MWA `sign_and_send_transactions`: same approval as 0.7.0, then submit |
| [0.10.0](./0.10.0/INDEX.md) | shipped | Source structure: split oversized files and group packages. No behavior change |
| [0.11.0](./0.11.0/INDEX.md) | shipped | Home Activity tab and settings fee page, matching the web wallet |
| [0.12.0](./0.12.0/INDEX.md) | shipped | Token detail for one Home asset row. Send is drawn and does not navigate |
| [0.13.0](./0.13.0/INDEX.md) | shipped | In-wallet send: form, version-1 transfer, tracing-ring wait, then sign and submit |
| [0.14.0](./0.14.0/INDEX.md) | shipped | Address book, and send-wait copy under the tracing ring |
| [0.15.0](./0.15.0/INDEX.md) | shipped | Token-2022 Scaled UI Amount display, matching the web wallet |
| [0.16.0](./0.16.0/INDEX.md) | shipped | Off-chain message body on Sign message; SIWS Sign in on authorize |
| [0.17.0](./0.17.0/INDEX.md) | shipped | Address book: drag a card by its grip to a new file order |
| [0.18.0](./0.18.0/INDEX.md) | shipped | Activity: scroll to the bottom to append the next older page |
| [0.19.0](./0.19.0/INDEX.md) | shipped | Close empty token accounts: reclaim rent from zero-balance token accounts |
| [0.20.0](./0.20.0/INDEX.md) | shipped | SNS names: public Send and the address book accept a `.sns` name via the SNS SDK Proxy |
| [0.21.0](./0.21.0/INDEX.md) | shipped | Sign simulation failure sheet: on-chain `err` and logs open over the approval and stay the snapshot from that tap |
| [0.21.1](./0.21.1/INDEX.md) | shipped | Sign approval: token icons, mint line with copy, smaller row, viewport scrollbar |
| [0.22.0](./0.22.0/INDEX.md) | draft | Private balance on the Default Ring via the Rust `spr-client`, loaded in the APK. Screen chrome is not decided |

**Patch** (`0.1.1`, …) = bugfix for the current minor only. **Minor** (`0.2.0`, …) = new scheduled features.

Ideas: [backlog/INDEX.md](./backlog/INDEX.md) (empty until you add rows). Architecture bans: [GUIDELINES.md](./GUIDELINES.md).
