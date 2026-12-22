# FaceMate UI and Button Behavior Contract

These are the required user-facing screens and real actions. The mockup/design is not proof that a control is implemented; each item must be verified in the running APK.

## 1. Gallery home
- Keep the existing ReFra gallery home, timeline, albums, viewer, editor, vault, and navigation.
- Add a clearly labelled FaceMate welcome/settings entry without hiding existing gallery functions.
- Tapping the FaceMate entry opens Owner Welcome & Privacy.

## 2. Owner Welcome & Privacy
- Explain: face/voice features are optional; processing is local; only the device owner may enroll; matching is not a security lock.
- **Set up face greeting**: opens face setup and asks for camera permission only after opt-in.
- **Set up voice greeting**: opens voice setup and asks for microphone permission only after opt-in.
- **Not now**: closes setup and returns to gallery; no permission prompt or capture.
- **Privacy details**: opens a readable explanation of stored data and delete controls.

## 3. Face enrollment
- Show live camera preview, camera-use indicator, short capture guidance, and a visible cancel action.
- **Capture / Enroll me**: captures a short owner sample, checks exactly one usable face, computes a local template, encrypts and saves it.
- **Retake**: discards the temporary sample and returns to preview.
- **Cancel**: stops camera immediately and returns without changing the saved profile.
- **Save profile**: persists the preferred greeting name and encrypted template; show success only after storage confirms.
- Reject empty name, no face, multiple faces, poor-quality sample, model failure, and storage/key errors with actionable messages.

## 4. Face greeting settings
- Show profile status, preferred name, and feature enabled state.
- **Enable greeting**: enables bounded foreground recognition only after consent and permission.
- **Disable greeting**: stops camera use and future checks immediately.
- **Test recognition**: performs one bounded foreground check and reports match/no-match without granting access.
- **Change name**: validates and saves the greeting name.
- **Re-enrol**: launches the visible enrollment flow and replaces the old template only after successful save.
- **Delete profile**: asks for confirmation, deletes encrypted template/key and disables greeting; return to empty state.
- **Back**: returns to gallery.

## 5. Voice enrollment and model settings
- Explain microphone use and that recognition is not transcription.
- Exactly three actual speaker embedding models; identify default and optional downloads honestly.
- **Enable voice greeting**: asks for RECORD_AUDIO permission after opt-in.
- **Enroll voice**: records several short prompted utterances in a visible foreground session, computes model-specific embeddings, encrypts and saves.
- **Download**: shows real progress and validates byte count, SHA-256, license/provenance, and ONNX initialization before marking installed.
- **Cancel download**: stops transfer and removes incomplete temporary file.
- **Retry**: retries a failed download without losing an existing valid profile.
- **Select model**: only allows a verified installed model; changing model requires that model's own enrollment.
- **Remove model**: disables it and removes its files only after confirming it is not required by the active profile; explain re-enrollment where needed.
- **Test voice match**: short bounded foreground session, visible microphone indicator, and neutral no-match response.
- **Delete voice profile**: confirmation then permanent local template deletion.
- **Disable voice greeting**: immediately stops microphone and any active session.

## 6. Shared interaction rules
- Every button must be wired to a real operation.
- Show loading/progress and disable conflicting controls while busy.
- Success is shown only after the operation returns success.
- Permission denied, network loss, low storage, checksum mismatch, corrupt model, model initialization failure, and lifecycle cancellation each have distinct truthful states.
- Use accessible labels, touch targets, TalkBack semantics, and confirmations for destructive actions.
- Never expose a greeting name when confidence is uncertain.
