# Oxyon Android design system · 0.7.0

The Hub takes its palette and wordmark from the company identity kit. The website’s matte surfaces and fine dividers, Wallet’s restrained gold accent and Blitz’s graphite panels inform the shared controls. The owner-supplied horizontal lockup introduces the company on Home. Preserve its aspect ratio and clear space. The launcher keeps the metallic symbol, with the kit’s existing flat geometry available to Android 13+ themed icons.

## Color and type

| Role | Light | Dark | Application |
| --- | --- | --- | --- |
| Canvas / ink | Chalk #F4F2EE / graphite #151719 | Graphite / chalk | Page and body text |
| Panel / secondary text | White / #535550 | Carbon #222528 / titanium #B6B5B1 | Surfaces, descriptions and source notes |
| Primary | Bronze #71532B | Champagne #D8B781 | Links, primary action and focus |
| Selected navigation | #EDE0CC / bronze | #483B2B / champagne | Current destination |
| Structural border / control outline | #D6D4CD / #797A73 | #454749 / #8D8E88 | Panel edges and outlined actions |
| Current observation | #305F45 | #A1CEB0 | Dot paired with the word Live |
| Warning / information | Bronze / secondary ink | Champagne / titanium | Stale or last-received dot and text, explanatory copy |
| Error | #9E3327 | #FFB4A9 | Material error role for actionable errors |

Use Android’s system sans serif. Page headings use 32 sp semibold, panel and product titles 20/26 sp semibold, body 16/24 sp, supporting descriptions 14/20 sp and captions 13/19 sp. Block heights use 28 sp medium tabular numbers and locale grouping. The observation timestamp and API examples use monospace. Headings carry Android heading semantics. Let text wrap and grow with the system font size.

## Components and behavior

- Use OxyonTheme at the root and the theme’s ColorScheme, Typography and Shapes throughout new modules. Panel provides a 16 dp radius, 1 dp structural border, 18 dp inset and 8 dp internal rhythm. Primary actions use filled Material buttons. ExternalAction uses an outlined 48 dp minimum target and a trailing external-link arrow. The arrow is decorative to accessibility services.
- Heading establishes page and section hierarchy. Supporting carries secondary copy. ProductTile renders the registry name, description and exact access wording, and adds Installed only after a package check. Category and maturity come from the reviewed registry. New categories use the same presentation automatically. Verify public store listings separately before enabling direct store handoffs.
- Keep page content within 640 dp, centered on wider displays. Screen insets are 20 dp horizontally and 24 dp vertically. The five-destination bottom bar stays outside scrolling content. Each item exposes one actionable accessibility name. At narrow widths or larger fonts it uses icons; each page identifies its destination. Back returns from details to the originating tab and scroll position.
- Use ObservationStatus for named network observations. Preserve the source, absolute UTC time and relative age. Freshness and failed refreshes have written labels. Keep the independent comparison next to the observed block. Show the archived Mainnet sample with its own date. A network without a sample has an explicit empty state. Pending reads use static text. A failed refresh with a previously received value retains its timestamp.
- Use native Material press feedback and selection transitions. Live numbers update in place. The app adds no decorative animation loop or haptic requirement. Dialogs, if needed by a future workflow, should inherit the app theme and standard Material dialog controls. The current screens require no custom dialog.
- Keep early access on the company form. Keep Oxyon and WinLEW’s identities separate. Link XYO education to its own sources and keep the independence disclosure with the links. Access labels describe the verified route available to that product.

The implementation lives in app/src/main/java/io/oxyon/hub/Design.kt and MainActivity.kt. The identity source is brand/Oxyon-Identity-Kit-v1. No font files or UI libraries were added.
## Shared section layout in 0.10.0

Use SectionTable for a collection of clickable rows and SectionPanel for a section of text, metrics or actions. Both put the heading inside the tinted band, with one enclosing border and a visible gap between groups. Each heading describes the content directly below it. For example, Network keeps the observation time with the block height and puts independent destinations in Verify this block. Community gives WinLEW and early access their own panels. Registry details keep access status and destinations together and put archived API output in a separately labeled section.
