# Implementation Plan: FaceMate Owner Experience

## 1. Existing system

- Android Kotlin/Jetpack Compose project forked from ReFra.
- Main modules: `:app:androidApp` and `:app:commonApp`.
- Existing face-related pipeline includes YuNet detection, SFace embeddings, model management, and gallery people grouping. Audit APIs and licensing before reuse.
- ONNX Runtime is already present in the repository; validate the exact dependency/version and Android execution path before adding anything.
- CI workflow: `.github/workflows/facemate-ci.yml`, triggered on `facemate/**`, runs common Android host tests and builds `:app:androidApp:assembleUniversalWithMLDebug`.
- Do not dispatch `stable.yml` because it contains release/publishing steps.

## 2. Architectural decisions

### Face flow
1. Compose UI owns consent, setup, status, and profile controls.
2. Android permission/lifecycle boundary owns camera access and foreground state.
3. Existing face detection/embedding code is reused only after confirming its API, model, and license suitability.
4. A domain service handles quality gates, normalized embeddings, calibrated matching, and neutral no-match behavior.
5. A repository persists the owner display name and encrypted template in app-private storage.
6. Recognition runs on a bounded background dispatcher and is cancelled when lifecycle/consent requires.
7. Face greeting is never an authentication decision.

### Voice flow
1. Independent consent and RECORD_AUDIO permission.
2. Foreground lifecycle owner manages short AudioRecord sessions and immediate release.
3. Mono PCM is resampled to 16 kHz; implement tested model-specific preprocessing (including VAD and filterbanks where required).
4. ONNX Runtime performs inference off the main thread.
5. Each model has a pinned manifest: immutable revision, exact file URL, bytes, SHA-256, model/license attribution, input tensor contract, output dimension, and smoke-test provenance.
6. Model-specific embeddings are normalized and stored encrypted; never compare across model spaces.
7. Optional models download to app-private temporary files, validate size/hash, then atomically activate.
8. No raw voice audio is retained after processing.

## 3. Candidate voice models (not yet approved for shipping)

- Default: WeSpeaker ResNet34-LM.
- Optional: WeSpeaker ECAPA-TDNN512-LM.
- Optional: 3D-Speaker CAM++.
- Before exposing any option, verify immutable model revision, actual Android ONNX compatibility, exact checksum and size, input/output contract, weight license and attribution, and same/different-speaker smoke tests. A code repository license does not establish model-weight license.
- If a candidate fails any gate, do not fake the option or silently substitute ASR/TTS.

## 4. Data and privacy

- Local owner profile: display name, template version, model identifier, encrypted embedding/template, creation/update metadata, and consent state.
- No raw face image or raw audio in durable storage.
- No cloud API, analytics event, crash log, or diagnostic payload may contain biometrics or personal media.
- Use Android Keystore-backed key management; define safe behavior for key invalidation and profile reset.
- Deletion must remove persisted templates and transient cache material.

## 5. Delivery sequence

1. Audit source, app identity, permissions, existing face APIs, model provenance, and CI.
2. Finish identity and owner profile storage/control tests.
3. Complete visible face enrollment and quality gates.
4. Complete foreground face recognition and calibrated greeting.
5. Complete voice consent, capture lifecycle, preprocessing, and profile lifecycle.
6. Validate and integrate default speaker model.
7. Validate and integrate optional models/download manager.
8. Build all settings and error states; verify every button action.
9. Run unit/host tests, instrumentation tests, lint, regression, universal APK build.
10. Inspect APK metadata/permissions/assets/signing and document hardware-only checks.
11. Converge until all acceptance criteria are implemented or a concrete external blocker is documented.

## 6. Risks and mitigations

- Existing face grouping may not support owner verification: inspect interfaces; add isolated domain layer only if necessary.
- Face/voice false matches: collect representative test data with consent, calibrate thresholds, fail silent on uncertainty.
- Model license/provenance uncertainty: block UI exposure until resolved.
- Large ML assets may inflate APK: default assets only in base package; optional models on demand; inspect artifact size.
- Permission/lifecycle edge cases: test deny, revoke, background, lock, process death, and feature disable.
- Hardware limitations: CI host tests do not prove camera/microphone behavior; require physical device verification.
- Upstream regression: run existing test suite and preserve original gallery flows.

## 7. Verification commands

Use repository Gradle wrapper and workflow as authoritative. CI currently runs:
```bash
./gradlew --no-daemon --max-workers=2 --no-configuration-cache --stacktrace --console=plain :app:commonApp:testAndroidHostTest
./gradlew --no-daemon --max-workers=2 --no-configuration-cache --stacktrace --info --console=plain :app:androidApp:assembleUniversalWithMLDebug
```
Add relevant targeted tests and Android instrumentation tasks after source audit. Record exact command and CI run URL/status for every claimed result.
