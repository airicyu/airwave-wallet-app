# Design review — 0.20.0 Airwave Wallet App

- Date: 2026-12-06 (Asia/Hong_Kong)
- Round: **initial**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`reasoning.md`](./reasoning.md); [`how.md`](./how.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md)
- Current-code sample: `AddressCard`, `AddressBookRules`, `TokenSendScreen`, `send.recipientPlaceholder` (0.13.0 / 0.14.0 behavior; this version is not implemented)
- **Verdict (round 2):** the design gate passes. No open HIGH. M1–M4 are written into INDEX, HOW, or reasoning. The proposal is feasible.
- **Round 1 verdict (kept):** open HIGH remained. Do not implement until H1 was written into the decided section. The proposal was already feasible.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH
#### H1 — A confirm tap can outlive a recipient edit — **closed (round 2)**
Typing clears the pill and disables Confirm while a lookup is in flight, and a response for a name that is no longer the field is discarded. Confirm's second resolve is explicitly outside that gap. Nothing says a field change cancels the tap that already started that second resolve. After the user replaces the recipient, that tap can still submit the address that was in the pill.

This is HIGH because Confirm is the send path: the chain recipient must be the address for the field text at submit time, and the decided stale-result rule does not cover this tap.

Write this into Decided (Submit), as one locked sentence:

A confirm-time resolve is bound to the trimmed field text at the moment of that tap. If the field changes before that response is applied, discard the response and do not submit. Submit only when the response is for that same field text and the address equals the pill. The form does not accept another Confirm until that resolve has applied or been discarded.

### MEDIUM
| ID | Status | Basis |
|----|--------|-------|
| M1 | closed (round 2) | HOW says a card with both `address` and `sns`, or with neither, makes `airwave.addressBook.v1` unreadable. INDEX only says a card has one of the two keys. An empty `sns` string next to `address` is unnamed. Lock the HOW rule in Decided (Book record), including empty `sns`: one bad card leaves the whole file unreadable and is not skipped. |
| M2 | closed (round 2) | The resolve timer and `lastLookupAt` are a new state object. HOW says "the caller" keeps them. It does not say which owner creates them, cancels them when the send form leaves, and does not write them into the address-book file. Lock that owner as the send form session (in memory only). |
| M3 | closed (round 2) | Acceptance 3 (one timer, 1000 ms gap, selected `rpc`) and acceptance 4 (stale address not shown) are not in the named unit tests. The hand test lists five field states and both card kinds, and does not include the confirm-time address mismatch. Name those checks: unit tests for the timer, the stale drop, and the confirm mismatch; the device hand test stays the five visible states plus pick. |
| M4 | closed (round 2) | `reasoning.md` says the proxy does not see keys. Each resolve and the confirm-time resolve send the selected cluster RPC URL to `sdk-proxy-v2.sns.id`. A custom RPC URL can embed a provider token. Lock one sentence: the full selected RPC URL is sent on purpose, or userinfo and query credentials are stripped before the query is set. |

### LOW
| ID | Status | Basis |
|----|--------|-------|
| L1 | closed (round 2) | `0.20.0-sns-names.html` marks one book glyph `aria-hidden`. INDEX already sets that glyph's content description to `addressCards.pick`. The HTML is a sketch; the INDEX sentence is the one to implement. |
| L2 | closed (round 2) | HOW's phrase "no use of `address` for send" is harder to implement than INDEX's "one of `address` or `sns`". M1 replaces it. |

## Acceptance cross-check
| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| 1. Paste a valid address. Pill is first 4 and last 4. No proxy. Confirm uses that address. | Yes. Hand test "address". | None |
| 2. `alice` or `alice.s` stays label plus `-`. No proxy. Confirm disabled. | Yes. Hand test "partial". | None |
| 3. Finished name resolves to a short pill; book mark only for a stored card; Confirm uses that address; a different confirm-time address updates the pill and does not send; unresolved stays `-`; an unresolved stored name shows the mark before `-`; 1000 edits leave one timer; next GET waits 1000 ms; `rpc` is the selected RPC. | The visible cases are testable on a device. The timer, the gap, and a changed confirm-time address are not in the hand test or the named unit tests. | M3. The confirm tap versus a later edit is H1. |
| 4. Change the field during a lookup. The stale address is not shown. | Yes, as a rule. No named test. | M3, and the owner of the in-flight call is M2. |
| 5. Pick, type, or paste a stored address or `.sns` name shows the mark; leaving that target removes it. | Yes. | None |
| 6. Both card kinds survive restart. An old address card loads. An sns card lists the name, has no copy control, and the file has no resolved address. | Yes. Hand test plus the named address-book read test. A mixed card's effect on the file is not locked in INDEX. | M1 |
| 7. The pill copies the full address. Content description is the full address. | Yes. | None |

