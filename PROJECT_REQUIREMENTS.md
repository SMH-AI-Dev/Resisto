# Resisto — Canonical Product & Engineering Requirements
**Version:** 1.2 | **Date:** 2026-12-15 | **Platform:** Android | **Working name:** Resisto

This is the canonical project specification. Read the relevant sections before each stage. Do not loop on a preliminary Stage 0: inspect the repository once, preserve useful work, record its state, and proceed. Implement in verifiable stages; never mark work complete without actual build/test evidence. Deliver complete files, not snippets. Do not fabricate recognition results or claim 100% accuracy.

## 1. Product vision
Build a polished, professional Android electronics application that identifies resistors from images, supports manual decoding and engineering calculations, and offers PCB/board intelligence. Core differentiators: multi-resistor detection, traceable image annotations, robust image intake, and optional reference-assisted board analysis. Kotlin + Jetpack Compose + Material 3 are the preferred native stack.

## 2. Owner decisions and product constraints
- Android-first; Kotlin and Jetpack Compose preferred.
- Hybrid connectivity: essential features work offline; online textual reference lookup is optional and explicitly user-initiated.
- Complete feature scope.
- Local-first and privacy-first. Never upload camera frames, original images, scan history, or board photos. No accounts, telemetry, analytics, ads, cloud inference, or network permission unless explicitly approved.
- Working name Resisto; trademark clearance, package/application ID, project license, minimum API, branding and release signing remain configurable until approved.
- Persian RTL and English LTR; light/dark themes; accessible scalable UI.
- Never commit signing keys, passwords, API tokens, or private credentials.

## 3. Two mandatory, separate image-entry workflows
The home screen MUST expose two distinct destinations. Do not merge them into one ambiguous Scan action.

### A. Board & Component Analysis
Dedicated workflow for PCB and groups of electronic components. User can:
- Take photos directly with the in-app camera.
- Select existing image(s) from device storage via Android Photo Picker / Storage Access Framework.
- Create a board session with overview, front/back, detail and macro images.
- Add, replace, reorder, remove, crop and annotate images without losing other session work.
- Analyze boards, locate components, identify silkscreen references, and optionally match verified boardview/schematic/BOM evidence.

### B. Resistor Scanner
Dedicated workflow for resistor-only analysis. User can:
- Capture directly with the camera OR import from device storage.
- Analyze one resistor or multiple loose resistors in one image.
- Add close-up images for a specific candidate when needed.
- Manually crop/select/rotate a region and correct recognition.

The workflows may share camera and CV infrastructure, but must retain distinct navigation, session models, user guidance, result context and presentation. Both camera and gallery entry must be fully supported and tested independently.

## 4. Forgiving image intake — critical product priority
Avoid frustrating users with rigid capture rules. Do not reject an image just because angle, distance, framing or lighting is not ideal. Camera overlays are advisory, never narrow hard gates. The app should accept the image and attempt analysis whenever technically possible.

Required pipeline:
1. Accept supported camera/gallery files, normalize EXIF orientation, preserve originals and metadata.
2. Safely decode common formats; support HEIC where feasible and explain unsupported/corrupt files without crashing.
3. Use bounded memory, downscaled previews, region-of-interest processing and tiled analysis for high-resolution PCB photos.
4. Assess blur, glare, exposure, resolution, occlusion, perspective and likely subject visibility without blocking intake.
5. Apply robust preprocessing where beneficial: rotation, illumination/contrast normalization, denoising, cautious sharpening, perspective correction when reliable, multi-scale processing and glare-aware region selection.
6. If image quality is imperfect but useful, continue and show a non-blocking caution; do not force retake.
7. If only part of an image is usable, preserve valid detections and report unresolved regions individually.
8. Ask for a retake only when analysis is genuinely impossible. Explain one actionable reason; keep the current image and offer crop, rotate, perspective adjustment, manual ROI selection, zoom or alternate import.
9. Handle permission revocation, cancellation, lifecycle changes and large files gracefully. Preserve session progress.
10. Never invent a resistor value to avoid an unresolved state.

