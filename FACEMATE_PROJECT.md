# FaceMate project setup

FaceMate is a user-facing fork of ReFra. The upstream gallery remains the foundation; this file records the first project-specific decisions so later changes can be reviewed independently.

## Upstream and licence

- Upstream: https://github.com/IacobIonut01/ReFra
- Upstream project: ReFra, an Android media gallery built with Kotlin and Jetpack Compose.
- Licence: Apache License 2.0. Keep the root `LICENSE`, existing copyright/SPDX headers, and all third-party notices. Add prominent modification notices to files that are changed. Do not imply that the upstream ReFra authors endorse FaceMate.
- The upstream tree currently has no root `NOTICE` file. Re-check third-party notices and dependency licences before distributing a build.

## Confirmed baseline

- Android application module: `:app:androidApp`.
- Shared Android application code/resources: `:app:commonApp`.
- Existing application ID: `com.dot.gallery` (must be deliberately changed before a public FaceMate release).
- Existing app label, launcher aliases, icons, signing setup, product flavors, and release workflow are ReFra-specific and must be audited before changing them.
- The source already contains an on-device face pipeline: YuNet face detection, SFace face embeddings, model-management/download support, and a people-grouping feature. This is a gallery people-grouping feature, not a secure owner-authentication system.
- Existing face model assets and face-grouping logic should be reused only where their interfaces and licence/model terms are suitable. Do not create a second competing face pipeline without a technical reason.

## FaceMate product boundary

FaceMate adds an optional, owner-controlled welcome experience to the gallery:

1. The device owner explicitly opts in and enrolls their own face and display name.
2. Enrollment is performed locally on the device with a clear camera permission explanation and visible camera-use state.
3. On a later app launch, the app may perform a local match for the enrolled owner and greet them by their chosen name.
4. If the owner has not enrolled, denies permission, disables the feature, or matching is uncertain, the app opens normally without guessing a person's identity.
5. The owner can review, disable, and permanently delete the local face profile at any time.

### Privacy and security requirements

- Face images, face embeddings/templates, and the enrolled name stay in app-private local storage. Never commit them to Git or send them to a cloud service.
- Do not identify, label, or build profiles for other people in photos or camera view. The greeting feature is limited to the consenting device owner.
- Do not run the camera secretly or continuously in the background. Camera use must be initiated by a visible app flow and indicated to the user.
- Treat face matching as a convenience greeting only. It is not proof of identity and must not unlock private content, authorize payments, or protect the app.
- If a security gate is needed, use Android's system authentication APIs (for example, BiometricPrompt/device credential) rather than the custom greeting matcher.
- Store the minimum data needed, protect it with Android Keystore-backed encryption where practical, and provide a clear delete/reset path.
- Do not store raw enrollment photos after feature extraction unless a documented, user-visible reason requires it.

## Initial implementation sequence

1. **Baseline audit** — record current ReFra build variants, app identity, launcher labels/icons, signing inputs, model licences, permissions, and CI workflow requirements.
2. **FaceMate identity** — set the display name and package identity in a dedicated development branch; retain the upstream attribution and preserve the existing gallery behavior.
3. **Owner welcome settings** — add opt-in, display-name entry, enrollment guidance, camera permission handling, and disable/delete controls.
4. **Local owner enrollment** — add a dedicated local profile store and an enrollment flow that uses only the device owner's explicit capture.
5. **Launch greeting** — run a bounded, visible, local match when the owner enables it; use confidence thresholds and a no-match fallback.
6. **Gallery regression** — keep ReFra gallery features intact and add tests for the new profile lifecycle and failure cases.
7. **Build and review** — run formatting, unit/host tests, lint, and the appropriate Android build variants; inspect merged manifest permissions and packaged model assets.
8. **Release readiness** — verify signing and artifact provenance separately. Do not publish a release or overwrite upstream/main without explicit approval.

## Working rules

- All FaceMate work starts on a feature branch, not `main`.
- Keep changes small and reviewable; do not replace ReFra wholesale.
- Never add signing keys, passwords, personal photos, face templates, or private tokens to the repository.
- A successful source edit is not the same as a successful build. Report test/build results only after they have actually run.

## FaceMate implementation status

- The development branch is `facemate/initial-setup`; the default `main` branch has not been changed.
- Android application ID: `com.facemate.app`. The existing `com.dot.gallery` Kotlin namespaces are intentionally retained so internal ReFra source references and generated resources continue to resolve.
- Android and Compose application labels are now `FaceMate`; APK output naming uses the FaceMate brand.
- Media-provider authorities now use the FaceMate application ID namespace.
- A dedicated `.github/workflows/facemate-ci.yml` workflow builds a universal debug APK with the ML models bundled and runs the common Android host tests. It does not create a release, upload to Google Play, or require release signing secrets.
- The original `stable.yml` workflow is not to be dispatched during FaceMate development because it contains release and Google Play publishing steps.
- The first CI attempt exposed an obsolete Android SDK package request (`tools`) in the new workflow. The workflow was corrected to request `platform-tools`; a new run must confirm that the correction works.
- No FaceMate owner enrollment, camera capture, encrypted owner-profile lifecycle, or owner-only greeting has been implemented yet. Existing ReFra People grouping is not a substitute for that feature. These are required implementation stages, not completed functionality.
- No APK has yet been built or verified. Do not describe the project as complete until the owner feature, regression tests, successful CI build, and APK inspection are finished.
