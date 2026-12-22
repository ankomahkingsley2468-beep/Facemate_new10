# FaceMate Implementation Tasks

Tasks are ordered by dependency. Do not mark complete without a commit and test evidence.

## Phase 0 — Baseline and spec gates
- [x] T000 Add project constitution and repository AI instructions.
- [x] T001 Record approved FaceMate scope, privacy boundaries, and current CI workflow.
- [x] T002 Audit current branch diff and confirm exact status of identity, owner profile, face helper, and tests (see analysis.md).
- [x] T003 Run baseline consistency analysis across spec, plan, tasks, and constitution; record gaps in analysis.md. (The interactive Spec Kit agent command remains unrun.)

## Phase 1 — Face profile and enrollment
- [ ] T010 Verify existing face detector/embedding APIs, model provenance, licenses, and input/output contracts.
- [ ] T011 Verify owner profile encryption, key lifecycle, serialization, and backup exclusion.
- [ ] T012 Implement visible camera enrollment with explicit opt-in, permission handling, and quality checks.
- [ ] T013 Add owner-only face template creation; prohibit automatic enrollment from gallery media.
- [ ] T014 Implement enable/disable, display-name edit, re-enrol, test, and permanent-delete controls.
- [ ] T015 Add tests for consent, permission denial/revocation, persistence, deletion, invalid capture, and key invalidation.

## Phase 2 — Foreground face greeting
- [ ] T020 Implement bounded foreground-only recognition and lifecycle cancellation.
- [ ] T021 Calibrate match threshold with same-owner and non-owner test samples; define fail-silent behavior.
- [ ] T022 Implement greeting only on a confident owner match; neutral no-match fallback.
- [ ] T023 Add tests for no face, multiple faces, low quality, different person, uncertain score, app background/lock, and process restart.

## Phase 3 — Voice recognition foundation
- [ ] T030 Add separate voice consent and microphone permission flow.
- [ ] T031 Implement foreground-only AudioRecord capture, visible listening state, and immediate lifecycle release.
- [ ] T032 Implement tested PCM resampling, VAD, and model-specific filterbank preprocessing.
- [ ] T033 Implement encrypted model-specific voice profile lifecycle and temporary audio deletion.
- [ ] T034 Add tests for permission denial, silence/noise/clipping, lifecycle stop, and model-space isolation.

## Phase 4 — Speaker model catalogue
- [ ] T040 Audit ONNX Runtime Android compatibility and model manifest design.
- [ ] T041 Pin and verify default WeSpeaker ResNet34-LM model revision, license, bytes, SHA-256, input/output contract, and Android smoke test.
- [ ] T042 Implement default speaker model inference and calibrated same/different-speaker test.
- [ ] T043 Pin and verify WeSpeaker ECAPA-TDNN512-LM optional model.
- [ ] T044 Pin and verify 3D-Speaker CAM++ optional model.
- [ ] T045 Implement secure optional model downloads, progress, cancel, retry, checksum, atomic install, initialization, and remove.
- [ ] T046 Implement exactly three model choices; block invalid/unverified models from UI.
- [ ] T047 Add model switch/re-enrollment safeguards and offline recognition tests.

## Phase 5 — Complete UI and integration
- [ ] T050 Audit every screen, button, dialog, permission prompt, loading/error/empty state against spec.
- [ ] T051 Implement FaceMate welcome, home/settings, face enrollment, voice enrollment, model management, and profile controls.
- [ ] T052 Add accessibility labels, TalkBack semantics, responsive layouts, and destructive-action confirmations.
- [ ] T053 Verify no decorative/inert controls; add UI tests for every action.
- [ ] T054 Run gallery regression tests for albums, timeline, viewer, editor, vault, people grouping, and providers.

## Phase 6 — Build and delivery verification
- [ ] T060 Run targeted unit/host tests, full common host suite, lint/format, and instrumentation tests.
- [ ] T061 Build universal FaceMate debug APK via facemate CI.
- [ ] T062 Inspect APK package ID, version, manifest permissions, bundled model assets, size, and signing certificate/state.
- [ ] T063 Perform physical Android camera/microphone and model inference tests; record device/OS and results.
- [ ] T064 Run Spec Kit converge; append and complete any remaining tasks until no known implementation gaps remain.
- [ ] T065 Produce factual completion report and provide debug artifact only after verified upload. No release publish or main merge.