Measure import success, false rejection rate, partial-result retention, crash-free processing, time-to-first-result and correction completion. Do not claim these targets are met without test evidence.

## 5. Product features
### Resistor identification
- Axial/through-hole 3, 4, 5 and 6-band resistor decoding according to IEC 60062.
- Robust color sampling using multiple points and color spaces; account for lighting, reflections, body color, orientation and band segmentation.
- SMD marking decoding: 3-digit, 4-digit, R notation and EIA-96 where validated.
- OCR alternatives and manual character correction.
- One or multiple resistors per image; stable IDs, bounding boxes and coordinate mapping.
- Annotated original image with numbered markers, selectable regions and synchronized result list.
- Manual color-band and SMD entry always available.
- Confidence/evidence levels and explicit unresolved state; never force a guess.

### Board Intelligence
- Board session with multiple photos: overview, front/back, details, macro shots, labels and silkscreen.
- Identify candidate board manufacturer, model/PCB number and revision from visible textual/visual evidence; show candidates and request confirmation when ambiguous.
- Optional online textual lookup only after explicit user action. Search official manuals, schematics, boardviews, BOMs, datasheets and reputable repair references.
- Do not upload user photos or OCR image content. Only textual identifiers may be searched after opt-in.
- Distinguish datasheets from board-level BOM/schematic/boardview. A datasheet alone does not prove a component's board reference or value.
- Distinguish exact board revision from visually similar revisions. Record source title, URL, publisher, document type, revision/date, retrieval date and which claim it supports.
- Map references such as R101/C205/Q7/U3 to image coordinates only with corroborating landmarks and revision evidence. A boardview may provide location but not value; never infer missing values.
- Keep visual CV/OCR and reference intelligence as separate evidence channels, then reconcile transparently.
- Evidence labels: Verified reference match; Strong visual read; Reference-assisted / revision uncertain; Visual estimate; Unresolved.
- Keep board identity, localization, component classification, decoding and source reliability distinct. Do not collapse them into one misleading confidence score.
- Warn that visual readings are not a substitute for a multimeter; in-circuit resistance measurements may be affected by parallel paths.

### Calculators and tools
- Ohm's law, power, series/parallel resistance, voltage divider, LED resistor, E-series lookup and unit conversions.
- Correct engineering units and significant figures.
- Resistor reverse lookup and tolerance interval display.

### History and export
- Local history, saved board sessions, correction/edit trail.
- Export CSV, annotated image and optional PDF.
- Backup/restore and clear local data controls.

## 6. Architecture
Preferred baseline:
- Kotlin, Jetpack Compose, Material 3, Coroutines/Flow.
- MVVM or clean feature-oriented architecture.
- CameraX for preview/capture/focus/torch/zoom/exposure.
- Android Photo Picker / Storage Access Framework.
- OpenCV for preprocessing and classical CV where justified.
- On-device OCR only after verifying bundled/offline behavior and license.
- LiteRT/TensorFlow Lite or ONNX Runtime Mobile only after device benchmarking and license review.
- Room for history/sessions; DataStore for preferences.
- Unit tests for decoding/calculation; instrumentation tests for camera/import/navigation.
- Interfaces: ComponentDetector, ResistorCandidateDetector, AxialBandReader, SmdMarkingReader, OcrEngine, ResistorDecoder, ConfidenceEvaluator, BoardReferenceMatcher.
- Separate acquisition, decoding, preprocessing, detection, recognition, domain logic, persistence and presentation.
- Suggested features/modules: app, core:common, core:designsystem, core:camera, core:image, core:ml, core:database, domain:resistor, feature:scanner, feature:board, feature:manual, feature:calculators, feature:history, feature:settings, feature:about.
- Verify current Android Gradle Plugin, Kotlin, Compose BOM, CameraX, SDK and library versions before pinning dependencies. Keep dependency and model license records.

