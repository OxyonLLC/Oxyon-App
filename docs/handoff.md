# Android foundation handoff

## Implemented locally

One native Compose activity, five primary areas, a shared catalog detail view and an offline Home-to-API journey. The catalog displays enabled entries dynamically. Navigation remembers the selected area and detail across activity recreation. System Back returns from a detail to its originating area. Settings stores theme choice in private SharedPreferences.

The app has no internet permission. A browser handles explicit external actions. The sample observation and excerpt share a single bundled source. The numeric block height and UTC date come from the fixture. There is no live refresh.

## Reuse and decisions

Paths below are relative to the Oxyon parent directory.

| Input | Use |
|---|---|
| Oxyon-WEBSITE/oxyon-io-site/src/data/ecosystem.json | Existing IDs, names, summaries and company paths for four public products. Mobile CTA and display metadata are in tools/catalog.mjs. |
| Oxyon-WEBSITE/oxyon-io-site/worker/v1.mjs | Basis for the additional public head API detail. The Hub lists no pricing or guaranteed quotas. |
| Oxyon-WEBSITE/oxyon-io-site/tests/fixtures/api-v1/head.json | Archived observation and source of the example response fields. |
| Oxyon-WEBSITE/oxyon-io-site/src/static/assets/logo-mark.png | Bundled company mark. |
| Pulse-Blitz(name-pending)/gradle/wrapper and app/build.gradle.kts | Wrapper and native build precedent. Hub has its own app ID and build configuration. |

The Forge is planned. Its presentations establish a possible future for independent builders. The first release has no Forge listing. Paid developer API access is a future offering. Service ownership, entitlement, pricing and checkout are undecided. Android foundation decisions include minSdk 26, target 36, working ID io.oxyon.hub and no notifications or authentication.

## Verification

Executed **node tools/catalog.mjs --write** followed by **node tools/catalog.mjs**. Five entries and the Mainnet fixture matched. The source fixture is packaged verbatim. Review it before any refresh.

The Android build could not start in the managed environment. Launching the installed Android Studio Java executable returned Access is denied and the configured Android SDK platform directory was inaccessible. No APK or device result was produced. HubTest includes the offline navigation journey, catalog rendering and destination validation.

## Next checkpoint

1. Run assembleDebug and connectedDebugAndroidTest in an Android-capable environment. Verify TalkBack, large text, rotation, theme persistence and external-browser return on a small device. Record actual results.
2. Review the first journey with the owner. Confirm package naming, product CTA wording and current test-track eligibility.
3. Verify deployed public API schemas, freshness and browser destinations before integrating live reads. The current archive remains visible offline. Add package-specific launches only after verifying package identity and release fallback.
4. Remote registry delivery, Play release work, signup changes, paid access and the Forge are outside this local foundation.

A prospective oxyon-skills contribution is the catalog-registration procedure. Validate a real additional entry and its device behavior before proposing it upstream.

## Oxyon Companion — internal Android testing

The producer companion from discovery now has a debug build. Source is in ../pet-oxyon/android. From the Oxyon-App directory the saved artifact is ../../releases/oxyon-companion-android/debug-0.1.0-20261122/oxyon-companion-0.1.0-debug.apk (SHA-256 df87535a830b03ad0ce0d854eed86fa695384e7361c290e432e6e2e4568cc871). The local lint XML lists 20 warnings and zero errors. The November 8 BUILD-STATUS.md predates this artifact. First physical-device validation is pending.

The user chooses and names one of four pets and follows a public Mainnet/Pi or Sequence/Windows producer snapshot without a password. The app maintains a 50-entry diary and provides a widget and optional overlay. Its block celebration rules suppress stale observations, duplicates, first snapshots and network changes. These capabilities and permissions belong to Companion. For the first phone test, verify startup and naming, switch public feeds, confirm a fresh baseline without a celebration, and check diary and widget persistence after relaunch.

Keep Companion out of the public Hub projection until the product owner confirms public availability and an approved destination. Its current debug application ID is com.oxyon.companion. Before distribution, decide the final ID (candidate io.oxyon.companion), private source repository and release scope for overlay/service permissions. The existing APK can be tested under its current ID. Owner reports no project backup; confirm a recoverable source backup before package or release changes. The successful Companion build is a lead for reproducing the Hub build environment; Hub still requires its own assembly and device evidence.
## 2026-11-22 engineering sprint

