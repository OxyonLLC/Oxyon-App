# Oxyon Android · Internal visual review

**Build** 0.7.0 (7), io.oxyon.hub, Android debug signature. Local engineering artifact. The recoverable starting point is 0.6.0 at Git commit 57620c9. The pre-edit source archive is stored at .local/baselines/hub-0.6.0-57620c9.zip. The starting APK’s SHA-256 is 8cd177170ead58395c828c4061a655455cda61e10ccbff618b841675ef7ebdae.

[Open the paired screenshot gallery](gallery.html) · [Design-system specification](design-system.md) · [External destination results](destinations.txt)

## Original assessment and implementation

| Area | What the baseline showed | What changed |
| --- | --- | --- |
| Home | The metallic square and separate Oxyon heading used two introductions. The most prominent action took a newcomer into an API example. | The supplied horizontal lockup and company explanation share one graphite panel. Browse the ecosystem is the primary action. The Mainnet observation and API example remain on Home. |
| Explore | Thin product outlines and closely stacked name, summary and status gave each field similar emphasis. Returning from a detail reset the list position. | One registry-driven tile styles the title, description, access text and installed status consistently. The whole tile opens details. Back restores the category and scroll position. |
| Product and API detail | Products had a category but little grouping. Requests, response samples and coverage read like surrounding prose. A Play button could silently do nothing because the URL opener refused the destination. | The access terms sit with the product description. The example request and timestamped response have a dedicated panel. The confirmed Wallet listing has a narrowly scoped handoff. Blitz retains its Beta label and verified product page. |
| Network | Verification links followed the producer ranking. The live view showed relative age only. A partial network failure could hide one network or leave a previously received value labelled Live. | Every network gets a named result. The latest received head keeps its UTC source time, age and independent check. An old or failed read has an explicit state. The ranked list follows the check. Hourly aggregates are attributed to Oxyon. The XL1 guide and all six educational destinations remain accessible. |
| Community | Two actions were adjacent, with one trailing explanation. | WinLEW and early access each explain their own purpose above the destination. Signup choices remain on oxyon.io/form/. |
| Settings | A single chip row depended on horizontal space. A broad privacy statement implied more about network traffic than the Hub could establish. | Full-width radio rows wrap and expose selection semantics. Privacy explains the on-device preference, public reads and external handoffs. Company information is accessible from the same panel. |
| Navigation and launch | Only the selected icon had a visible label. The baseline launch theme used a light window in both system modes. | Full labels appear where they fit, and every tab exposes its name. Wide screens have a centered reading column. The launch window follows the system palette. Android 13+ has a monochrome adaptive layer from the identity kit. |

## Accessibility and responsive review

- Five primary screens exercised at 320 × 640 dp, 200% font scale and disabled animator duration. Text wraps, headings and radio rows grow, and each tab remains reachable. At this size long pages require scrolling. Screen captures are in [accessibility](accessibility/).
- Large-layout capture used a 1600 × 2560 px override at 320 dpi, rotated to landscape. Explore used its centered column. A product detail returned to Explore and then Home through Android Back.
- Dark selection survived a process restart. System, Light and Dark retain the same layout and content hierarchy. The system bars follow the in-app palette after the activity starts. The system controls the initial splash before a saved in-app override can take effect.
- Body, heading, status and action labels scale with Android text settings. Radio rows and external actions have 48 dp minimum targets. Each tab has an actionable accessibility name. The initial connected suite caught a missing name on Network; the corrected suite passed.
- Calculated foreground contrast is 16.07:1 for graphite/chalk, 6.75:1 for light secondary text on chalk, 7.51:1 for dark secondary text on carbon, 6.31:1 for bronze on chalk and 8.08:1 for champagne on carbon. Observation labels remain meaningful without color.
- No keyboard entry is part of these screens. Text entry, signup eligibility and consent belong to the external site. A traversal with a person listening to TalkBack, switch access, physical-device startup and OEM launcher masks remain open.

## Verification