## 7. UX and motion quality bar
Every screen must be purpose-designed; no release placeholders. Establish coherent typography, spacing, color tokens, iconography, component states, responsive layouts and accessibility. Avoid childish gradients, excessive colors, clutter and emoji-heavy decoration.
Results are a flagship experience:
- Interactive annotated image viewer with smooth pan/zoom, clear bounding boxes, numbered markers, focus/selection and synchronized result cards.
- Result cards show decoded value/unit, tolerance, band/code interpretation, confidence/evidence, alternatives and correction action.
- Distinct verified/likely/review/unresolved states; never rely on color alone.
- Meaningful motion: scan progress, detection reveal, marker focus, transitions, animated value presentation and subtle micro-interactions.
- Motion must be performant, restrained, informative and respect system reduced-motion/animator settings.
- Design loading, empty, partial-success, permission, no-result and recoverable-error states with the same care as success.
- Persian RTL and English LTR, dark/light, font scaling, accessibility labels and tablet layouts.

## 8. Additional screens
Home, Board & Component Analysis, Resistor Scanner, camera/import, image review/crop, results, manual color decoder, SMD decoder, calculators/tools, history, board session, settings, About and privacy.
About must include concise app capabilities and developer credit: **Seyed Mehdi Hosseini — Computer Software Engineer and AI Specialist**. Do not expose personal contact details unless separately approved for public release.

## 9. Verification and acceptance tests
- Camera and gallery import tested separately in BOTH workflows.
- One resistor, multiple loose resistors, PCB overview/detail, front/back and multi-image board session.
- EXIF rotated/mirrored, oblique perspective, varied distances, low/mixed light, glare, shadows, blur, clutter, tiny parts and high-res images.
- Partial success must retain valid detections when another candidate is unreadable.
- Crop/rotate/ROI/manual correction must recover without forced retake.
- No OOM/ANR on large image tests.
- Cancellation, invalid/corrupt/unsupported files, permission changes and app background/restore.
- Persian/English, RTL/LTR, themes, font scaling and reduced motion.
- Unit tests for IEC color decoding, tolerance, SMD formats, EIA-96, Ohm's law, series/parallel and edge cases.
- Model/dataset provenance, source and licenses documented. No third-party code/data/model reused without checking exact license.
- Never label a stage complete unless relevant build, tests, static checks and manual checks were actually run and recorded.

## 10. Repository documentation
Maintain PROJECT_REQUIREMENTS.md, README.md, CHANGELOG.md, docs/ARCHITECTURE.md, docs/IMPLEMENTATION_STATUS.md, docs/COMPETITIVE_RESEARCH.md, docs/THIRD_PARTY_LICENSES.md, docs/TEST_PLAN.md and docs/PRIVACY.md. Add LICENSE only after owner approval. Keep docs synchronized with implementation.

## 11. Staged delivery
Stage 1: repository inspection, architecture decision, Android project foundation, design system skeleton and CI/build setup. Verify build and tests.
Stage 2: navigation, home, localization, themes, About and settings.
Stage 3: domain resistor decoding and calculators with comprehensive tests.
Stage 4: camera/gallery acquisition and resilient image intake for both independent workflows.
Stage 5: image preprocessing, ROI editor and multi-resistor detection.
Stage 6: axial bands, SMD/OCR and result reconciliation.
Stage 7: Board Intelligence and optional reference lookup.
Stage 8: history, sessions, export and backup.
Stage 9: profiling, accessibility, image robustness and validation.
Stage 10: release preparation, APK/AAB, documentation and release notes.
Stages may be subdivided but not skipped. Do not require repeated user confirmations for already documented decisions. Update docs/IMPLEMENTATION_STATUS.md with evidence, pending and blocked work at every stage. Do not start the next stage until the current stage passes its acceptance criteria.

## 12. First action
Inspect repository once, preserve existing work, record actual state, then create/update the requirements and architecture/status docs and begin Stage 1. No endless Stage 0. No claims of completion without evidence.
