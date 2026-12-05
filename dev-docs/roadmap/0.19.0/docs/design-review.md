# Design review — 0.19.0 Airwave Wallet App

- Date: 2026-12-05 (Asia/Hong_Kong)
- Round: **initial** (historical). Current round is **re-review 4** at the end of this file.
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`how.md`](how.md); [`reasoning.md`](reasoning.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4 and section 12
- Domain: [`../../../DOMAIN.md`](../../../DOMAIN.md). Combined wallet account and pending approval are adopted. Terms under "Not adopted" are not used.
- Previous: [0.18.0](../../0.18.0/INDEX.md) (shipped, activity list). No overlap with close-empty. Send budget and the in-wallet confirm path are [0.13.0](../../0.13.0/INDEX.md). Combined Home still shows one current-wallet address ([0.8.0](../../0.8.0/INDEX.md), [0.12.0](../../0.12.0/INDEX.md)); this INDEX adds a close-empty scan of signing members and does not replace those Home or Send rules.
- Idea only: [backlog/close-empty-token-accounts.md](../../backlog/close-empty-token-accounts.md). It does not override this INDEX.
- Phone frames: [`../../../design-demos/0.19.0-close-empty.html`](../../../design-demos/0.19.0-close-empty.html). Frames present: Home count, Home none, Pick, Confirm, Sending, Result.
- Current-code sample: `HoldingsFetch`, `WalletSend`, `SignTxMath`, `SendAurora`, `TokenDetailMint`, `AirwaveColors`
- **Verdict (round 1, historical):** open HIGH remains. The design gate does not pass. The proposal is feasible: both HIGHs close by locking the phone frame into Decided, without a new product intent. Do not use this line. The current verdict is in re-review 4.

## Findings (this round)

Closed = written into INDEX / HOW / HANDOFF. Open = the contract still diverges. Non-blocking = record only.

### HIGH

#### H1 — Wait ring does not match the phone frame — **open**

Decided Wait says the tracing ring is the send wait ring, and also puts `closeEmpty.confirming` and `closeEmpty.waiting` under the confirm title. The shipped send mark is `SendAurora`: a 112dp canvas with three tracing strokes (`#9945FF`, `#5B8CFF`, `#14F195`) and no title of its own (`SendAurora.kt`). The Sending frame draws one 112px circle, 3px stroke `#14F195`, then the two strings, under the confirm-title back bar. Those are different chrome. A control Decided ships that the frame does not draw is HIGH.

Lock this sentence in Decided Wait: the wait body is the Sending frame, not `SendAurora`. Under `HomeBackBar` titled `closeEmpty.confirmTitle`, center one 112dp ring with a 3dp stroke `#14F195`, then `closeEmpty.confirming`, then `closeEmpty.waiting`. Back does nothing. Do not draw the three-stroke send mark on this screen.

#### H2 — Combined pick groups are not in the phone frame — **open**

Decided Pick ships group headings for a combined account: member name, then that member address as first 4, ellipsis, last 4, then the account rows. The Pick frame draws select-all and flat account rows only. No frame draws a group heading. A single signing account having no headings matches that frame. The combined heading is a control this version ships that the frame does not draw.

Lock a combined Pick frame (or an extra block in the existing Pick frame) that draws one group heading, then the same checkbox, name, short token-account address, and rent row. Write that heading order into the Pick sentence so the frame and Decided match.

### MEDIUM

| ID | Status | Basis |
|----|--------|-------|
| M1 | **open** | Pick and Result frames both draw the back chevron. Decided says Back on Confirm returns to Pick and keeps checks, and Back on Wait does nothing. It does not say what Back on Pick or Back on Result does. Lock: Pick Back pops to Home Assets and keeps the in-memory checks; Result Back does nothing, and only `closeEmpty.done` pops to Home Assets. |
| M2 | **open** | Decided Stale shows `closeEmpty.stale` on Confirm and does not sign. The Confirm frame has no stale line, and Decided does not say whether that line replaces the hero or sits under it, or whether Confirm stays enabled for another attempt. Lock: one line under the hero, the fee card and groups stay, Confirm stays enabled, and a later tap runs the stale read again. No signature until that read passes. |
| M3 | **open** | Entry hides the glyph when the scan has not finished or every owner failed, and shows the dim glyph when the count is 0 and a signing address exists. "Full failure" and "partial failure" are not tied to those two glyphs. Lock: a full failure means every `getTokenAccountsByOwner` call for every signing address failed, and the glyph stays absent. Any other mix shows the accounts that were read, including the dim glyph when that set is empty. |
| M4 | **open** | A member address that is not a vault row with `canSign()`, and a watch member, are not the same sentence. Decided only skips watch members. Sign then says every selected transaction is signed with that owner's seed. An address with no seed has no defined abort. Lock: skip a member who is a watch account or who has no vault signing seed. If a selected owner's seed is missing at Confirm, abort with no signature and no submit, and show `closeEmpty.stale`. |
| M5 | **open** | Tracks 1 and 2 have no check that can fail before the next Track. Acceptance item 3 includes sign and submit, so Track 2's "Confirm does not submit" is not a gate. Add one hand check for Track 1 (glyph only, Pick does not open) and one for Track 2 (Pick and Confirm render, Confirm does not sign). Keep item 3 as the Track 3 check. |
| M6 | **open** | Decided says the glyph is the recycle path in the phone frame, copied to `ic_stroke_recycle`. The HTML draws the character ♻ and contains no path `d`. Name the web StrokeIcon path to copy. Do not invent a canvas glyph. |

### LOW

| ID | Status | Basis |
|----|--------|-------|
| L1 | **open** | "Integer division into 9 decimal places" can be read as nine padded fraction digits. The frames show trimmed amounts (`0.002039`, `0.000010`). Lock SOL text to `BaseUnits.formatBaseUnits(lamports, 9)` so trailing zeros are removed and `Double` / `Float` stay unused. `AirwaveColors` has no "success" token; positive amounts use `AirwaveColors.Ok` (`#4ECB8D`). |

## Acceptance cross-check

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| `./gradlew :app:testDebugUnitTest :app:lintDebug` from `android/` | Yes | None |
| Hand-test on one Android emulator; do not paste a key or an address | Yes | None |
| 1. Green recycle and count left of refresh; absent on Activity and on a watch account; dim glyph with no badge does not open Pick | Yes, after H1 is unrelated. Watch-absent is specified as no glyph, so a missing watch frame is not a second control | M3 for failure versus dim |
| 2. Select all; Next disabled when nothing is selected; dock transaction count matches confirm groups; two programs for one owner are not in one transaction | Yes for a single signing account. Combined groups are not drawable from the frames | H2 |
| 3. Rent before fees; fee rows are 5000 lamports per transaction plus the stored priority fee per transaction; Confirm signs and submits with no approval screen; one failure does not cancel the others; result shows the three counts; Done returns to Assets and a new scan drops the closed account | Yes, except the wait chrome | H1. M1 for which control returns home. M5 splits this away from Track 2 |
| 4. A stale account or a changed priority fee does not sign. Locking or killing the process drops the unsigned bytes | Yes as a procedure. The stale line is not placed | M2, M4 |
| Unit tests: same owner and program stay together until 1232 bytes; a second program starts a new transaction; two calls return the same groups; fee sum is signature plus priority with `BigInteger` | Yes | None |

## Current-code sample

Current code does not implement close-empty. That absence is not a design HIGH.

- `HoldingsFetch` omits zero balances and is a different read from this scan. Decided already says holdings are not the source list. No conflict.
- `WalletSend.buildSend` parses `defaultPriorityFeeLamports` as `BigInteger` and uses 0 when missing or negative, then simulates with `replaceRecentBlockhash` false and rewrites the limit with `SignTxMath.v1SendLimit`. That matches the fee and compute sentences. `WalletModel.signingSeed` is one seed for the active account. A combined row has no seed (`tokenDetailShowsSend` looks up the current-wallet address only). Decided signing "the seed of that owner" is new for this version and is not a second disk store. M4 is the missing abort, not a conflict with code that does not close accounts yet.
- `SendAurora` is the send wait ring. Using it on the close-empty wait screen would miss the Sending frame. That is H1.
- No hardcoded password and no plaintext key in this proposal. The list, checks, unsigned bytes, and result stay in the home session. Pending approvals are not written to disk. Results are not broadcast to a dApp. `MwaActivity` is out of the path. No new Gradle dependency. Lamports stay `BigInteger`.

## Fix tracker

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | open | |
| H2 | HIGH | open | |
| M1 | MEDIUM | open | |
| M2 | MEDIUM | open | |
| M3 | MEDIUM | open | |
| M4 | MEDIUM | open | |
| M5 | MEDIUM | open | |
| M6 | MEDIUM | open | |
| L1 | LOW | open | |

## Prior rounds

| Round | Date | Conclusion |
|-------|------|------------|
| (none) | | This is the first round. |

## Re-review 2

- Date: 2026-12-05 (Asia/Hong_Kong)
- Round: **re-review 2**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`how.md`](how.md); [`reasoning.md`](reasoning.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4 and section 12
- Domain: [`../../../DOMAIN.md`](../../../DOMAIN.md). This INDEX overrides the combined-account "not a signer" and "one current-wallet address on Home" sentences for the close-empty scan only. DOMAIN is not updated in this draft. That lag does not change the INDEX.
- Previous: [0.18.0](../../0.18.0/INDEX.md) shipped activity paging. No overlap. Send budget remains [0.13.0](../../0.13.0/INDEX.md).
- Idea only: [backlog/close-empty-token-accounts.md](../../backlog/close-empty-token-accounts.md). It does not override this INDEX.
- Phone frames: [`../../../design-demos/0.19.0-close-empty.html`](../../../design-demos/0.19.0-close-empty.html). Home count, Home none, Pick (one group heading), Confirm (stale line under the hero, Confirm enabled), Sending (one 112px `#14F195` ring, confirm title, two strings), Result.
- Current-code sample: `BaseUnits.formatBaseUnits`, `WalletSend.buildSend`, `SignTxMath.v1SendLimit`, `SendAurora`, `AirwaveColors.Ok`
- **Verdict:** no open HIGH. The design gate passes. The proposal is feasible. Fix M7 before implementation; it does not require a new product intent.

### Findings (re-review 2)

Closed only where the current INDEX or the phone frame contains the locked sentence. Prior titles are unchanged. IDs are not renumbered.

#### H1 — Wait ring does not match the phone frame — **closed**

INDEX Wait is the locked sentence: the wait body is the Sending phone frame, not `SendAurora`; `HomeBackBar` titled `closeEmpty.confirmTitle`; one 112dp ring, 3dp stroke `#14F195`; then `closeEmpty.confirming` and `closeEmpty.waiting`; Back does nothing; do not draw the three-stroke send mark. The Sending frame draws that ring, that title, and those two strings.

#### H2 — Combined pick groups are not in the phone frame — **closed**

INDEX Pick names one heading line before that member's rows: member name, middle dot, member address as first 4, ellipsis, last 4, and says that heading is the group line in the Pick phone frame. The Pick frame draws `Imported 3 · gLdH…CLCx` in that order, then the checkbox rows.

#### M1 — **closed**

INDEX Pick: Back pops to Home Assets and keeps the in-memory checks. INDEX Result: Back does nothing, and `closeEmpty.done` pops to Home Assets and refreshes holdings and the scan.

#### M2 — **closed**

INDEX Stale: one line of `closeEmpty.stale` under the hero; the fee card and groups stay; Confirm stays enabled; a later tap runs the stale read again; no signature until that read passes. The Confirm frame draws that line under the hero and leaves the Confirm button enabled.

#### M3 — **closed**

INDEX Entry: the glyph is absent when every `getTokenAccountsByOwner` call for every signing address failed; any other mix shows the accounts that were read, including the dim glyph when that set is empty.

#### M4 — **closed**

INDEX Pick: a member who is a watch account, or who has no vault signing seed, is not scanned. INDEX Submit: if a selected owner's seed is missing, abort with no signature and no submit and show `closeEmpty.stale`. INDEX Stale lists a missing owner seed in the same abort.

#### M5 — **closed**

Track 1 check: the green or dim glyph matches the entry sentence, and Pick does not open. Track 2 check: Pick and Confirm render as the frames, and Confirm does not sign. Track 3 check: acceptance item 3.

#### M6 — **closed**

INDEX Entry names `ic_stroke_recycle` as the six `path` `d` values from web `IconRecycle` (`StrokeIcon.tsx`), 24 viewport, stroke 1.8, round caps and joins. The Home frames draw six such paths, not a text glyph.

#### M7 — Live glyph never opens Pick — **open**

Entry says the dim glyph does not navigate. It never says the green glyph opens Pick. Track 1 says tapping does not open Pick. Tracks 2 and 3 render Pick and then sign, and neither says the glyph navigates. Acceptance item 1 does not include that tap. The product sentence says the user can select accounts from Home Assets, and the home stack has a pick destination, so the path is feasible, but the decided entry control has no open action.

Lock this sentence on Entry: when the count is greater than 0, tapping the green glyph opens Pick on the home stack. The dim glyph and the absent glyph do not navigate.

#### L1 — **closed**

INDEX Fees: SOL text is `BaseUnits.formatBaseUnits(lamports, 9)`. The hero uses `AirwaveColors.Ok` (`#4ECB8D`). `formatBaseUnits` builds the string from `BigInteger` and strips trailing zeros. It does not use `Double` or `Float`.

#### L2 — Pick frame is not one legal select-all state — **open**

The Pick frame fills the select-all box while the MEW row is empty, and the dock reads 11 selected over two drawn rows. INDEX Pick already says select-all is checked only when every listed row is checked. Implement that sentence. The frame is a cropped sketch, not a second rule.

#### L3 — Stale copy points only at going back — **open**

`closeEmpty.stale` says to go back and choose again. INDEX Stale also keeps Confirm enabled and retries the read on a later tap. Both actions are specified. The string does not mention the retry.

### Acceptance cross-check (re-review 2)

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| `./gradlew :app:testDebugUnitTest :app:lintDebug` from `android/` | Yes | None |
| Hand-test on one Android emulator; do not paste a key or an address | Yes | None |
| 1. Green recycle and count left of refresh; absent on Activity and on a watch account; dim glyph with no badge does not open Pick | Yes | M7: the green tap that opens Pick is not in this item |
| 2. Select all; Next disabled when nothing is selected; dock transaction count matches confirm groups; two programs for one owner are not in one transaction | Yes | L2 is the frame's example state, not this check |
| 3. Rent before fees; fee rows are 5000 lamports per transaction plus the stored priority fee per transaction; Confirm signs and submits with no approval screen; one failure does not cancel the others; result shows the three counts; Done returns to Assets and a new scan drops the closed account | Yes | None. Wait chrome matches the Sending frame |
| 4. A stale account or a changed priority fee does not sign. Locking or killing the process drops the unsigned bytes | Yes | None |
| Unit tests: same owner and program stay together until 1232 bytes; a second program starts a new transaction; two calls return the same groups; fee sum is signature plus priority with `BigInteger` | Yes | None |

### Current-code sample (re-review 2)

Current code does not implement close-empty. That absence is not a design HIGH.

- `BaseUnits.formatBaseUnits` divides a `BigInteger` by a digit scale and trims trailing zeros. `10000` lamports at 9 decimals renders `0.00001`. The Confirm frame still paints `0.000010` on the signature and priority rows. INDEX Fees names the function, so the function wins. The extra trailing zero is L2-adjacent sketch noise, not a second formatter.
- `WalletSend.buildSend` uses `BigInteger` for `defaultPriorityFeeLamports`, treats missing or negative as 0, and calls `SignTxMath.v1SendLimit`. `CU_LIMIT_MAX` is `1400000`. That matches Compute and Fees.
- `SendAurora` remains the three-stroke send mark. Wait now forbids it. No conflict.
- `AirwaveColors.Ok` is `#4ECB8D`. No hardcoded password. The list, checks, unsigned bytes, and result stay in the home session and are not a second durable store. Pending approvals are not written to disk. Results are not broadcast to a dApp. `MwaActivity` is not the path. No new Gradle dependency.

### Architecture

No ban is overridden or broken. In-memory home session, one durable store left untouched, no hardcoded password, `BigInteger` lamports, submit results stay on this wave, and Mobile Wallet Adapter is not the main path.

### Fix tracker (current)

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | closed | INDEX Wait; Sending frame |
| H2 | HIGH | closed | INDEX Pick; Pick frame group line |
| M1 | MEDIUM | closed | INDEX Pick; INDEX Result |
| M2 | MEDIUM | closed | INDEX Stale; Confirm frame |
| M3 | MEDIUM | closed | INDEX Entry |
| M4 | MEDIUM | closed | INDEX Pick; INDEX Submit; INDEX Stale |
| M5 | MEDIUM | closed | INDEX Tracks 1–3 |
| M6 | MEDIUM | closed | INDEX Entry `IconRecycle` |
| M7 | MEDIUM | open | |
| L1 | LOW | closed | INDEX Fees |
| L2 | LOW | open | |
| L3 | LOW | open | |

### Prior rounds (updated)

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-12-05 | Open H1 and H2. Gate did not pass. Proposal feasible. |
| re-review 2 | 2026-12-05 | H1–H2 and M1–M6 and L1 are in the INDEX or the phone frame. No open HIGH. Gate passes. M7 should be fixed. Proposal is feasible. |
| re-review 3 | 2026-12-05 | M7's locked tap sentence is in INDEX Entry. No open HIGH. Gate passes. M8 should be fixed. Proposal is feasible. |

## Re-review 3

- Date: 2026-12-05 (Asia/Hong_Kong)
- Round: **re-review 3**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`how.md`](how.md); [`reasoning.md`](reasoning.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4 and section 12
- Domain: [`../../../DOMAIN.md`](../../../DOMAIN.md). This INDEX overrides the combined-account "not a signer" and "one current-wallet address on Home" sentences for the close-empty scan only. DOMAIN is not updated in this draft. That lag does not change the INDEX.
- Previous: [0.18.0](../../0.18.0/INDEX.md) shipped activity paging. No overlap. Send budget remains [0.13.0](../../0.13.0/INDEX.md).
- Idea only: [backlog/close-empty-token-accounts.md](../../backlog/close-empty-token-accounts.md). It does not override this INDEX.
- Phone frames: [`../../../design-demos/0.19.0-close-empty.html`](../../../design-demos/0.19.0-close-empty.html). Home count (live green recycle, badge 12, left of refresh), Home none (dim glyph, no badge), Pick, Confirm, Sending, Result. The frames are static sketches; they do not encode a tap target.
- Current-code sample: unchanged from re-review 2 (`BaseUnits.formatBaseUnits`, `WalletSend.buildSend`, `SignTxMath.v1SendLimit`, `SendAurora`, `AirwaveColors.Ok`)
- **Verdict:** no open HIGH. The design gate passes. The proposal is feasible. Fix M8 before implementation; it does not require a new product intent.

### Findings (re-review 3)

Closed only where the current INDEX or the phone frame contains the locked sentence. Prior titles are unchanged. IDs are not renumbered.

#### H1 — Wait ring does not match the phone frame — **closed**

Still closed. INDEX Wait matches the Sending frame.

#### H2 — Combined pick groups are not in the phone frame — **closed**

Still closed. INDEX Pick and the Pick frame both use member name, middle dot, then first 4, ellipsis, last 4.

#### M1 — **closed**

Still closed. INDEX Pick and INDEX Result.

#### M2 — **closed**

Still closed. INDEX Stale and the Confirm frame.

#### M3 — **closed**

Still closed. INDEX Entry.

#### M4 — **closed**

Still closed. INDEX Pick, INDEX Submit, and INDEX Stale.

#### M5 — **closed**

The three track checks from re-review 2 are still present. Track 1's check now conflicts with Entry. That conflict is M8, not a reopening of M5.

#### M6 — **closed**

Still closed. INDEX Entry names the six `IconRecycle` paths. The Home frames draw six `path` elements.

#### M7 — Live glyph never opens Pick — **closed**

INDEX Entry: when the count is greater than 0 the tint is `#3DDC84`, a badge shows the count, and a tap opens Pick. The dim glyph and the absent glyph do not navigate. That is the locked sentence. The Home count frame draws the live green glyph and badge; the Home none frame draws the dim glyph with no badge.

#### M8 — Track 1 forbids the green tap Entry requires — **open**

Entry says a tap on the live glyph opens Pick. Track 1 says tapping the control does not open Pick, and its check says the green or dim glyph matches the entry sentence and Pick does not open. Acceptance item 1 still checks only that the dim glyph does not open Pick. A Track 1 build that follows Entry fails its own check, and the hand-test never taps the green glyph.

Lock Track 1 to the glyph states only: green with a badge, dim with no badge, or absent, and no navigation in that track. Lock the Track 2 check: tapping the green glyph opens Pick; the dim glyph and the absent glyph do not. Add that green tap to acceptance item 1.

#### L1 — **closed**

Still closed. INDEX Fees.

#### L2 — Pick frame is not one legal select-all state — **open**

Unchanged. The Pick frame still fills select-all while the MEW box is empty, and the dock reads 11 selected. INDEX Pick already states the rule. The frame stays a cropped sketch.

#### L3 — Stale copy points only at going back — **open**

Unchanged. `closeEmpty.stale` still says to go back and choose again. INDEX Stale still keeps Confirm enabled for a later read.

### Acceptance cross-check (re-review 3)

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| `./gradlew :app:testDebugUnitTest :app:lintDebug` from `android/` | Yes | None |
| Hand-test on one Android emulator; do not paste a key or an address | Yes | None |
| 1. Green recycle and count left of refresh; absent on Activity and on a watch account; dim glyph with no badge does not open Pick | Yes | M8: the green tap that opens Pick is still absent from this item |
| 2. Select all; Next disabled when nothing is selected; dock transaction count matches confirm groups; two programs for one owner are not in one transaction | Yes | L2 is the frame's example state, not this check |
| 3. Rent before fees; fee rows are 5000 lamports per transaction plus the stored priority fee per transaction; Confirm signs and submits with no approval screen; one failure does not cancel the others; result shows the three counts; Done returns to Assets and a new scan drops the closed account | Yes | None |
| 4. A stale account or a changed priority fee does not sign. Locking or killing the process drops the unsigned bytes | Yes | None |
| Unit tests: same owner and program stay together until 1232 bytes; a second program starts a new transaction; two calls return the same groups; fee sum is signature plus priority with `BigInteger` | Yes | None |

### Current-code sample (re-review 3)

Current code does not implement close-empty. That absence is not a design HIGH. No new conflict with `BaseUnits`, `WalletSend`, `SignTxMath`, `SendAurora`, or `AirwaveColors.Ok`. No hardcoded password. The list, checks, unsigned bytes, and result stay in the home session. Pending approvals are not written to disk. Results are not broadcast to a dApp. `MwaActivity` is not the path. Lamports stay `BigInteger`. No new Gradle dependency.

### Architecture

No ban is overridden or broken. In-memory home session, one durable store left untouched, no hardcoded password, `BigInteger` lamports, submit results stay on this wave, and Mobile Wallet Adapter is not the main path.

### Fix tracker (current)

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | closed | INDEX Wait; Sending frame |
| H2 | HIGH | closed | INDEX Pick; Pick frame group line |
| M1 | MEDIUM | closed | INDEX Pick; INDEX Result |
| M2 | MEDIUM | closed | INDEX Stale; Confirm frame |
| M3 | MEDIUM | closed | INDEX Entry |
| M4 | MEDIUM | closed | INDEX Pick; INDEX Submit; INDEX Stale |
| M5 | MEDIUM | closed | INDEX Tracks 1–3 |
| M6 | MEDIUM | closed | INDEX Entry `IconRecycle` |
| M7 | MEDIUM | closed | INDEX Entry |
| M8 | MEDIUM | open | |
| L1 | LOW | closed | INDEX Fees |
| L2 | LOW | open | |
| L3 | LOW | open | |

### Prior rounds (updated)

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-12-05 | Open H1 and H2. Gate did not pass. Proposal feasible. |
| re-review 2 | 2026-12-05 | H1–H2 and M1–M6 and L1 are in the INDEX or the phone frame. No open HIGH. Gate passes. M7 should be fixed. Proposal is feasible. |
| re-review 3 | 2026-12-05 | M7 is in INDEX Entry. No open HIGH. Gate passes. M8 should be fixed. Proposal is feasible. |

## Re-review 4

- Date: 2026-12-05 (Asia/Hong_Kong)
- Round: **re-review 4**
- Role: design review (does not edit INDEX / HOW / reasoning / HANDOFF / code; this file is not the contract)
- Baseline: decided sentences and acceptance in [`../INDEX.md`](../INDEX.md); [`how.md`](how.md); [`reasoning.md`](reasoning.md); [`../HANDOFF.md`](../HANDOFF.md)
- Architecture bans: [`../../GUIDELINES.md`](../../GUIDELINES.md) section 4 and section 12
- Domain: [`../../../DOMAIN.md`](../../../DOMAIN.md). This INDEX overrides the combined-account "not a signer" and "one current-wallet address on Home" sentences for the close-empty scan only. DOMAIN is not updated in this draft. That lag does not change the INDEX.
- Previous: [0.18.0](../../0.18.0/INDEX.md) shipped activity paging. No overlap. Send budget remains [0.13.0](../../0.13.0/INDEX.md).
- Idea only: [backlog/close-empty-token-accounts.md](../../backlog/close-empty-token-accounts.md). It does not override this INDEX.
- Phone frames: [`../../../design-demos/0.19.0-close-empty.html`](../../../design-demos/0.19.0-close-empty.html). Unchanged from re-review 3. The frames are static sketches and do not encode a tap target.
- Current-code sample: unchanged from re-review 2 (`BaseUnits.formatBaseUnits`, `WalletSend.buildSend`, `SignTxMath.v1SendLimit`, `SendAurora`, `AirwaveColors.Ok`)
- **Verdict:** no open HIGH. The design gate passes. The proposal is feasible. No open MEDIUM. L2, L3, and L4 do not block the main path or acceptance.

### Findings (re-review 4)

Closed only where the current INDEX contains the locked sentence. Prior titles are unchanged. IDs are not renumbered.

#### H1 — Wait ring does not match the phone frame — **closed**

Still closed. INDEX Wait matches the Sending frame.

#### H2 — Combined pick groups are not in the phone frame — **closed**

Still closed. INDEX Pick names the group line.

#### M1 — **closed**

Still closed. INDEX Pick and INDEX Result.

#### M2 — **closed**

Still closed. INDEX Stale.

#### M3 — **closed**

Still closed. INDEX Entry.

#### M4 — **closed**

Still closed. INDEX Pick, INDEX Submit, and INDEX Stale.

#### M5 — **closed**

Still closed. Tracks 1–3 each have a check. Track 1 no longer treats "Pick does not open" as the product rule. That split is M8, now closed.

#### M6 — **closed**

Still closed. INDEX Entry names the six `IconRecycle` paths.

#### M7 — Live glyph never opens Pick — **closed**

Still closed. INDEX Entry: when the count is greater than 0, a tap opens Pick. The dim glyph and the absent glyph do not navigate.

#### M8 — Track 1 forbids the green tap Entry requires — **closed**

The conflict is gone. INDEX Track 1 leaves the live tap unwired and checks that Pick does not open yet. INDEX Track 2 says a tap on the live glyph opens Pick, the dim glyph does not, and the check includes that the live glyph opens Pick. Acceptance item 1 says tapping the green glyph opens Pick, and tapping the dim glyph does not. Entry remains the product rule. Track 1 is an unwired slice, not a ban on that tap.

#### L1 — **closed**

Still closed. INDEX Fees.

#### L2 — Pick frame is not one legal select-all state — **open**

Unchanged. The Pick frame still fills select-all while the MEW box is empty. INDEX Pick already states the rule. The frame stays a cropped sketch.

#### L3 — Stale copy points only at going back — **open**

Unchanged. `closeEmpty.stale` still says to go back and choose again. INDEX Stale still keeps Confirm enabled for a later read.

#### L4 — Track 1 check still cites the whole entry sentence — **open**

Track 1's check says the glyph matches the entry sentence and that Pick does not open yet. The entry sentence also contains the tap that Track 2 wires. The same Track 1 paragraph says the live tap is not wired, and acceptance item 1 tests that tap, so the main path is specified. The leftover phrase is wording only.

### Acceptance cross-check (re-review 4)

| Acceptance sentence | Testable at design level | Gap |
|---------------------|--------------------------|-----|
| `./gradlew :app:testDebugUnitTest :app:lintDebug` from `android/` | Yes | None |
| Hand-test on one Android emulator; do not paste a key or an address | Yes | None |
| 1. Green recycle and count left of refresh; tapping it opens Pick; absent on Activity and on a watch account; dim glyph with no badge does not open Pick | Yes | None. M8 closed |
| 2. Select all; Next disabled when nothing is selected; dock transaction count matches confirm groups; two programs for one owner are not in one transaction | Yes | L2 is the frame's example state, not this check |
| 3. Rent before fees; fee rows are 5000 lamports per transaction plus the stored priority fee per transaction; Confirm signs and submits with no approval screen; one failure does not cancel the others; result shows the three counts; Done returns to Assets and a new scan drops the closed account | Yes | None |
| 4. A stale account or a changed priority fee does not sign. Locking or killing the process drops the unsigned bytes | Yes | None |
| Unit tests: same owner and program stay together until 1232 bytes; a second program starts a new transaction; two calls return the same groups; fee sum is signature plus priority with `BigInteger` | Yes | None |

### Current-code sample (re-review 4)

Current code does not implement close-empty. That absence is not a design HIGH. No new conflict with `BaseUnits`, `WalletSend`, `SignTxMath`, `SendAurora`, or `AirwaveColors.Ok`. No hardcoded password. The list, checks, unsigned bytes, and result stay in the home session. Pending approvals are not written to disk. Results are not broadcast to a dApp. `MwaActivity` is not the path. Lamports stay `BigInteger`. No new Gradle dependency.

### Architecture

No ban is overridden or broken. In-memory home session, one durable store left untouched, no hardcoded password, `BigInteger` lamports, submit results stay on this wave, and Mobile Wallet Adapter is not the main path.

### Fix tracker (current)

| ID | Grade | Status | Where it closed |
|----|-------|--------|-----------------|
| H1 | HIGH | closed | INDEX Wait; Sending frame |
| H2 | HIGH | closed | INDEX Pick; Pick frame group line |
| M1 | MEDIUM | closed | INDEX Pick; INDEX Result |
| M2 | MEDIUM | closed | INDEX Stale; Confirm frame |
| M3 | MEDIUM | closed | INDEX Entry |
| M4 | MEDIUM | closed | INDEX Pick; INDEX Submit; INDEX Stale |
| M5 | MEDIUM | closed | INDEX Tracks 1–3 |
| M6 | MEDIUM | closed | INDEX Entry `IconRecycle` |
| M7 | MEDIUM | closed | INDEX Entry |
| M8 | MEDIUM | closed | INDEX Track 1; INDEX Track 2; acceptance item 1 |
| L1 | LOW | closed | INDEX Fees |
| L2 | LOW | open | |
| L3 | LOW | open | |
| L4 | LOW | open | |

### Prior rounds (updated)

| Round | Date | Conclusion |
|-------|------|------------|
| initial | 2026-12-05 | Open H1 and H2. Gate did not pass. Proposal feasible. |
| re-review 2 | 2026-12-05 | H1–H2 and M1–M6 and L1 are in the INDEX or the phone frame. No open HIGH. Gate passes. M7 should be fixed. Proposal is feasible. |
| re-review 3 | 2026-12-05 | M7 is in INDEX Entry. No open HIGH. Gate passes. M8 should be fixed. Proposal is feasible. |
| re-review 4 | 2026-12-05 | M8 is closed: Track 1 leaves the live tap unwired, Track 2 opens Pick, acceptance item 1 includes that tap. No open HIGH. No open MEDIUM. Gate passes. Proposal is feasible. |
