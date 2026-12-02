# Design principles

Screen rules for the Android wallet. A version INDEX overrides this file when it says so.

The Chrome extension popup is not the phone layout. That repo supplies information architecture, copy, and SVG path values. This file and the phone frame supply the Android screen.

## Visual contract

For a version that links an HTML file under [`design-demos/`](design-demos/README.md):

- The phone frame in that file is the Android visual contract for layout, menu chrome, tabs, Back, and theme tokens.
- Copy that frame into the INDEX. The rule is in [roadmap/GUIDELINES.md](roadmap/GUIDELINES.md) under Screen spec. A link to the HTML is not a spec.
- Change the demo before, or in the same Track as, the Compose change when mobile chrome or spacing changes. The workflow is in [`design-demos/README.md`](design-demos/README.md).
- Only content inside the phone frame is shipped copy and controls. Notes beside the mockup are not user-visible text.
- Do not put instructional, designer, or implementation notes inside the phone mock. Agents treat that text as on-screen requirements. Put those notes in the Designer notes column or in `REVIEW-vs-web.md`.

## Back navigation

Every secondary surface has an obvious way to go back. A secondary surface is any full-screen or modal layer that is not the Home hub (Assets and Activity with bottom tabs).

| Surface | Back control | Behavior |
|---------|--------------|----------|
| Home | None required | The menu opens from the top bar. Tabs stay on Home. |
| Hamburger menu (modal sheet) | Back, top-leading | Dismisses the menu and returns to the surface under it. |
| Pushed subpages (Network, Settings hub, settings children, empty menu placeholders) | Back, top-leading | Pops one level on the in-app stack. |
| MWA approval | Reject and Lock | This is not a settings back stack. Use approve and reject. |

- Put Back at the top-leading corner. The touch target is at least 44 by 44 dp. Use a chevron. The accessible name is the localized Back string.
- Show in-app Back on secondary surfaces. The system gesture is not the only control.
- Opening the hamburger from a subpage is allowed. Back on the menu sheet closes only the menu.

## System bars

App UI does not draw under the status bar. The clock, notification icons, and status icons stay in a system row. No wallet control, title, or account chip overlaps that row.

Apply the status-bar inset once at each activity root (`MainActivity` and `MwaActivity`). Do not pad each screen separately. Do not set `windowOptOutEdgeToEdgeEnforcement`. Android 16 and later ignore it, and a theme that still names it fails to inflate on those versions.

The same root inset keeps menu sheets and subpage top bars below the status bar.

## Token trust shield

- The Jupiter verified green shield is the leftmost mark, before the token icon.
- Do not place the shield next to the token name. A scam token can put a shield emoji in the symbol or the name.

## Android icons

Copy Chrome glyphs from extension `wallet/src/popup/components/StrokeIcon.tsx`, or from `TokenTrust` in `HomeTokenList.tsx`, into `android/app/src/main/res/drawable/` as vector XML with the same SVG `d` values. Do not draw those glyphs with a Compose `Canvas`. Do not substitute `Icons.Default.*` when a StrokeIcon exists. Do not export PNG for those glyphs.

- One-color strokes (`stroke="currentColor"`) use `android:strokeColor="#FFFFFFFF"`. Compose `Icon` `tint` supplies the theme color.
- Two-color `TokenTrust` is `ic_token_trust_verified.xml`. Shield fill is `AirwaveColors.Ok` (`#4ECB8D`). Check stroke is `#0F1419`. Draw with `tint = Color.Unspecified`.
- Token logos stay HTTPS bitmaps from Jupiter or the token list. They are not drawables and not letter circles.

When a version adds a glyph that StrokeIcon already draws, copy that path into this drawable folder and use `painterResource`. Menu chrome may stay on Material icons until a version that touches that bar copies the matching StrokeIcon.
