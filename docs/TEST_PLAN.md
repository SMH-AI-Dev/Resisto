# Resisto Test Plan

## Image acquisition
- [ ] Camera capture in Resistor Scanner.
- [ ] Gallery import in Resistor Scanner.
- [ ] Camera capture in Board & Component Analysis.
- [ ] Gallery import in Board & Component Analysis.
- [ ] Multiple images, add/replace/reorder/remove and session recovery.

## Robustness matrix
- [ ] EXIF rotation and mirrored images.
- [ ] Perspective/oblique angle and varied distance.
- [ ] Low/mixed light, glare, shadows and overexposure.
- [ ] Blur, occlusion, clutter and tiny components.
- [ ] Large high-resolution images and memory pressure.
- [ ] Corrupt/unsupported files, cancellation and permission revocation.
- [ ] Partial success when one candidate is unreadable.
- [ ] Crop, rotate, perspective adjustment, ROI and manual correction without retake.

## Domain correctness
- [ ] IEC 60062 3/4/5/6-band decoding.
- [ ] Tolerance and multiplier edge cases.
- [ ] SMD 3/4 digit, R notation and EIA-96.
- [ ] Ohm's law, power, series/parallel and voltage divider.
- [ ] Confidence and unresolved states; no fabricated values.

## UX and accessibility
- [ ] Persian RTL and English LTR.
- [ ] Light/dark themes and font scaling.
- [ ] Reduced-motion settings.
- [ ] Screen reader labels, touch targets and contrast.
- [ ] Loading, empty, partial, permission and error states.

Record device, Android version, sample provenance, expected result, actual result and issue ID for each executed test. Do not mark unchecked tests as passed.