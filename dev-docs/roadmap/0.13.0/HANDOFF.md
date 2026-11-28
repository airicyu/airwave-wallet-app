# HANDOFF — 0.13.0

Shipped 2026-11-28. Design gate passed on 2026-11-27. No open HIGH.

## Read order

1. `dev-docs/roadmap/0.13.0/INDEX.md`
2. `docs/reasoning.md`
3. `docs/how.md`

## Product

Token detail Send opens a form, builds one in-memory version-1 transfer, shows the tracing-ring wait, then signs and submits. It does not open an approval screen. Success returns to assets. Failure stays on the form. External signing stays on `MwaActivity`.

## Track order

A form and address picker. B build the unsigned transaction. C approve, submit, and confirm.

## Bans

Do not persist the pending transaction. Do not open `MwaActivity` for this send. Do not add a Gradle dependency. Do not store address-book contacts. Do not use `double` for amounts or fees.

## Done

Contract and design review only.

## Next

Implement Track A, then B, then C. Run the Gradle command in the INDEX.

## Paste-ready

Implement dev-docs/roadmap/0.13.0. Read INDEX.md, docs/reasoning.md, and docs/how.md. Follow Track A, then B, then C. Do not change MWA, and do not add an address book. Do not commit.
