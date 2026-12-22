# Spec Kit Analysis — Baseline Gap Review

**Reviewed:** 2026-12-22  
**Branch:** `facemate/initial-setup`  
**Baseline commit before Spec Kit docs:** `b4b90643d4e487fafe65c6bdbaf0aa47c1311bbe`

## Findings

### A-01 — Face enrollment is a manual external-camera photo action
The current `FaceMateOwnerScreen.kt` uses Android `TakePicturePreview` for a user-triggered photo. It does not provide an in-app live camera preview or a continuous bounded recognition session. This falls short of the approved live/foreground greeting experience. The current manual flow must not be represented as automatic recognition.

### A-02 — Recognition threshold is not calibrated
The current owner screen contains a hard-coded `OWNER_MATCH_THRESHOLD = 0.62f`. No evidence in the inspected source establishes that this threshold is calibrated for the selected SFace model, camera conditions, or a representative same-owner/different-person evaluation set. It must not be treated as production-ready. Add a calibration protocol and tests; uncertain results must fail silently.

### A-03 — Enrollment/profile lifecycle is only partially covered
The inspected source encrypts the display name and embedding using AES-GCM and an Android Keystore key, and has a delete path. The current UI exposes a name field, enroll/replace, manual check toggle, preview check, and delete. The review did not find dedicated FaceMate owner lifecycle host tests. Verify backup exclusion, key invalidation behavior, persistence, deletion, and all failure paths before calling this production-ready.

### A-04 — Face permission and camera lifecycle are not implemented as specified
The inspected Android manifest does not declare CAMERA or RECORD_AUDIO. The current external camera intent is user-visible, but does not implement the planned in-app CameraX/Camera2 preview, runtime permission/consent flow, or lifecycle-bound camera stream. The version catalog contains no CameraX entries. Add a supported camera implementation only after checking repository constraints and Android minimum SDK.

### A-05 — Voice recognition feature is not implemented
The voice contract document explicitly states there is no AudioRecord capture, speaker embedding, voice enrollment, model catalogue, or voice model download manager. The current source audit found no CameraX dependencies and no FaceMate voice implementation. The three candidate speaker models remain candidates, not verified shipping assets. Do not expose fake options.

### A-06 — Existing gallery must be regression-tested
The FaceMate CI workflow runs common Android host tests and builds the universal debug APK. It does not run physical-device camera/microphone tests. Existing gallery regression coverage must be retained and the relevant suite must be run after each substantial integration.

## Consistency result

- The feature spec and constitution agree on opt-in, owner-only, local, foreground-only, convenience-only recognition.
- The current implementation is behind the approved feature spec in face capture/lifecycle and does not yet implement voice recognition.
- The UI flow document is a target behavior contract; it is not a statement that the buttons/screens already exist.
- The build workflow is a debug verification path only. It does not publish releases.

## Required implementation order

1. Complete source and model/license audit; add owner-profile lifecycle tests and backup exclusion verification.
2. Implement visible in-app camera enrollment and bounded foreground face recognition; remove reliance on uncalibrated hard-coded threshold.
3. Run owner matching evaluation and tests; only greet on a validated high-confidence match.
4. Implement separately consented voice capture and model-specific pipeline.
5. Validate exact model files, licenses, checksums, preprocessing, ONNX inference, and Android device performance before exposing model choices.
6. Complete UI actions, accessibility, gallery regression, APK inspection, and physical-device checks.
7. Run converge and repeat until all acceptance criteria are satisfied.

## Tooling limitation recorded honestly

The GitHub repository connector can commit repository files and inspect GitHub Actions, but it does not provide a local shell/Gradle runtime or an interactive coding-agent session. The Spec Kit constitution/spec/plan/tasks/checklist and agent instruction files are now in the repository. The Specify CLI and interactive `/speckit.*` agent skills have not been executed from this connector. GitHub Actions is available for actual Android build/test evidence.
