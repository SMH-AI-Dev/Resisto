# Resisto

**Resisto** is an Android-first electronics utility for resistor identification, PCB component analysis and practical circuit calculations.

## Two separate image workflows
- **Resistor Scanner:** capture a photo or import from device storage; identify one or multiple loose resistors.
- **Board & Component Analysis:** capture or import multiple PCB/board images, organize overview and detail photos, and analyze component locations.

Both workflows accept camera and gallery images. Image intake is designed to be forgiving: robust processing and partial analysis should be attempted before requesting a retake. Low-quality images should produce useful guidance or an explicitly uncertain result, not a frustrating hard rejection.

## Product direction
- Kotlin + Jetpack Compose (planned native Android implementation).
- Offline-first core; optional user-initiated online textual reference lookup for board documentation.
- Local image processing and local history by default.
- Axial color bands, SMD markings, multi-resistor detection, annotated results, manual correction and electronics calculators.
- Board Intelligence with source-aware, revision-aware reference matching.
- Persian (RTL) and English (LTR), light and dark themes.

## Project status
Stage 1: repository inspection and project foundation. See [PROJECT_REQUIREMENTS.md](PROJECT_REQUIREMENTS.md) and [docs/IMPLEMENTATION_STATUS.md](docs/IMPLEMENTATION_STATUS.md). Features are not complete until implementation and test evidence are recorded.

## Privacy
User photos and scan history are processed and stored locally. No analytics, ads, telemetry, accounts or cloud image inference are planned. Online board-reference lookup is optional and must only send textual identifiers after explicit user action.

## Build
Build instructions will be added with the Android Gradle project foundation once toolchain versions are verified.