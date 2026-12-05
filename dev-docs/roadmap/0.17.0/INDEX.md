# 0.17.0 — Address book drag reorder

- **Status:** `shipped` (2026-12-05). Matches the roadmap table. Changelog: [`changelog.md`](../../../changelog.md) heading `0.17.0 — 2026-12-05`.
- **Previous:** [0.16.0](../0.16.0/INDEX.md) (shipped). Sign message, Sign in, send, and the address-book record stay as shipped.
- **Design demo:** [`wallet-overall-v1.html`](../../design-demos/wallet-overall-v1.html) has no address-book management frame. The list layout stays the [0.14.0](../0.14.0/INDEX.md) list row, with one grip added on the leading edge. Web `airicyu/airwave-wallet` 0.43.0 supplies the grip and the drop line. It does not supply popup pixel layout.

## Product

On the menu address-book list, the user drags a card by its grip and drops it in a new place. The file order becomes that order. Send → Choose address → Address book shows the same order. Copy, rename, delete, and add stay as in 0.14.0.

## Read order

1. This file
2. [`docs/reasoning.md`](./docs/reasoning.md)
3. [`docs/how.md`](./docs/how.md)
4. [0.14.0 INDEX](../0.14.0/INDEX.md) (store, list, add, rename, delete, picker)

## Decided

| Topic | Decision |
|-------|----------|
| Store | The file stays `airwave.addressBook.v1`. A card stays `id`, `name`, and `address`. Reorder writes the same array with the cards permuted. It does not add a field. A missing file and an empty array stay empty and have nothing to drag. Bytes that do not parse stay untouched. Reorder does not run and does not write. A write still happens only after a successful parse of the current file, through the existing store write |
| Order rule | The new order is a permutation of the current card ids: same length, no duplicate, no unknown id, no missing id. Anything else does not write and does not add a catalog key. The list does not show an error for that rejection. The same order as the file is a third outcome, not a saved change, and does not write. The model writes only a saved change. Add still appends. Rename and delete do not reorder the remaining cards |
| List | The top bar is back, the centered title `menu.addressBook`, and `ic_kebab` (content description `menu.menu`) which opens the existing hamburger. Under that, one row is the same title on the left and a 36dp plus with a 1dp accent border (content description `common.add`) on the right. The plus is hidden when the file does not parse. Each readable card is a rounded elevated row with a 1dp soft stroke: grip, then the name when it is not blank, then the shortened address with copy beside it, then a 28dp boxed rename, then a 28dp solid danger delete. The delete dialog stays. The name and the shortened address are still not navigation targets. Copy, rename, and delete do not start a drag. While a card is dragging, that card body is at 55% opacity |
| Grip | Leading control, the same Canvas handle as the account list: 28dp by 44dp, two columns of five dots, radius 2dp, 5dp gaps, muted text color. Content description `addressCards.reorder`. A pointer down on that grip is the only start. The in-flight drag (card id, pointer, and line) lives on the menu list composable. It is not a field on `WalletModel`. It clears on pointer up and when that screen leaves. It is not written until release. Movement of at least 8dp makes the drag live. Until then, releasing does not reorder. While the drag is live, the card stays in place and the list scrolls with the pointer so the line can sit on a card that started off screen. The dragged card is drawn at 55% opacity. The top half of the card under the pointer inserts before that id, and the 2dp accent line (`AirwaveColors` accent) sits on that card's top edge. The bottom half inserts after that id, and the line sits on the bottom edge. Release writes one permutation and clears the line. A drag that ends on the same index does not write |
| Picker | The address-book tab of Choose address does not show the grip and does not drag. Its rows stay a dot, the name, and the shortened address, in the new file order. Tapping still writes the full address into the recipient |
| Copy | `addressCards.reorder`: Reorder / 排序 / 排序. No other new catalog key |
| Files | Reorder is a function next to the existing address-book rules, called from the list screen. Do not add an Activity. Do not add a Gradle dependency. Do not change `versionCode`. On ship, `versionName` becomes `0.17.0` |

## Still to decide before implementation

(empty)

## Not this version

| Item | Where it goes |
|------|----------------|
| `.sns` names on a card or on send | [backlog/sns-names.md](../backlog/sns-names.md) |
| Drag reorder of accounts or of settings rows | Not this version |
| Editing a saved address | Not this version. Delete and add again |
| A change to Mobile Wallet Adapter or to `MwaActivity` | Not this version |
| Private send | [backlog/private-balance.md](../backlog/private-balance.md) |

## Acceptance

From `android/`, set `JAVA_HOME` to the Android Studio JBR:

```text
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Hand-test on one Android emulator. Do not paste a key or an address into the repo.

1. With two or more cards, dragging the first card's grip below the second writes that new order. Leaving the menu and opening Address book again shows the new order. Killing the process and unlocking again shows the same order.
2. Copy, rename, and delete on a row still do those jobs and do not start a drag. A press on the grip that moves less than 8dp does not change the file.
3. Send → Choose address → Address book lists the cards in that file order and has no grip. Tapping a row still fills the full address.
4. A file that does not parse still shows `addressCards.unreadable`, hides the plus, shows no grip, and is not replaced. Add still appends. The vault file is unchanged by a reorder.

Unit tests cover a permutation write, a same-order no-op, a rejected order (duplicate id, unknown id, wrong length), and that unreadable bytes are not replaced. The Gradle command above is the check.

## Tracks

1. **Reorder rule.** A pure function accepts the current cards and an ordered id list and returns the permuted cards or a rejection. Unit tests cover the acceptance cases for that function.
2. **List drag.** The menu list shows the grip, drags only from it, and writes through the existing store. The picker order follows the file and does not drag.
