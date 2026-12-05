# 0.17.0 how

Direction only. The INDEX is the requirement.

## Track 1

1. Add `AddressBookRules.reorder(cards, orderedIds)` beside `add`, `rename`, and `remove`. When `orderedIds` is not a permutation, return `Rejected` with no new catalog key. The list does not show that rejection. When the order is unchanged, return a third outcome that is not `Saved`. When the order differs, return `Saved` with the cards in `orderedIds` order.

## Track 2

2. `WalletModel` gains one function that reads `AddressBookFile.Cards`, calls that rule, and writes only a `Saved` change. An unchanged order does not write. An unreadable file returns `addressCards.unreadable` and does not call the store.
3. On the menu list row, draw the account-list grip at the leading edge: a 28dp by 44dp canvas, two columns of five dots, radius 2dp, 5dp gaps, muted text color. Content description `addressCards.reorder` in all three catalogs.
4. Pointer down on the grip records the card id on the list composable, not on `WalletModel`. A move under 8dp is not a drag. At 8dp, the card stays in place at 55% opacity, the list scrolls with the pointer, and a 2dp accent line marks the top edge when the pointer is in the top half of the card under it, or the bottom edge when it is in the bottom half. Pointer up calls the model function once and clears the drag. Leaving the screen clears the drag without a write. Copy, rename, and delete ignore that pointer path.
5. Do not put the grip on the Choose address address-book tab. That tab already reads `addressBook` order.
6. Unit tests in `AddressBookTest` cover permutation, same order, duplicate id, unknown id, wrong length, and unreadable bytes left in place.
7. Check with the Gradle command in the INDEX, then walk acceptance items 1–4 on an emulator and capture the list before the drag, during the drag, and after the drop.
