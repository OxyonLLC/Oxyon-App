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
