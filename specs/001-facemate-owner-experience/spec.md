# Feature Specification: FaceMate Owner Experience

**Feature ID:** 001  
**Status:** Approved scope; implementation in progress  
**Target:** Existing Android application, package `com.facemate.app`

## 1. Problem and outcome

FaceMate must remain a capable local Android gallery while adding an optional welcome experience that can recognize the consenting device owner and greet them by their chosen display name. The experience must be real, private, transparent, and safe. Existing ReFra people grouping is not equivalent to owner recognition.

## 2. Users and goals

- Device owner: explicitly enroll their own face and optional voice, enable/disable recognition, choose a greeting name, test, re-enrol, and delete their profile.
- Gallery user who declines: continue using the gallery normally with no repeated permission prompts or recognition attempts.
- User with uncertain/no match: see a neutral state; FaceMate must not guess a name.

## 3. Functional requirements

### FR-01 Existing gallery preservation
All existing gallery features remain available and functional, including media permissions, albums, timeline, viewer, editor, vault, people grouping, and existing provider/backup behavior. FaceMate additions must not replace or regress them.

### FR-02 FaceMate identity
The installed Android applicationId is `com.facemate.app`; app label and launcher identity display FaceMate. Retain internal namespaces where required for source compatibility.

### FR-03 Owner setup and consent
Provide a clear first-run welcome/setup surface explaining local processing and the exact permissions requested. Enrollment is opt-in. No camera or microphone capture occurs before the user enables the corresponding feature and grants permission.

### FR-04 Owner face enrollment
Provide a visible guided camera flow for the device owner to capture their own face. Validate usable capture quality, run the existing suitable on-device face pipeline, and create a local owner profile. Do not silently enroll from gallery photos or infer identities from the media library.

### FR-05 Local face profile
Store only the minimum required display name and face template/embedding in app-private storage, encrypted with Android Keystore-backed protection where practical. Do not persist raw enrollment photos unless an explicitly approved and documented requirement demands it. Never upload the profile.

### FR-06 Owner greeting
When enabled and permission is available, perform a bounded recognition attempt during a visible foreground app session. A greeting is permitted only after a calibrated match above a validated threshold. If there is no profile, no permission, no face, poor quality, multiple faces, a different person, or uncertainty, continue to the gallery without naming anyone. No background or continuous surveillance.

### FR-07 Profile controls
Provide working controls to enable/disable greeting, edit display name, enroll/re-enroll, test the current profile, and permanently delete it. Confirm destructive deletion and reflect the real persisted state.

### FR-08 Voice identity option
Provide exactly three selectable speaker-recognition models: one default model available without optional download and two genuine downloadable models. The models must be speaker-embedding models, not speech-to-text or text-to-speech. Model identity, license, provenance, immutable revision, size, checksum, input/output contract, install/remove, and initialization must be verified before the model is presented as available.

### FR-09 Voice consent and lifecycle
Voice recognition is separately opt-in. Explain microphone use and request RECORD_AUDIO only after opt-in. After consent and permission, allow a short, bounded foreground-only recognition session; show a clear listening indicator and stop/release AudioRecord immediately on background, lock, stop, or disable. No background listening or raw audio retention.

### FR-10 Voice enrollment and matching
Enroll only the consenting owner with several short utterances in a visible flow. Store encrypted model-specific embeddings and chosen name; delete temporary audio promptly. Compare only embeddings from the same model space. Switching models requires re-enrollment or a separately enrolled model-specific template. Greet only on calibrated confidence; otherwise remain silent/neutral.

### FR-11 Model management
For optional voice models, provide real download progress, cancel, retry, integrity validation, atomic activation, initialization status, and removal. Handle offline/network loss, low storage, cancellation, corrupt files, and checksum mismatch. Never claim installation before verification and successful ONNX session initialization.

### FR-12 Settings and transparency
Show whether face/voice features are enabled, which permissions are granted, which model is active, whether a profile exists, and the actual state of downloads/listening. Include privacy explanation and deletion controls.

### FR-13 Accessibility and usability
Use clear labels, meaningful icons, readable contrast, responsive layouts, TalkBack descriptions, loading/error/empty states, and confirmation for destructive actions. No control may be decorative or inert.

### FR-14 Compatibility and integrity
Preserve the upstream Apache-2.0 LICENSE, copyright/SPDX notices, third-party attributions, and existing app behavior. Keep secrets and personal biometric data out of source control.

## 4. Non-functional requirements

- Local-first: face and voice enrollment, templates, and matching work offline after required assets/models are installed.
- Privacy: no biometric profile or raw media is sent to a server.
- Performance: bounded capture and inference; never block the UI thread; cancel work on lifecycle changes.
- Reliability: permission denial, no match, model failure, corrupt data, storage exhaustion, and app restart must fail safely.
- Security: encrypted local templates; no use as authentication or access control.
- Compatibility: use current repository architecture and supported Android versions; avoid unnecessary dependency churn.
- Maintainability: tests, documented model manifests, pinned assets, and small reviewable changes.

## 5. Out of scope

- Identifying or tracking other people.
- Cloud face/voice recognition or uploading biometric data.
- Unlocking the gallery, vault, or other protected content using face/voice matching.
- Background or always-on camera/microphone capture.
- Replacing the ReFra gallery or removing its existing features.
- Publishing a release or merging to main without separate approval.

## 6. Acceptance criteria

1. Fresh install opens the gallery normally; no capture before explicit opt-in and permission.
2. Permission denial does not break gallery access or create repeated prompt loops.
3. Owner can enroll face in a visible camera flow; profile persists across process restart and is encrypted at rest.
4. A valid owner match can greet the enrolled display name; uncertain/different/no-face/multiple-face cases never guess.
5. Recognition is bounded, foreground-only, and stops on background/lock/disable.
6. Owner can disable, test, re-enroll, and permanently delete face profile; controls reflect actual state.
7. Voice is independently opt-in and follows microphone lifecycle constraints.
8. Exactly three verified speaker models are selectable; two optional downloads work end-to-end and default is locally available.
9. Model checksum/license/input-output verification and same-speaker/different-speaker tests pass before UI exposure.
10. Model switching cannot compare embeddings from different embedding spaces.
11. Gallery regression tests pass; existing gallery features remain accessible.
12. CI builds the universal debug APK and uploads a clearly labelled debug artifact; no release workflow is invoked.
13. APK inspection confirms package ID, permissions, assets, version, and debug/release signing state.
14. Hardware-dependent camera/microphone/model checks are run on a physical Android device or explicitly reported as outstanding.
