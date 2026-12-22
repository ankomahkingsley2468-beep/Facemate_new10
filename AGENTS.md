# AGENTS.md — FaceMate coding-agent contract

Read `.specify/memory/constitution.md`, `SPEC_KIT.md`, `FACEMATE_PROJECT.md`, `FACEMATE_VOICE_RECOGNITION.md`, and the active feature documents before changing code.

## Product and architecture
- This is an existing ReFra Android gallery fork. Upgrade it; never replace it with a new project.
- Use Kotlin, Jetpack Compose, current Gradle conventions, and existing YuNet/SFace/ONNX components where suitable.
- Android applicationId is `com.facemate.app`. Keep internal Kotlin namespaces if needed for compatibility.
- Preserve existing gallery functions and Apache-2.0 notices.

## Mandatory privacy and safety rules
- Face and voice recognition are separate optional features; both require clear opt-in and relevant Android permission.
- Enroll only the consenting device owner in a visible flow. Never identify/profile other people or automatically enroll from gallery photos.
- No background or continuous camera/microphone capture. Stop capture on app background, lock, stop, or disable.
- Store only minimum encrypted local templates and display name. Delete temporary raw captures promptly. No biometric data in Git, logs, cloud, or analytics.
- Recognition is a convenience greeting only, never authentication or access control. Fail silently/neutral when uncertain.
- Do not ship fake model choices, placeholder downloads, inert controls, or arbitrary unvalidated thresholds.

## Workflow
Use GitHub Spec Kit stages for every substantial change: constitution → specify → clarify → plan → checklist → tasks → analyze → implement → converge. Keep artifacts under `specs/` and `.specify/`. Analyze before implementation and converge after. Mark a task complete only with committed code and test evidence.

## Verification and delivery
Run targeted tests, host tests, regression tests, lint/format, Android build, APK inspection, and physical-device tests where required. Report exact commands and results. CI host tests do not prove hardware behavior. Work only on `facemate/initial-setup` or an explicitly approved feature branch. Never modify/merge `main` or publish a release without separate explicit approval.