Hub has a graphite/champagne dark palette, chalk/bronze light palette, the owner-supplied mark, and a symbol-only adaptive launcher resource. Home and API detail still load one bundled observation. The Kotlin decoder checks the network against the observation metadata and supplies the visible network label. The original Hub tree had no Git metadata, branch or commit. Before edits, .local/baselines/a614ccc0c41c487680a469b6a6a51b0d held verified source ZIPs for Hub (47 files) and Companion (86 files). Generated builds, local SDK paths, keystores and machine caches were excluded.

Companion gained Git history and live producer following during the sprint. The second baseline is main at fe413afe51121621603f30c92db936142db6ab5d, clean and one commit ahead of its remote-tracking branch when inspected. The source ZIP and Git bundle are in .local/baselines/. The integrated source is in companion-dev on sprint/producer-habitat. Its android/SPRINT-HANDOFF.md describes new behavior, new tests and limits. The apps keep separate package IDs and permission sets.

### Executed validation

- node tools/catalog.mjs verified the five generated entries and archived fixture.
- Compiled the actual Catalog.kt and tools/HubCatalogCheck.kt with the cached Kotlin JVM compiler. Ran io.oxyon.hub.HubCatalogCheckKt. Offline network, block, timestamp, excerpt, catalog destinations and invalid inputs passed.
- Companion host tests passed: WinRulesTest (13), PublicRulesTest (21), MomentsTest (24), and StoreFlowTest (17). Ran node --test in companion-dev (21 passed).
- AAPT2 compile --dir app/src/main/res and its Companion equivalent both succeeded. docs/sprint-evidence/launcher-mask-study.png is a visual mask study of the icon, not a device screenshot.
- Hub assembleDebug, lintDebug and connectedDebugAndroidTest stopped at SDK discovery. The alternate provisioned JDK 21 could run Gradle 9.6. The SDK and adb under the configured Android home returned Access denied. Companion Gradle 9.9 also failed generating version-catalog classes; its stack trace reports a JDK zip filesystem access exception. A short Gradle home and a writable Gradle distribution copy were tried. See docs/sprint-evidence.
- Existing Companion APKs are baseline evidence only. The original has SHA-256 df87535a830b03ad0ce0d854eed86fa695384e7361c290e432e6e2e4568cc871. The v2-live APK has SHA-256 bc850d59491a3ebe0c1a3ab5db0d97fa90df7e1bb38dfe3eef1946fd48210e54. No updated APK was produced. No phone or emulator execution was verified. Three AVD definitions were visible; that does not establish an available running device.

### Remaining release gates

Build both checkouts with Android SDK 36/37 and run lint. Compare the integrated Companion report with the 22-warning live baseline (the earlier report had 20). Run HubTest, fresh/upgrade installation, large fonts, TalkBack, rotation, saved themes, both-theme screenshots, airplane-mode Home-to-API, online browser handoff and return. Complete Companion's separate widget/overlay and physical-network checklist before merging. APK publication, production services and Wallet remain outside this sprint.

### Build acceptance recheck

The integrated Companion checkout was clean at f6522ad and its portable bundle verified against fe413afe. The 75 compiled host-side Java checks, 21 Node tests and Hub catalog check passed again. The Windows build-verification entry point is python tools/verify_android_build.py --sdk <SDK-directory>. It runs each project wrapper, reads the new debug output metadata, checks the packaged application ID and debug flag, verifies the APK signature and reports its SHA-256 and lint warning count. Its preflight was exercised here and stopped with Errno 13 reading platforms/android-36/android.jar. The post-build checks still need a successful SDK-enabled run. The configured adb executable is inaccessible as well. No new APK or installation resulted from this recheck.

## 2026-11-26: 0.2.0, first device-verified build (Claude, owner: "go, two apps")

