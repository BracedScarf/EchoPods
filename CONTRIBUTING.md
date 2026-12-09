# Contributing to EchoPods

Thank you for helping improve **EchoPods**! Because this repository is licensed under the **GNU General Public License v3.0**, all contributions are accepted under GPL-3.0.

## Guidelines
1. **Preserve Attribution & Headers:** Keep existing GPL-3.0 license headers intact and document significant file modifications.
2. **Never Commit Secrets:** Never commit `.keystore`, `.jks`, `local.properties`, API keys, or APKs into git.
3. **Zero Tracking Policy:** Pull requests adding third-party analytics, telemetry, or ad SDKs will be declined.
4. **Original Assets Only:** Do not add proprietary Apple logos, icons, or official product photography; use open-source vector assets or original artwork.

## Building Locally
```bash
cd android
./gradlew :app:assembleFossDebug
```
For release builds:
```bash
cd android
./gradlew :app:assembleFossRelease
```
To sign release APKs locally, create `android/local.properties` (gitignored) with `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, and `RELEASE_KEY_PASSWORD`.
