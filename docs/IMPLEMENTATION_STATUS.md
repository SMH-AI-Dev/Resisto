# Implementation Status

**Current stage:** Stage 2 — navigation, home, localization, themes, About and settings (in progress; device acceptance pending)  
**Last updated:** 2026-12-15

## Repository and requirements
- Repository: https://github.com/SMH-AI-Dev/Resisto
- Default branch: main.
- Canonical specification: PROJECT_REQUIREMENTS.md v1.2.
- Two independent product destinations: Resistor Scanner and Board & Component Analysis.
- Both workflows require camera capture and image import with forgiving intake and partial-result preservation.
- Core processing is local-first. No image upload, cloud inference, analytics, ads or telemetry.

## Stage 1 — foundation
- [x] Repository inspection and preservation of existing work.
- [x] Canonical requirements, README, architecture, privacy, test plan and changelog.
- [x] Android Gradle application module and Compose foundation.
- [x] Material 3 light/dark color schemes.
- [x] GitHub Actions for unit tests and debug APK assembly.
- [x] Real CI build and unit-test verification.

### Stage 1 evidence
- CI run: https://github.com/SMH-AI-Dev/Resisto/actions/runs/49416395596
- Unit tests, debug APK assembly and artifact upload: success.
- Artifact: resisto-debug-apk (11,168,030 bytes).
- No physical-device or emulator test has been performed.

## Stage 2 — navigation and product shell
- [x] Home screen with separate Resistor Scanner and Board & Component Analysis destinations.
- [x] Independent workspace screens and session lists.
- [x] Initial Material 3 surface, typography and status components.
- [x] English and Persian resource-based strings; Persian is the default language.
- [x] Persian locale configuration and RTL layout direction; English LTR.
- [x] System/light/dark theme selection.
- [x] Local persistence for theme and language preferences.
- [x] Settings screen.
- [x] About screen with purpose, current capabilities, privacy statement and developer credit.
- [x] Fade transitions respect the system animator/reduced-motion setting.
- [ ] Accessibility pass, font scaling and reduced-motion behavior.
- [ ] Physical-device/emulator checks for language switching, RTL/LTR, theme persistence, navigation and screen layout.
- [ ] Stage 2 acceptance verification.

### Stage 2 evidence
- Latest code CI run: https://github.com/SMH-AI-Dev/Resisto/actions/runs/49417806806
- Unit tests, debug APK assembly and artifact upload: success.
- Artifact: resisto-debug-apk (11,192,834 bytes; artifact ID 16820647340).
- CI verifies resource and Kotlin compilation, not manual layout or accessibility behavior.

## Image acquisition scaffold (not Stage 4 complete)
- [x] Independent camera and gallery actions in both workflows.
- [x] Resistor gallery picker supports multiple images (up to 20).
- [x] Board gallery picker supports multiple images (up to 30).
- [x] Board categories: overview, front, back and detail.
- [x] Camera capture uses a private FileProvider URI and Android camera capture contract.
- [ ] Replace external camera-app handoff with embedded CameraX preview/capture.
- [ ] Copy gallery selections to durable app-private storage and persist sessions.
- [ ] Safe decode, EXIF normalization, size limits, thumbnails and recoverable import errors.
- [ ] Physical-device tests of both workflows.
- [ ] Quality assessment and preprocessing without hard-rejecting imperfect images.

## Toolchain actually built
- Android Gradle Plugin 9.4.1 with AGP built-in Kotlin support.
- Gradle 9.6.0; Kotlin/Compose compiler plugin 2.5.0; JDK 17.
- Compose BOM 2026.06.01.
- compileSdk 36 / targetSdk 36; minSdk 26 (provisional).
- Application ID com.smh.resisto (provisional).

Compose BOM 2026.12.00 initially resolved libraries requiring API 37.2, which was not available from the standard CI SDK package source. The project was pinned to BOM 2026.06.01 and stable API 36. See docs/TOOLCHAIN.md.

## Not implemented / not claimed
- No resistor detection, color-band recognition, SMD decoding, OCR or computer-vision pipeline.
- No annotated result viewer, confidence/evidence model or recognition reconciliation.
- No board identity extraction, schematic/BOM/boardview matching or online lookup.
- No Room persistence, durable image archive, session recovery, export or backup.
- No signed release APK/AAB; the available artifact is a debug APK.
- No manual device testing. CI proves compilation, unit tests and artifact packaging only.
- Package ID, min SDK, license, branding and release signing remain provisional.

## CI fixes
- Replaced android-actions/setup-android@v3 after it attempted to install the removed SDK package tools; now uses v4.
- Enabled AGP 9 built-in Kotlin by removing the separate Kotlin Android plugin application.
- Pinned Compose BOM 2026.06.01 after the newer BOM required API 37.2.
- Corrected Photo Picker request construction and mutable session-list typing based on compiler output.
- Fixed a string-resource parsing error found during localization. The subsequent CI run passed resource merging, tests, APK assembly and artifact upload.

## Next work
Complete Stage 2 device/accessibility acceptance. Then implement Stage 3 resistor decoding and engineering calculators with unit tests before advancing the full CameraX and resilient image-intake pipeline in Stage 4.