- **Ownership.** The owner handed the Hub to Claude. Repo: OxyonLLC/Oxyon-App (private), first commit d9dc449 = the tree as handed over. Oxy stays a **separate app** (owner decision): companion-dev is retired; its habitat sprint (355edf7, f6522ad) is merged into OxyonLLC/Pet-Oxyon main (4990e13, Oxy 0.4.0 de0f55d). companion-dev/ and companion-preview/ are git-ignored here.
- **Live data.** Home shows the live Mainnet head and Network both networks, from `https://oxyon.io/api/xl1/v1/{net}/head` (schema oxyon.xl1.api.head.v1), refreshed every 30 s: block, producer, age, blocks and active producers in the last hour, top 3 producers (link to /xl1/producer/?a=…&net=…), source + "updated … ago", and a Stale state after 5 minutes. Offline or on error it falls back to the archived observation and says "Live data unavailable". New INTERNET permission; nothing about the user is sent. Query links come only from `blockUrl`/`producerUrl` (checked parts); `companyUrl` still rejects every query.
- **Theme.** surfaceContainerHigh/Highest set in both schemes (cards showed Material's default lavender).
- **Build/test, actually run** (Windows laptop, Android Studio JBR, SDK 36, emulator Pixel_10_Pro_XL API 36):
  - `gradlew :app:assembleDebug` passed (first build needs the network for dependencies; `--offline` fails on a fresh cache).
  - `gradlew :app:connectedDebugAndroidTest` passed **3/3** (offlineJourney, trustedDestinations, liveHeadDecoder). It needed `espresso-core:3.7.0` and runner 1.7.0: older Espresso calls `InputManager.getInstance()`, which recent Android removed.
  - `node tools/catalog.mjs`: 5 entries + fixture verified.
  - Seen on the emulator: Home live in light mode, Network in dark mode, airplane mode fallback. Medium_Phone AVD has a screen lock; use Pixel_10_Pro_XL.
- **Not done / next:** physical phone, TalkBack, large text, rotation; Play listing, signing and the final app ID stay with the owner.

## 2026-11-27: 0.3.0, extensible product registry (Claude, Phase E, owner-approved 2026-11-26)

- **Registry v2.** `tools/catalog.mjs` builds `assets/registry.json` from one presentation table: id, category, status, action, and for products on the website registry (`src/data/ecosystem.json`, must be public and usable) their name, summary and page; site rows give their own name, description and a page that the script checks exists under `src/pages/`. Optional `android` (open when installed), `play` (Google Play listing when not installed), `announced:false` (shown only when that app is installed). Adding a product = one row + `node tools/catalog.mjs --write`.
- **Entries (13):** Start here (Docs, Early access and testing), Apps (Oxyon Companion [unannounced], Oxyon Wallet, Oxyon Blitz, WinLEW), XL1 network (Explorer, Producer Observatory, Staking dashboard), Verification (Evidence Explorer), Build (XL1 OxyoNode, Free Oxyon API, chain head API).
- **Explore** groups by category; the detail page shows Open <app> when installed, Get it on Google Play when listed, and always the oxyon.io page. `<queries>` declares the four Oxyon packages. `decodeCatalog` accepts v1 and v2; package names are validated.
- **Verified:** `node tools/catalog.mjs` (13 entries); `:app:connectedDebugAndroidTest` 3/3 on Pixel_10_Pro_XL (API 36) with ANDROID_SERIAL pinned to the emulator; Explore screenshots; Companion opened from its detail page.
- **Pending:** the producer guide (`/docs/start/run-a-producer/`, oxyon-io-site PR #128) becomes a Build row once merged; verified App Links wait for release signing; Play links for WinLEW and the Companion when they are listed.

## 2026-11-28: 0.5.0, an independent check for every live block (Claude, owner: "lets go")

Operating brief (docs/OPERATING-BRIEF.md) applied: before this, every number on Home and Network came from oxyon.io and the
only check opened oxyon.io's own explorer, so an outsider could only check us against ourselves.

- **New outsider check:** under each live head, "Check this block on XYO's explorer" opens
  `https://explore.xyo.network/xl1/{net}/block/{hash}`, a source Oxyon does not run, with a one-line explanation. The head
  now keeps its 64-hex hash (`decodeHead` refuses a head without one, so a malformed answer falls back to the archive).
  `xyoBlockUrl` builds the link only from a known network and a valid hash; `openUrl` allows exactly that origin and path
  besides oxyon.io.
- **Labelled, not claimed:** "Top producers · last hour · Oxyon's count" (Oxyon's own aggregate; no independent check yet).
- **Verified:** unit 7/7; connected 3/3 on Pixel_10_Pro_XL (new assertions: exact URLs for both networks, 6 malformed
  hashes and an unknown network refused, decoded hash length). On the emulator the button appears under Mainnet block
  2,222,262 and hands off to the browser (the emulator's Chrome stopped at its first-run screen, which was not accepted).
  The same URL opened on desktop shows "Block 2222262" with producer `7bbf96a1…8f8581`, the producer oxyon.io reported.
  Both networks' URL pattern checked live the same day (Mainnet 2,222,224; Sequence 819,068).
- **Not proven by this:** that the chain is correct (two independent sources agreeing is consistency, not proof); the
  hourly pace and producer counts (Oxyon's aggregates); the archived fallback (still labelled archived).
- Debug APK: `releases/oxyon-hub-android/debug-0.5.0-20261128/`. Still off the Play Store (owner: ~30 days of testing,
  to ~2026-12-26).

## 2026-11-28: 0.6.0, "What is XL1?" on the Network tab (Claude, owner request)

Owner: bring back a "What is XL1" so users know what XYO is and how to get to them (as on Oxy's Explore tab).
- New card under the live networks: what XL1 is (XYO Network's blockchain, built by block producers; Mainnet and
  Sequence), Oxyon's guides (getting started, producers, run a producer), and XYO Network's own sites
  (xyo.network, docs.xyo.network, explore.xyo.network). Ends with "Oxyon is independent: not affiliated with,
  sponsored by or endorsed by XYO Network" and "nothing here asks you to buy anything".
- XYO links are a fixed list (`XYO_LINKS`), never built from data; `openUrl` allows exactly those besides oxyon.io
  and XYO explorer block pages. All six destinations answered 200 on 2026-11-28.
- Verified: unit 7/7, connected 3/3 (new assertions: the exact XYO list, the three guide paths are valid company
  paths); card checked on Pixel_10_Pro_XL. APK `releases/oxyon-hub-android/debug-0.6.0-20261128/`.

## 2026-11-28 · 0.7.0 internal Android visual refinement

**Verification gain.** Home puts the catalog within one tap. Each live head groups its source, UTC observation time and independent XYO comparison ahead of producer rankings. Mainnet and Sequence report failed refreshes separately. An old observation retains its timestamp and proof limits.

**Recoverable starting point.** Clean 0.6.0 commit 57620c9. The pre-edit archive is .local/baselines/hub-0.6.0-57620c9.zip. The matching saved APK hash and original assessment are in the [internal review](polish/review.md).

**Product decisions.** Use the kit’s existing flat horizontal lockup for the introduction and preserve the normal metallic launcher symbol. The Android 13+ themed layer uses the kit’s flat symbol. Use Android typography and the existing Material dependencies. Keep product maturity in the registry, package visibility local, and signup in the existing form. Direct Google Play handoffs require a reviewed listing. The public Blitz listing returned 404, so its Beta detail uses the verified product page. The tested Wallet listing returned 200. No provider or catalog changes were deployed.

**Executed.** assembleDebug, testDebugUnitTest (7/7), lintDebug (0 errors, 12 warnings) and connectedDebugAndroidTest (5/5) completed. Catalog verification matched 12 public entries, one installed-only entry and the archived fixture. The standalone Kotlin catalog check passed. Emulator checks used Pixel_10_Pro_XL API 37 with live and offline data, 200% type at 320 dp, large landscape, dark theme, Back and disabled animator duration. See the [paired screenshots](polish/gallery.html), [design system](polish/design-system.md), [destinations](polish/destinations.txt) and [individual startup and memory samples](polish/benchmark.txt).

**Performance.** Six alternating cold-launch samples per APK gave medians of 3,800 ms for 0.6.0 and 4,176 ms for 0.7.0 (+9.9%). Median PSS was 67.2 and 66.8 MiB respectively. Physical-device startup, battery impact and TalkBack listening remain pending.

**Artifact.** releases/oxyon-hub-android/debug-0.7.0-20261128/oxyon-hub-0.7.0-debug.apk within this checkout. SHA-256 8faf8ba215acc2d5babf43714f2b8e7b44912c029d0cc20e8d14f34d537231ad. Android build-tools verified the debug signature, package io.oxyon.hub, code 7, min SDK 26 and target 36. This is a local internal build. Physical-device and public distribution decisions remain with the owner.

**Network recovery follow-up.** On the API 37 emulator, real connectivity loss retained the last Mainnet observation, recovery restored Live, and a fresh head rendered with 1,800–2,000 ms injected latency. The independent block button reached Chrome first-run and Android Back returned to Home. The final [runtime check record](polish/conditions/checks.txt) and [failure-state screenshot](polish/conditions/failed-refresh.png) accompany the review.

## 2026-11-29 · 0.8.0 Home design checkpoint

Home opens with a full-width graphite cover, the approved metallic symbol, the company line and a full-width catalog action. The block height, status, source and timestamp now sit directly on the page. Live observations retain both explorer links. Scope for this checkpoint was Home. Compare the [actual emulator screens](home-0.8/comparison.png).

The prior working source was saved in .local/baselines/hub-0.7.0-before-editorial.zip. assembleDebug, lintDebug, 7 unit tests and 5 connected tests passed. The 0.8.0 APK installed on the Pixel emulator; offline Home, Browse and return to Home were checked. Physical phone, startup comparison and large-font appearance for this checkpoint remain unverified.

Shared release folder: ../../releases/oxyon-hub-android/debug-0.8.0-20261129/. APK SHA-256: 17004052578fdd232c08183c237e4a4222a009687d971e847f1d861d76dc2e60. Shared and project copies matched.

## 2026-11-29 · 0.9.0 Explore and Network

Explore uses a graphite masthead and a ruled directory grouped by registry category, with availability beside each product. Network now has Mainnet and Sequence selectors, prominent block heights and the existing verification links. The pre-edit 0.8 source snapshot is in .local/baselines/hub-0.8.0-before-directory.zip.

assembleDebug, lintDebug, seven unit tests and five connected tests passed. Both selectors were exercised on the Pixel emulator. [Explore and Network captures](explore-network-0.9/preview.png). Physical-device appearance and performance were not measured for this build.

Shared release: ../../releases/oxyon-hub-android/debug-0.9.0-20261129/oxyon-hub-0.9.0-debug.apk. SHA-256 d005d6bff725739fca40a797bae94481dad7fc9d2cf60a874504d161f8a19199. Project and shared APK hashes matched.

## 2026-11-29 · 0.9.1 Explore category tables

Owner feedback identified ambiguous category boundaries in the flat directory. Each registry category now encloses its rows and tinted heading in a separate bordered table. Evidence Explorer displays Oxyon beside its access status. Scrolled through XL1 network to Verification and Build on the emulator and opened Evidence Explorer from its table. [Screenshot](explore-0.9.1/groups.png).

assembleDebug, lintDebug, seven unit tests and five connected tests passed. Physical-phone review is pending. Shared release: ../../releases/oxyon-hub-android/debug-0.9.1-20261129/oxyon-hub-0.9.1-debug.apk. SHA-256 2562b392afea706b14afc98e5b4d1a9f8b5a272ed6991be0f2a9a185ebb3beb2.

## 2026-11-29 · 0.10.0 grouped screens

Explore's bordered tables and inset headings now organize Home, Community, Settings, Network and registry details. Home keeps the graphite identity cover and places browsing and network observations in their own tables. Network keeps observation time with the block and separates verification, producer rankings and educational sources. Details group access with its destinations and separate API examples from archived responses.

Assemble, lint, 7 unit tests and 5 connected tests passed on the final revision (emulator for connected checks). Captured Home, Community, light/dark Settings, Network and Evidence Explorer details. [Preview](grouped-0.10/preview.png). Physical-phone review remains pending. The 0.9.1 source checkpoint is in .local/baselines/hub-0.9.1-grouped-ui.zip.

Shared release: ../../releases/oxyon-hub-android/debug-0.10.0-20261129/oxyon-hub-0.10.0-debug.apk. Verified SHA-256 33cde08fb051ebbafd989a1a29a920e04b7f3cace4cccdeab959c4cd6f513127.

## 2026-11-29 · 0.10.1 large-text network selector

The 0.10.0 emulator review exercised all five tabs at 320 dp and 200% type, disabled animations, dark preference persistence, landscape Explore, details and Back. The Sequence label broke mid-word in its narrow chip. 0.10.1 allows the entire selector chip to move to the next line. Confirmed both labels fit on one line each and tapping Sequence displayed the testing network on the compact emulator. [Selector screenshot](grouped-0.10/responsive/network-selector-0.10.1.png).

Six offline cold launches per build on the same Pixel emulator produced median activity launch times of 3053.5 ms (0.9.1) and 2976.5 ms (0.10.0). Median proportional memory was 68.4 and 68.5 MiB respectively. [Samples and conditions](grouped-0.10/benchmark.txt). The benchmark predates the selector patch.

0.10.1 assembleDebug, lintDebug, 7 unit tests and 5 connected tests passed. Physical-device accessibility and performance are pending. Shared APK: ../../releases/oxyon-hub-android/debug-0.10.1-20261129/oxyon-hub-0.10.1-debug.apk. Verified SHA-256 9c91f7a918cc0c1e97ccfd33e693ac7e54b68a2aa0c4ba11dd4be410c02f535e.

## 0.10.2 (2026-12-04): catalog-only rebuild
The bundled offline catalog was regenerated from the live feed (OxyBlock rename; only that row changed). No other source change.
0.10.2 / versionCode 13: assembleDebug, lintDebug (0 errors, 12 warnings), 7 unit tests and 5 connected tests (emulator-5554, Android 17) passed.
Shared APK: ../../releases/oxyon-hub-android/debug-0.10.2-20261204/oxyon-hub-0.10.2-debug.apk. SHA-256 f527da0d7d63e6e57884eb9cdd86d9aa56f3fa9827a964dd2ccd0009fcc1b76a.
The 0.10.1 APK and its checksum are unchanged. Branch feat/hub-0.7-to-0.10.1 (not merged to main; not on Play).
