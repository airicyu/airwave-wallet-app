# Airwave Wallet App

This repo is the Airwave wallet app. It is separate from the Chrome extension repo `airicyu/airwave-wallet`. Do not implement extension code here, and do not apply that repo's roadmap.

Work proceeds one named version at a time. Do not open the next version unless the user names it. Version status is the table in [`dev-docs/roadmap/README.md`](dev-docs/roadmap/README.md). [`version.md`](version.md) equals the latest `shipped` row. Feature ideas live in [`dev-docs/roadmap/backlog/INDEX.md`](dev-docs/roadmap/backlog/INDEX.md).

## Language

Reply to the user in Traditional Chinese written prose. Proper names, paths, APIs, and file names stay in English.

Write documents in English unless the user says otherwise, or a spec already requires another language. That includes `INDEX.md`, `reasoning.md`, `how.md`, `HANDOFF.md`, review reports, and other roadmap prose. Identifiers, paths, commands, JSON keys, and enums are English.

Shipped version docs through **0.4.0** stay as they were written. Do not rewrite them only to change language. Domain term names follow [`dev-docs/DOMAIN.md`](dev-docs/DOMAIN.md). New domain prose is English. See [`.agents/skills/version-delivery/SKILL.md`](.agents/skills/version-delivery/SKILL.md).

## What to read

Read only the version the user named.

| Situation | Read |
|-----------|------|
| Implementing a scheduled version | That version's `dev-docs/roadmap/X.Y.Z/INDEX.md` and its links. Then [`dev-docs/roadmap/GUIDELINES.md`](dev-docs/roadmap/GUIDELINES.md), [`dev-docs/roadmap/agent-workflow.md`](dev-docs/roadmap/agent-workflow.md), and [`dev-docs/code-design.md`](dev-docs/code-design.md). Screen behavior follows [`dev-docs/design-principles.md`](dev-docs/design-principles.md) unless that INDEX says otherwise |
| The user names a version or `/version-delivery` | [`.agents/skills/version-delivery/SKILL.md`](.agents/skills/version-delivery/SKILL.md) |
| Account, address, or vault wording | [`dev-docs/DOMAIN.md`](dev-docs/DOMAIN.md). If that INDEX overrides a term in plain sentences, the INDEX wins and DOMAIN is updated to match |

Priority is a version INDEX decision, then the GUIDELINES architecture bans, then [`dev-docs/code-design.md`](dev-docs/code-design.md) (security, then smallest design, then source layout), then [`dev-docs/design-principles.md`](dev-docs/design-principles.md) (screens only).

## Working habits

- Do not commit, push, create a git tag, or open a merge request unless the user asks. Shipping and committing do not include a push. Branch and version-cutting rules are in [GUIDELINES](dev-docs/roadmap/GUIDELINES.md) section 7.
- Architecture bans are in [GUIDELINES](dev-docs/roadmap/GUIDELINES.md) section 4. Product principles are in [`docs/product-principles.md`](docs/product-principles.md).
- After a user-visible screen change, follow [`.cursor/rules/android-ui-verify.mdc`](.cursor/rules/android-ui-verify.mdc). Lint or a compile is not that proof.
- Do not put real mnemonics, private keys, passwords, or production secrets in a roadmap file or a review report.
- Anything discussed in chat but not written into the roadmap or a contract file does not exist for the next agent. Decisions go into files.

## Where things live

| Path | Role |
|------|------|
| [`android/`](android/) | Native Android app |
| [`dev-docs/`](dev-docs/README.md) | Engineering contracts, roadmap, domain, local setup |
| [`docs/`](docs/README.md) | User-facing docs |
| [`dev-docs/design-demos/`](dev-docs/design-demos/README.md) | HTML phone sketches |
| [`changelog.md`](changelog.md), [`version.md`](version.md) | Ship log and current version |
| [`.agents/skills/version-delivery/`](.agents/skills/version-delivery/SKILL.md) | Deliver one roadmap version |
