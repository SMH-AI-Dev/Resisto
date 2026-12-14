# Resisto Architecture Decision Record

**Status:** Proposed foundation; implementation verification pending.

## Product boundaries
Resisto has two distinct product workflows:
1. Resistor Scanner — single/group loose-resistor sessions.
2. Board & Component Analysis — board sessions with multiple overview/detail images and optional reference matching.

They may share low-level image acquisition and processing, but must not share ambiguous session navigation or erase workflow-specific context.

## Proposed stack
- Native Android, Kotlin, Jetpack Compose, Material 3.
- CameraX for capture; Android Photo Picker / Storage Access Framework for imports.
- Coroutines and Flow; feature-oriented MVVM / clean boundaries.
- Room for local scans and board sessions; DataStore for settings.
- OpenCV for classical preprocessing where justified.
- On-device OCR and ML runtime selected only after offline, license, device-performance and model-provenance verification.

Exact dependency versions and minimum Android API remain pending compatibility research and owner approval where needed.

## Logical layers
- Presentation: Compose screens, navigation, design system, accessibility and motion.
- Domain: resistor decoding, SMD parsing, engineering calculations, confidence/evidence models.
- Data: Room, DataStore, local image/session metadata and export.
- Imaging: acquisition, EXIF normalization, safe decode, preprocessing, tiling, ROI and coordinate transforms.
- Recognition: component detection, resistor candidate detection, band reader, SMD/OCR reader.
- Board intelligence: board identity candidates, local reference catalog, opt-in textual search, source/revision evidence and reference-to-image mapping.

## Image pipeline
Import/capture -> preserve original -> normalize orientation -> safe decode -> non-blocking quality assessment -> preprocessing -> ROI/tile detection -> candidate-level recognition -> confidence/evidence evaluation -> annotated image + synchronized results. Partial successes must survive candidate-level failures.

## Privacy and network boundary
Core analysis, history and calculations remain local. Do not upload user images, frames or scan history. Optional online lookup is a separate user-initiated feature and may send only textual identifiers with explicit consent.

## Key technical risks
- Lighting and glare can distort resistor band colors.
- Very small SMD markings may be below reliable OCR resolution.
- PCB board revisions can look similar; reference matching needs corroborating evidence.
- Large images can cause memory pressure; use tiling and bounded decode.
- Model and dataset licenses/offline behavior must be verified before inclusion.

## Decisions still open
Final package ID, min SDK, dependency versions, ML model, project license, visual brand and signing configuration.

## Stage 1 build baseline
The verified project uses Android Gradle Plugin 9.4.1 with AGP built-in Kotlin support, Gradle 9.6.0, Kotlin/Compose compiler plugin 2.5.0, JDK 17 and Compose BOM 2026.06.01. compileSdk/targetSdk are 36 and minSdk 26 (provisional). A real CI run has passed unit tests and debug APK assembly. Compatibility sources and rationale are recorded in docs/TOOLCHAIN.md.
