# Android Toolchain Baseline

Checked on 2026-12-15 against official Android and Kotlin documentation.

| Component | Selected version | Reason |
|---|---:|---|
| Android Gradle Plugin | 9.4.1 | Compatible with Kotlin Gradle Plugin 2.5.0; stable release family documented by Android. |
| Gradle | 9.6.0 | Minimum required by AGP 9.4. |
| Kotlin Gradle Plugin | 2.5.0 | Current Kotlin release shown in Kotlin documentation; compatibility range includes AGP 9.4.1 and Gradle 9.6. |
| JDK | 17 | AGP 9.4 toolchain requirement. |
| Compose BOM | 2026.12.00 | Current stable Compose BOM. |
| compileSdk / targetSdk | 36 | Stable API baseline; avoid preview API dependencies at foundation stage. |
| minSdk | 26 | Provisional project choice; revisit against device coverage and library needs. |

## Compatibility checks
- Kotlin 2.5.0 officially supports Gradle 8.14–9.8.1 and AGP 8.8.2–9.4.1.
- Android documents AGP 9.4 as requiring Gradle 9.6.0 and JDK 17.
- Compose BOM 2026.12.00 is listed in current Android Compose documentation.
- Compose stable Material 3 is 1.5.0 as of the check date.

## Sources
- Kotlin Gradle compatibility: https://kotlinlang.org/docs/gradle-configure-project.html
- Kotlin releases: https://kotlinlang.org/docs/plugin-releases.html
- Android AGP compatibility: https://developer.android.com/build/releases/about-agp
- Compose BOM: https://developer.android.com/develop/ui/compose/bom
- Compose versions: https://developer.android.com/jetpack/androidx/releases/compose

## Important
This is a compatible baseline, not proof of a successful build. CI or a local Android SDK environment must run gradle testDebugUnitTest and gradle assembleDebug. If the build reports incompatibilities, fix and document them before Stage 1 is marked complete.
