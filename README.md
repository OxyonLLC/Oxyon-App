# Oxyon for Android

Oxyon introduces the company through its work. A visitor can discover a product, inspect the source behind a network observation, and follow an official destination without an account.

| Home | Network | Community | Settings (dark) |
|---|---|---|---|
| <img src="docs/grouped-0.10/home.png" width="200" alt="Home screen"> | <img src="docs/grouped-0.10/network.png" width="200" alt="Network screen"> | <img src="docs/grouped-0.10/community.png" width="200" alt="Community screen"> | <img src="docs/grouped-0.10/settings-dark.png" width="200" alt="Settings in dark mode"> |

<sub>Emulator screenshots of the 0.10 internal build.</sub>

## Status

- **Version:** 0.10.2 (internal builds).
- **Not on Google Play yet.** There is no public release; build it from source (below).
- Application ID: `io.oxyon.hub`.
- Android 8.0 (API 26) or later; targets API 36.

## What it does

- **Home:** the company introduction, the product catalog and a Mainnet observation.
- **Network:** Mainnet and Sequence with their source, UTC timestamp, freshness and an independent block check on XYO's explorer. A saved Mainnet example remains available offline.
- **Community:** links to WinLEW and the early-access form.
- **Account & Settings:** system, light or dark appearance, stored on the device.

The app has no SDK keys, no backend configuration and no runtime permissions. Browser destinations need a connection.

## Build and run

Open this directory in Android Studio with a compatible JDK, Android SDK 36 and an API 26+ emulator or device. Sync Gradle and run the app configuration. From Windows PowerShell, with Java and the SDK available:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

The project uses Jetpack Compose, Material 3 and the Gradle wrapper.

## Catalog

`node tools/catalog.mjs` checks the bundled product entries against the public feed, and the archived observation against the adjacent website checkout. After reviewing upstream changes, regenerate with `node tools/catalog.mjs --write` and inspect the diff. The tool needs the original sibling directory layout. Building the app uses only the bundled files.

## More

- [Design system](docs/polish/design-system.md)
- [Engineering handoff](docs/handoff.md)
- [Agent instructions](AGENTS.md)
- [All products](https://oxyon.io/products/)

## Security and support

- Report vulnerabilities **privately**, via **Report a vulnerability** on the Security tab or by email to **security@oxyon.io**.
- Questions: support@oxyon.io.
- Oxyon will never ask for your seed phrase or private keys.

## License

Copyright © 2026 Oxyon LLC. All rights reserved. The source is published for transparency. It is not licensed for copying or reuse; see [LICENSE](LICENSE).

<sub>Oxyon LLC is independent: not affiliated with, endorsed by or supported by XYO Network.</sub>
