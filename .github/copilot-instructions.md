# Repository-wide AI coding instructions

Before editing, read:
- `.specify/memory/constitution.md` (mandatory project rules)
- `FACEMATE_PROJECT.md` (product boundary and existing decisions)
- `FACEMATE_VOICE_RECOGNITION.md` (speaker recognition contract)
- The active feature's `spec.md`, `plan.md`, `tasks.md`, and checklists under `specs/001-facemate-owner-experience/`.

This repository is an existing ReFra Android gallery fork being upgraded to FaceMate. Do not rebuild it from scratch. Preserve gallery features, upstream Apache-2.0 license and notices, and repository conventions.

Non-negotiable constraints:
- applicationId: `com.facemate.app`.
- Work only on `facemate/initial-setup` (or a specifically approved feature branch); never modify/merge `main`.
- Do not publish releases or deploy production without separate explicit approval.
- Face greeting is opt-in, local, owner-only, visible, bounded, foreground-only, and convenience-only; it is not authentication.
- Do not identify or profile other people. No raw face/voice data or embeddings in Git or cloud.
- Use Keystore-backed encryption for local biometric templates where practical; provide disable, re-enrol, and permanent deletion.
- Do not fake model choices or buttons. Speaker recognition must use real speaker-embedding models, not ASR/TTS.
- Never claim tests/builds/device checks passed without reading their actual results.

Workflow for substantial changes:
1. Specify outcomes and measurable acceptance criteria.
2. Clarify privacy, permissions, lifecycle, failure modes, and compatibility.
3. Plan architecture and dependency/model provenance.
4. Create requirements checklists and ordered tasks.
5. Analyze cross-document consistency before implementation.
6. Implement in small task groups.
7. Run tests, inspect failures, fix, and rerun.
8. Converge against the spec; add missing tasks and repeat.
9. Report exact commits, test evidence, build/artifact state, and remaining physical-device checks.

Use Kotlin/Compose and existing Gradle/ONNX/YuNet/SFace infrastructure where suitable. Keep expensive work off the UI thread and follow lifecycle cancellation. Preserve all unrelated gallery behavior.
