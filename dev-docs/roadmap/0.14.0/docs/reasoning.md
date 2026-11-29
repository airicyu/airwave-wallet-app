# Reasoning — 0.14.0

0.13.0 shipped send and left the address-book tab empty on purpose. The web wallet already stores contacts beside the vault, not inside it, and the send picker reads that list. This version does the same job on Android: one file of cards, a menu page that adds, renames, and deletes, and the existing Choose address tab that fills the recipient.

The record matches the web `AddressCard`: `id`, `name`, `address`. The name is optional and at most 15 characters, which is the web account-label limit the add field already uses. The address is a trimmed Base58 public key, and the same string cannot be stored twice. New cards append. Rename does not change the address. There is no drag reorder; the web wallet has it, and the phone frame does not.

The list row uses the existing copy, rename, and trash strokes. The name and the shortened address are not buttons. A file that does not parse stays on disk and the list shows one error line instead of an empty book. The picker follows `send-pick-address`: a dot, the name, and a shortened address. The overall pack has no list, add, or rename frame, so those screens are specified in the INDEX from the web flow and the accounts sub-page chrome already used in this app. The menu stops using the empty placeholder.

Dropped: reorder, editing an address in place, import and export, private send, a new Activity, a new Gradle dependency, and any Mobile Wallet Adapter change. The pending send stays in memory, as in 0.13.0. The book file is durable and is not an in-flight approval.