## Current-code sample
Current send and the address book implement 0.13.0 and 0.14.0. That is not a design HIGH.

- `AddressCard` is `id`, `name`, `address` only. `AddressBookRules.add` rejects anything that is not a 32-byte Base58 public key. There is one file, `airwave.addressBook.v1`, and an unreadable file is `AddressBookFile.Unreadable`.
- `send.recipientPlaceholder` is still "Base58 address" / "Base58 地址" / "Base58 地址". `TokenSendScreen` has no resolved line, pill, or book mark.
- `BurnerKeys.short` already exists for the four-plus-four form.
- No amount path in this proposal uses `Double` or `Float`. Pending send bytes stay the 0.13.0 in-memory rule. The proxy is one GET and adds no Gradle package. Private Send, Mobile Wallet Adapter, and `.sol` stay out of scope.

The backlog file is an idea. It does not add private Send to this version.

## Fix tracker
| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | closed | INDEX Submit; HOW Track 2 |
| M1 | MEDIUM | closed | INDEX Book record; HOW Track 3 |
| M2 | MEDIUM | closed | INDEX Rate; HOW Track 1 |
| M3 | MEDIUM | closed | INDEX Hand test (named unit tests) |
| M4 | MEDIUM | closed | INDEX Proxy; reasoning Dependency (sent on purpose, not logged) |
| L1 | LOW | closed | reasoning Dependency (INDEX content description wins) |
| L2 | LOW | closed | HOW Track 3 (both / neither / empty `sns`) |

## Prior rounds
| Round | Date | Conclusion |
|-------|------|------------|
| 1 | 2026-12-06 | Open HIGH (H1). Gate did not pass. Proposal feasible. |
| 2 | 2026-12-06 | H1 and M1–M4 are in the contract. No new HIGH or MEDIUM. Gate passes. Proposal feasible. |

## Round 2

Reviewed the current decided sentences, acceptance, hand test, `reasoning.md`, `how.md`, `HANDOFF.md`, and `dev-docs/design-demos/0.20.0-sns-names.html`. Current send and address-book code still implement 0.13.0 and 0.14.0. That is not a design HIGH.

### Closed checks

- **H1.** INDEX Submit binds the confirm-time resolve to the trimmed field at the tap, discards that response if the field changes before it is applied, does not submit on that discard, and refuses another Confirm until the resolve has applied or been discarded. Submit still requires the same field text and the same address as the pill. HOW Track 2 says the same.
- **M1.** INDEX Book record and HOW Track 3: both keys, neither key, or an empty `sns` makes the whole `airwave.addressBook.v1` file unreadable. The bad card is not skipped.
- **M2.** INDEX Rate and HOW Track 1: the timer and `lastLookupAt` live only in the send-form session, in memory. Leaving the form cancels the timer and drops the in-flight result. They are not written to the address-book file or to preferences.
- **M3.** The hand test names unit tests for the timer (one timer after a burst, 1000 ms before the next fire, stale body dropped) and the confirm-time mismatch (a different address updates the pill and does not submit; a field change before the response applies does not submit).
- **M4.** INDEX Proxy and reasoning: the full selected RPC URL is sent as `rpc` on purpose. The app does not log that URL. The response body is not logged.
- **L1.** Reasoning says the sketch may hide one book glyph and that the INDEX content description (`addressCards.pick`) is what to implement. The HTML still marks one mark `aria-hidden` and leaves another unmarked. The contract already picks the INDEX sentence.
- **L2.** HOW no longer uses the old "no use of `address` for send" phrase. Track 3 matches the Book record rule.

### Architecture

Pending transfer bytes stay the 0.13.0 in-memory path. One address-book file. The proxy does not sign or submit. No new Gradle dependency. No `Double` or `Float` amounts. No Mobile Wallet Adapter. No hardcoded password.

### New findings

None. No new IDs.

### Verdict

**proceed.** No open HIGH. Agreed MEDIUMs are written. The proposal is feasible.
