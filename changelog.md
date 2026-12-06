# Changelog

## 0.21.1 — 2026-12-07

### Sign approval expected changes

Each expected balance change on sign and sign-and-send shows a smaller shield and token icon. The symbol is one line. An SPL mint sits on the next line with copy of the full mint. Native SOL uses the wrapped-SOL icon and has no mint line. The signed amount is 15sp. When the approval is taller than the screen, a scrollbar stays on the right edge and tracks the scroll. Dragging that strip does not move the list. Dragging the content does.

---

## 0.21.0 — 2026-12-07

### Sign simulation failure sheet

An on-chain simulation failure on sign or sign-and-send no longer expands inside the expected-changes card. Failure details opens a sheet over the whole approval. The sheet keeps the error JSON and the last 20 simulation logs from that tap. Copy writes that text. Close and system Back dismiss the sheet and leave the request open. A refresh already in flight may update the card and does not rewrite the open sheet. RPC failures, unparseable transactions, and send-submit failures stay inline.

---

## 0.20.0 — 2026-12-06

### SNS names

Public Send accepts a Solana address or one finished `.sns` name. The field keeps the typed text. A line under it shows the address that Confirm will use, or a dash while the name is unfinished or unknown. Resolution is `GET https://sdk-proxy-v2.sns.id/resolve/{domain}` with no query. A burst of typing keeps one lookup, and the next lookup waits one second. Confirm resolves a name again and sends only when that address is the one on the line. The address book stores either an address or a `.sns` name. A saved target shows a book mark on that line.

---

## 0.19.0 — 2026-12-06

### Close empty token accounts

On Home Assets, a recycle glyph sits immediately left of refresh. It lists token accounts whose quantity is 0 for the signing address being viewed. The user selects them, confirms once, and the wallet signs and submits in the home session. Rent returns as SOL to each account's owner. A set that does not fit in one transaction is split. One failure does not cancel the others. The wait screen uses the same tracing ring as send.

---

## 0.18.0 — 2026-12-05

### Activity older rows

Home Activity still starts with the latest page of at most 20 rows. Reaching the bottom of that list appends the next older page from the same Helius or signature-list source. A short page stops. A failed older page keeps the rows already shown and shows Couldn't load older activity under the list. The rows stay in memory.

---

## 0.17.0 — 2026-12-05

### Address book drag reorder

The menu address book lists each card in a rounded row with a grip. Dragging the grip shows an accent line at the drop edge and does not move the card. Release writes that order into `airwave.addressBook.v1`. Choose address shows the same order and does not drag.

---

## 0.16.0 — 2026-12-03

### Off-chain message display

A version 1 Solana off-chain message on `sign_messages` shows its UTF-8 body on the Sign message card. The collapsed raw hex is that body. Approve still signs the original bytes, including the preamble.

### Sign in

An authorize request that includes `sign_in_payload` opens Sign in. The card is the SIWS statement `walletlib` composes for the active account. Approve returns that statement and an ed25519 signature on the authorize result. The wallet advertises `solana:signInWithSolana`.

---

## 0.15.0 — 2026-12-02

### Token-2022 Scaled UI Amount

Home, token detail, send balance, activity, and sign-approval SPL deltas show a Token-2022 Scaled UI Amount as truncated raw times the current multiplier. Send still builds the transfer in raw units. Jupiter USD totals use the scaled quantity. A mint without the extension is unchanged.

---

## 0.14.0 — 2026-11-29

### Address book

The menu address book saves a name and a Solana address in `airwave.addressBook.v1`, separate from the vault. The list can add, rename, and delete a card. On send, Choose address → Address book fills the recipient from that file. A file that does not parse is left on disk and shown as one error line.

### Send wait copy

While an in-wallet send is waiting, the tracing ring stays, and the screen also shows Confirming and Waiting for confirmation, the same two lines as the web send-status card.

---

## 0.13.0 — 2026-11-28

### Send a token

From token detail, Send opens a form for that holding. Confirm builds one version-1 transfer with the stored priority fee, shows the tracing-ring wait, then signs and submits. Success returns to assets. Failure stays on the form. External signing still uses the approval screen.

### Shared RPC and back bar

JSON-RPC POST for send, sign-transaction, and holdings goes through `SolanaRpc`. Holdings still reads the response text and uses the same 15-second timeout. Token detail and send share `HomeBackBar`.

---

## 0.12.0 — 2026-11-27

### Token detail

Tapping an asset row opens a read-only page for that holding, matching the web token detail. It shows the name, icon, and formatted amount. Native mint says Native. A token mint is shortened and can be copied in full. Send appears only when that account can sign, and tapping it does not navigate.

---

## 0.11.0 — 2026-11-17

### Home activity

Mainnet uses enhanced transactions when the stored Helius field is an API key, the same rule as the web wallet. The settings label is Helius API key, and a previously saved URL is stored as the key from its query. Other reachable clusters use the signature list. Rows stay in memory. Each row shows the kind, local time, detail, token icons, and an Orb link.

### Settings list and transaction fee

The settings list uses a stroke icon on each row. Transaction fee is its own page with the v1 priority fee and the legacy CU price. Each field saves only from its confirm button. A v1 transaction that has no priority fee uses the stored lamport value.

---

## 0.10.0 — 2026-11-16

### Source packages

Transaction byte readers moved into `SignTxCodec`, the v1 message into `SignTxV1`, and the combined-account manage screens into `CombinedManageScreens`. Account, settings, shell, and home code moved into those packages. Behavior is unchanged.

---

## 0.9.0 — 2026-11-16

### Sign and send

MWA `sign_and_send_transactions` uses the 0.7.0 approval screen, then submits and returns one signature. `sign_transactions` still does not submit.

### Unlock keyboard

