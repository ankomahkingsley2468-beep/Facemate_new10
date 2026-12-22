# FaceMate Constitution

Version: 1.0.0
Status: Ratified by the project owner through the approved FaceMate blueprint.
Applies to every feature, bug fix, refactor, test, build, and release-preparation change.

## 1. Preserve the existing product
FaceMate is an upgrade to the existing ReFra Android gallery, not a rewrite. Preserve working gallery behavior, media access, albums, viewer, editor, vault, people grouping, backup/provider integrations, and upstream architecture unless a specific approved requirement demands a change. Prefer small, reviewable changes.

## 2. Product identity and compatibility
- Android applicationId must remain `com.facemate.app`.
- Keep the existing Kotlin namespace where needed for source compatibility.
- Keep FaceMate labels, launcher assets, and branding consistent.
- Do not change package identity, signing configuration, versioning, or update compatibility without an explicit documented reason and owner approval.
- Never commit signing keys, passwords, private photos, face templates, voice recordings, biometric embeddings, access tokens, or other secrets.

## 3. Consent, privacy, and biometrics
- Face recognition is an optional, local convenience greeting for the consenting device owner only.
- Do not identify, name, profile, track, or infer the identity of other people in images or camera view.
- Explain camera and microphone use before requesting permission. No capture before opt-in and permission.
- Camera and microphone activity must be visible, bounded, foreground-only, and stopped immediately when the feature is disabled or the app leaves the foreground.
- Store only the minimum required biometric templates/embeddings and display name in app-private storage, protected with Android Keystore-backed encryption where practical.
- Delete temporary raw captures promptly. Provide clear disable, re-enrol, and permanent-delete controls.
- Never upload biometric data or raw captures. Never commit them to Git.
- A face or voice match is not authentication. It must never unlock private content or authorize sensitive actions. Use Android BiometricPrompt/device credential for actual security gates.
- If confidence is uncertain, do not guess or greet by name.

## 4. Honest feature behavior
- No decorative or inert buttons. Every visible control must perform a real operation and expose loading, success, failure, cancellation, and unavailable states truthfully.
- Never label face detection, a photo preview, face grouping, speech-to-text, or text-to-speech as owner recognition or speaker recognition.
- Optional model choices must point to real, validated models with pinned revision, provenance, checksum, input/output contract, and applicable license/attribution.
- Never claim a feature, test, build, device check, artifact, or release is complete unless evidence confirms it.

## 5. Engineering quality
- Kotlin, Jetpack Compose, existing Gradle convention plugins, and established repository patterns are the default.
- Reuse existing YuNet/SFace face pipeline and ONNX Runtime where technically appropriate; do not add competing pipelines without documented justification.
- Keep inference off the UI thread, use bounded buffers, handle lifecycle cancellation, and avoid blocking the main thread.
- Add unit/host tests for business logic, persistence, encryption boundaries, model integrity, preprocessing, confidence behavior, and failure paths.
- Add Android instrumentation/device tests for camera, microphone, permissions, lifecycle, and real inference wherever feasible.
- Run the narrow relevant tests first, then regression tests, lint/format checks, and the required Android build. Fix failures and rerun affected checks.
- Protect existing upstream license headers, Apache-2.0 LICENSE, third-party notices, and add modification notices where required. Do not imply upstream endorsement.

## 6. Delivery and branch governance
- All work occurs on `facemate/initial-setup` or a separately approved FaceMate feature branch.
- Never commit to, merge into, or modify `main`.
- Never publish a GitHub Release, Play Store release, or production release artifact without separate explicit approval.
- Debug CI artifacts may be prepared for owner review; clearly label them debug and unsigned unless verified otherwise.
- Preserve the owner’s approved package ID and all release-signing/update constraints.
- Keep a factual change log with commit IDs, test commands/results, build status, artifact names, and unresolved device-only checks.

## 7. Required spec-driven workflow
For each substantial feature, follow the GitHub Spec Kit lifecycle:
1. Constitution (this file; update only with explicit rationale)
2. Specify user outcomes and acceptance criteria
3. Clarify ambiguity and record decisions
4. Plan architecture, data, privacy, permissions, dependencies, and migration
5. Generate quality checklists
6. Generate dependency-ordered tasks
7. Analyze spec/plan/tasks consistency
8. Implement tasks in order
9. Converge against the spec, append gaps, implement them, and repeat until no known gaps remain

Do not skip quality gates for biometric, permission, lifecycle, storage, or release-sensitive work. The checklist is a requirements-quality review, not proof that implementation is complete.

## 8. Definition of done
A feature is done only when its acceptance criteria are met in code, automated tests pass, regression checks pass, Android build succeeds, permissions and packaged assets are inspected, and any hardware-only limitations are explicitly recorded. The app is done only when the full approved FaceMate scope is implemented and verified. A running CI job or source commit is not a completed APK.
