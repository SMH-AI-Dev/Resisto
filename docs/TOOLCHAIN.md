# Android Toolchain Baseline

**Verified build baseline:** 2026-12-15

| Component | Selected version | Reason |
|---|---:|---|
| Android Gradle Plugin | 9.4.1 | AGP built-in Kotlin is used; compatible with Gradle 9.6.0 and JDK 17. |
| Gradle | 9.6.0 | Minimum required by AGP 9.4. |
| Kotlin / Compose compiler plugin | 2.5.0 | Compose compiler plugin aligns with Kotlin; separate Kotlin Android plugin is not applied because AGP 9 built-in Kotlin is enabled. |
| JDK | 17 | AGP 9.4 toolchain requirement. |
| Compose BOM | 2026.06.01 | Stable Compose 1.11.x generation compatible with the stable API 36 baseline. |
| compileSdk / targetSdk | 36 | Stable SDK packages are available in the default Android SDK channel used by CI. |
| minSdk | 26 | Provisional project choice; revisit against device coverage and library needs. |

## Build verification
- GitHub Actions run: https://github.com/SMH-AI-Dev/Resisto/actions/runs/49416395596
- testDebugUnitTest: passed.
- assembleDebug: passed.
- Debug APK artifact upload: passed.
- Successful run used JDK 17, Gradle 9.6.0, Android platform 36 and Build Tools 36.0.0.

## Compatibility and version decisions
- AGP 9.4 requires Gradle 9.6.0 and JDK 17.
- AGP 9 built-in Kotlin support is enabled; do not also apply org.jetbrains.kotlin.android to this app module.
- Compose BOM 2026.12.00 was initially selected as the newest stable BOM. Its resolved Compose libraries required API 37.2; the stable default SDK package source in CI did not expose platforms;android-37. The project therefore uses BOM 2026.06.01 and compileSdk 36 to avoid a preview SDK dependency in the initial release baseline.
- Compose BOM and libraries remain version-pinned; do not change them without checking compileSdk requirements and running CI.

## Sources
- Kotlin Gradle compatibility: https://kotlinlang.org/docs/gradle-configure-project.html
- Kotlin releases: https://kotlinlang.org/docs/plugin-releases.html
- Android AGP compatibility: https://developer.android.com/build/releases/about-agp
- AGP 9.4 release notes: https://developer.android.com/build/releases/agp-9-4-0-release-notes
- Compose BOM: https://developer.android.com/develop/ui/compose/bom
- Compose August 2026 release / API 37 requirement: https://developer.android.com/blog/posts/what-s-new-in-the-jetpack-compose-august-26-release
- Compose stable versions: https://developer.android.com/jetpack/androidx/releases/compose

## Important
CI proves that checked-in source compiles, unit tests pass and the debug APK can be assembled and uploaded. It does not replace emulator/physical-device validation, camera testing, accessibility checks or recognition accuracy evaluation.