The unlock screen focuses the password field and opens the keyboard.

---

## 0.8.0 — 2026-11-16

### Combined account create and manage

Combined wallet account UI follows the local web wallet. Creating one stages local accounts until Confirm, then returns to the create screen. Leaving that picker without Confirm does not change the draft. A combined account's overflow opens the same manage page shape as other accounts: manage the members, or remove the combined account with no second confirmation.

### Reveal key

The reveal-key screen matches the web wallet: title Reveal key, a masked secret card, the password label above the field, and an eye button.

### Remove account

Removing a signing or watch account from its manage page asks "Remove this wallet account?" in a dialog. Cancel leaves the account.

### Account overflow

The overflow on a signing or watch account opens the manage page: the full address, Reveal private key, and Remove wallet account. It does not open a small menu.

### Combined account mark

A combined wallet account uses the stacked-layers mark in the account list, the same mark as the web wallet.

### Remove a member

Removing a member from a combined wallet account happens on the trash tap, with no confirmation.

### Copy check

Every copy icon turns into a green check for 1.6 seconds after a tap, matching the web wallet.

### Main wallet card

The main-wallet card label is Main wallet. Its copy control, and each member's copy control, sit on the address line. The member check is a 34dp circle, the trash is a filled danger square, and the grip uses the account-list 2×6 dots.

### Add members

Adding members follows the web wallet after 0.59.0. The local list is a checkbox row with the name on the left and the short address on the right, under a line that asks which accounts to add. Pasted text splits on whitespace, commas, and line breaks.

---

## 0.7.0 — 2026-11-11

### Sign transactions

MWA `sign_transactions` approval for one legacy, v0, or v1 payload. The wallet simulates, can edit compute budget on an unsigned transaction, and returns signed bytes. It does not submit. No AI card. `sign_and_send_transactions` still declines. The approval chrome follows the web wallet sign-transaction popout: copy on the account and site, the simulation card, the fee editor, and decoded instruction details.

### Connect screen

The connect screen uses the web connect popout: back, centered title, site letter tile, a rail to the account mark, then the account name and short address. Reject and Connect sit on one row.

### Sign message screen

The sign-message screen uses that same popout chrome: account pill, site chip, centered title, a message-payload card, and a collapsed raw-byte disclosure. It still signs the original bytes and does not parse an off-chain header.

### Approval file layout

MWA approval screens live under `ui/mwa`, split into connect, sign message, sign-and-send, and shared chrome. `WalletModel` lives in `session`, with shell routes, the approval request, and offer/approve/reject in their own files.

### Home chrome

Home uses the web home chrome: account pill, overflow, a section title with a refresh icon, and bordered token cards.

### Create-wallet die

The create-wallet die uses the web spacing. Burner: 22dp under the name field and 8dp above the public key. Seed phrase: the warning and the die share one row, 24dp under the name field and 28dp above the word grid. A tap shakes the icon for 210ms.

### Account list

The account list uses the web account-list chrome: a vertical overflow icon, an outlined add control with no fill, a tight active pill, a solid stroke on the other rows, pencil and overflow aligned with the account name, a copy control on the short address, and a 2×6 dot grip. While dragging, the row stays put at reduced opacity and an accent line marks the insertion slot. The order changes when the drag ends.

---

## 0.6.0 — 2026-11-08

### Sign messages

A connected dApp can request `sign_messages`. `MwaActivity` shows the message bytes and returns one ed25519 signature. The vault stays on that activity's unlock screen when it is locked. `sign_transactions` and `sign_and_send_transactions` still decline.

---

## 0.5.0 — 2026-11-07

### Connect

`solana-wallet:` opens `MwaActivity`. A locked vault stays on the unlock screen until the user unlocks, then Connect authorizes the active account. The walletlib auth database is kept so a later `auth_token` can reauthorize. `sign_messages` is 0.6.0. Sign-and-send stays unscheduled.

### Playground

`bun run playground` starts Solana Mobile playground (`http://localhost:4747` on the emulator). The repo no longer ships `mwa-test-web/`.

---

## 0.4.0 — 2026-10-26

### Multi-account vault

The vault holds a 12-word seed, a burner, an imported mnemonic or secret, and a watch-only account. The active account switches from the list or the home pill. The add-account chooser and inner screens match the overall-v1 phone frames. The combined row is visible and does not create an account.

### Short addresses

Displayed addresses are the first 4 characters, `…`, and the last 4.

### Verified token shield

The verified token shield uses the web TokenTrust vector on a rounded fill, with the organic-score badge on the shield.

---

## 0.3.0 — 2026-10-26

### Home assets

Home Assets lists native SOL, SPL Token, and Token-2022 for the active address. Jupiter supplies the name, icon, and verified shield to the left of the token icon. Activity stays empty.

### Missing RPC

Mainnet with no RPC shows the Helius guide instead of a public node.

---

## 0.2.0 — 2026-10-20

### App shell

The native Android shell follows the extension wallet information architecture: a hamburger top sheet, a Network cluster picker, a Settings hub (language, RPC, API keys, AI, CU price, and wallet lock with idle auto-lock), and empty menu placeholders.

### Visual contract

The mobile visual contract is `dev-docs/design-demos/wallet-020.html`: bottom tabs, an unlock gradient with the brand mark, and aligned secret and RPC inline actions. The theme is Airwave blue on dark.

### Settings store

Durable settings are the JSON document `airwave.settings.v1` in encrypted preferences. MWA sign-and-send still resolves RPC from the request chain, with per-cluster custom endpoints from settings.

---

## 0.1.0 — 2026-10-18

### First build

The first native Android build sets an app password, generates one burner wallet, and opens a home screen with a wallet widget. Assets and Activity are empty tabs. dApps connect and request signatures through Mobile Wallet Adapter.
