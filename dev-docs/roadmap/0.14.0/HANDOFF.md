# HANDOFF — 0.14.0

Shipped 2026-11-29. `version.md` and Android `versionName` are `0.14.0`. Do not open 0.15.0 unless the user names it.

## Read order

1. `dev-docs/roadmap/0.14.0/INDEX.md`
2. `docs/reasoning.md`
3. `docs/how.md`

## Product

Save address cards in `airwave.addressBook.v1`. Menu list can add, rename, and delete. Send → Choose address → Address book fills the recipient. No reorder. No vault write. No MWA change.

## Track order

A store and rules. B list, add, rename, delete. C send picker tab.

## Bans

Do not write the vault from the book path. Do not replace an unreadable book file. Do not add a Gradle dependency. Do not reorder cards. Do not change MWA.

## Done

Store, rules, screens, picker tab, and unit tests are in the tree. `AddressBookTest` passed. `lintDebug` still fails on the existing splash `NewApi` in `themes.xml`, which this version does not touch. The hand-test on an emulator was not walked in this session.

## Next

Walk the INDEX hand-test on one emulator, then implementation review. Do not commit unless asked.

## Paste-ready

Continue dev-docs/roadmap/0.14.0. The design gate has passed. Walk the INDEX hand-test, then implementation review. Do not commit.
