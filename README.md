# Oxyon for Android

Oxyon introduces the company through its work. A visitor can discover a product, inspect the source behind a network observation, and follow an official destination without an account.

The first local prototype opens on Home with an archived XL1 Mainnet observation. Tap **Explore the chain head API** to see the endpoint, a response excerpt derived from the same fixture, coverage, and an optional browser link. Explore draws its product cards from bundled metadata. Network, Community, and Account & Settings include the viewer, participation links, and a persistent system/light/dark preference.

## Run locally

Open this directory in Android Studio with a compatible JDK, Android SDK 36 and an API 26+ emulator or device. Sync Gradle and run the app configuration. From Windows PowerShell with Java and the SDK available:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

The project uses Compose, Material 3 and the Blitz Gradle wrapper. Its application ID is `io.oxyon.hub`. It has no SDK keys, backend configuration or runtime permission requirements. Browser destinations require connectivity.

## Catalog

`node tools/catalog.mjs` checks the bundled projection and archived observation against the adjacent website checkout. After reviewing upstream changes, regenerate with `node tools/catalog.mjs --write` and inspect the resulting diff. This tool requires the original sibling directory layout. Building the Android app uses only the bundled files.

See [agent instructions](AGENTS.md) and the [engineering handoff](docs/handoff.md).