| Executed check | Result |
| --- | --- |
| Gradle assembleDebug and testDebugUnitTest | APK assembled; 7 unit tests passed. |
| Gradle connectedDebugAndroidTest | 5 passed, 0 failed or skipped, on Pixel_10_Pro_XL API 37. Includes catalog and participation handoff intents, Home to API and Explore journeys, trusted destinations, head decoding, stale and failed refresh presentation. |
| Gradle lintDebug | Completed with 0 errors and 12 warnings. Warnings cover dependency/target versions, backup guidance, KTX suggestions, and launcher resource qualifiers. Lint flags the base adaptive icon; the packaged API 33 variant supplies the monochrome layer. |
| node tools/catalog.mjs | 12 public feed entries, one installed-only bundle entry and the origin/main Mainnet fixture matched. |
| Standalone Kotlin HubCatalogCheck | Compiled against the current Catalog.kt and ran with the real JVM JSON library. Offline sample network, height, timestamp, excerpt and destination checks passed. |
| Destination checks | Read-only HTTP checks returned 200 for 30 of 31 unique URLs, including both live heads, Oxyon block and producer pages, independent explorer URLs, guides, Wallet listing and early-access form. Public Blitz Play listing returned 404. See the URL-by-URL record. |
| APK identity | Android build-tools 36 apksigner verified the debug signature (v2). aapt reported io.oxyon.hub, version 7 / 0.7.0, min SDK 26, target SDK 36 and a debuggable application. |
| Screen evidence | 23 before/after pairs include the five areas, catalog details, the API example and online/offline network views. Seven more images show compact, large and dark configurations. |

HTTP success establishes reachability at the time of the request. It does not establish enrollment eligibility, prove the chain, or independently validate Oxyon’s hourly aggregates. The handoff test captures the Android intents before a provider app takes over. Wallet and Companion were already installed on this emulator. The Wallet store fallback was verified by URL; its on-device absent-wallet branch was not exercised in the installed configuration.

## Startup and resource comparison

Same API 37 emulator, light theme, default text size and airplane mode. Four alternating install blocks (0.6, 0.7, 0.6, 0.7) each began with one untimed launch. Each measured sample used Android force-stop followed by am start -W. Memory was sampled three seconds after the activity launch completed. Six samples per version.

| Median unless specified | 0.6.0 | 0.7.0 |
| --- | ---: | ---: |
| Cold activity launch | 3,800 ms | 4,176 ms |
| Observed launch range | 3,618 to 4,730 ms | 3,760 to 4,461 ms |
| Process proportional memory | 67.2 MiB | 66.8 MiB |
| Resident memory | 181.5 MiB | 181.2 MiB |
| Packaged APK, bytes | 9,347,861 | 9,790,240 |

The median launch for the final debug build took 376 ms longer (9.9%). The sample ranges overlap. This comparison covers offline startup and short-term process memory. Battery consumption, frame timing and startup on physical hardware remain unmeasured. [Individual benchmark samples](benchmark.txt)

## Distribution and remaining work

The debug APK is under releases/oxyon-hub-android/debug-0.7.0-20261128/ in this checkout, alongside SHA256SUMS. The product registry and service contracts were preserved. The owner can use this build for internal testing; public Hub distribution remains a separate release decision.

Prioritize a small physical phone with TalkBack for the next usability review. Check whether a first-time visitor can find the early-access form and compare a block with XYO’s explorer without prompting. Recheck the public Blitz listing before exposing a direct Play action.

### Network recovery and browser return

On the API 37 emulator, disconnecting the network after a successful Mainnet read kept the observation and changed its label to Last received. Restoring connectivity returned the next successful observation to Live. The independent block button opened Chrome's first-run screen and Android Back returned to Home. A fresh Mainnet observation also rendered with the emulator configured for 1,800–2,000 ms latency. The transient loading screen was not captured in that run. [Runtime check record](conditions/checks.txt) · [Failed-refresh screenshot](conditions/failed-refresh.png)
