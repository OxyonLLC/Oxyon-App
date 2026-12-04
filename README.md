# Oxyon for Android

Oxyon introduces the company through its work. A visitor can discover a product, inspect the source behind a network observation, and follow an official destination without an account.

Home opens with the company introduction, the product catalog and a Mainnet observation. Network shows Mainnet and Sequence with their source, UTC timestamp, freshness and an independent block check on XYO's explorer. A saved Mainnet example remains available offline. Community links to WinLEW and the early-access form. Account & Settings stores the system, light or dark appearance choice on the device.

The internal 0.10.0 build uses the grouped layout throughout the app. See the [emulator preview](docs/grouped-0.10/preview.png), [design system](docs/polish/design-system.md) and [engineering handoff](docs/handoff.md).

## Run locally

Open this directory in Android Studio with a compatible JDK, Android SDK 36 and an API 26+ emulator or device. Sync Gradle and run the app configuration. From Windows PowerShell with Java and the SDK available:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

The project uses Compose, Material 3 and the Blitz Gradle wrapper. Its application ID is `io.oxyon.hub`. It has no SDK keys, backend configuration or runtime permission requirements. Browser destinations require connectivity.

## Catalog

`node tools/catalog.mjs` checks the bundled product entries against the public feed and the archived observation against the adjacent website checkout. After reviewing upstream changes, regenerate with `node tools/catalog.mjs --write` and inspect the resulting diff. This tool requires the original sibling directory layout. Building the Android app uses only the bundled files.

See [agent instructions](AGENTS.md) and the [engineering handoff](docs/handoff.md).
