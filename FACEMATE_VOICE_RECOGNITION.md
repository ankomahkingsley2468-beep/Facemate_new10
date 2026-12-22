# FaceMate voice identity — implementation contract

This document is the acceptance contract for the voice feature. It is not a claim that the feature is already implemented.

## Required user experience

- Exactly three real, selectable **speaker-recognition** models. No speech-to-text or text-to-speech model may be presented as a speaker model.
- The default model is available without downloading an optional model. The other two have real download/install/remove actions.
- On first enable, explain microphone use and request Android RECORD_AUDIO permission. The user must explicitly enable the feature.
- After consent and permission have been granted, start a short, bounded recognition session automatically when FaceMate enters the foreground. No microphone button is required for normal launch recognition.
- Never record or listen in the background, after the app is no longer visible, or while the feature is disabled. Show a clear in-app microphone/listening indicator.
- Enrol the consenting device owner by recording several short utterances in a visible setup flow. Store only encrypted, model-specific speaker embeddings and the chosen display name; delete temporary audio promptly.
- Compare a fresh utterance against the enrolled profile. Greet only after a calibrated confidence decision; otherwise remain silent and show a neutral no-match state. Do not guess a name.
- Voice matching is a convenience greeting, not authentication and must never unlock the gallery or authorize an action.
- Provide working controls for enable/disable, model selection, download progress/cancel/retry, enrol/re-enrol, test, and delete profile. Every control must invoke a real operation and report its true state.

## Lightweight model shortlist (all actual speaker-embedding models)

These are real ONNX speaker models, not ASR/transcription models. Before exposing any model in the UI, pin the exact immutable model revision, file URL, byte size, SHA-256, input contract, output dimension, and complete license/attribution text in the app's model manifest. Verify the downloaded bytes and run a known same-speaker/different-speaker smoke test on Android.

1. **Default — WeSpeaker ResNet34-LM**: ONNX speaker embedding model; approximately 25.5 MiB in a documented packed export. Use a small CPU-friendly model as the default. Preserve upstream VoxCeleb model-weight attribution/licensing; WeSpeaker's code license must not be mistaken for the model-weight license.
2. **Option 2 — WeSpeaker ECAPA-TDNN512-LM**: official WeSpeaker ONNX runtime model, approximately 24.9 MB; model card identifies CC-BY-4.0 weights and 192-dimensional embeddings. Preserve attribution.
3. **Option 3 — 3D-Speaker CAM++**: ONNX speaker embedding model, approximately 27 MB; 16 kHz audio, 80-bin filterbank input and 192-dimensional embedding; model card identifies Apache-2.0. Verify provenance, immutable revision, checksum, and Android compatibility before shipping.

Model references and technical evidence:
- WeSpeaker runtime models and model-weight licensing: https://wenet-e2e.github.io/wespeaker/pretrained.html
- WeSpeaker ECAPA-TDNN512-LM model card and ONNX size: https://huggingface.co/Wespeaker/wespeaker-ecapa-tdnn512-LM
- CAM++ model card, input contract, size and license: https://huggingface.co/welcomyou/campplus-3dspeaker-200k-onnx

The model shortlist is not yet an approved binary manifest. If a candidate cannot pass integrity, license, input/output, and device tests, do not show a fake button or silently substitute another model.

## Runtime architecture

- Kotlin on Android; use the ONNX Runtime dependency already present in the repository. Keep the audio path native and avoid Python/PyTorch at runtime.
- Capture mono PCM from Android AudioRecord at a supported device rate, resample to 16 kHz, apply voice activity detection, and run a tested 80-bin Kaldi-compatible log-mel filterbank frontend as required by each model.
- Use bounded buffers and short windows; do not save raw recordings. Run inference off the UI thread and close AudioRecord/ONNX sessions on lifecycle stop.
- All three models have distinct embedding spaces. A profile enrolled with one model must not be compared with another model's embeddings. Switching models requires explicit re-enrolment for that model (or separately stored, encrypted embeddings produced by each model during enrolment).
- Use several enrolment utterances and aggregate normalized embeddings. Calibrate the acceptance threshold using held-out same-speaker and different-speaker samples; do not copy an arbitrary cosine threshold from another model.
- Download optional model files over HTTPS to app-private storage, stream progress, validate expected length and SHA-256, write to a temporary file, then atomically activate. Handle cancellation, low storage, network loss, corrupt files, and removal. Never claim a download succeeded until validation and ONNX session initialization succeed.
- Keep the installed app lean: only the default voice model and face-detection/face-embedding assets required for the promised core flow should be in the base package. Optional model variants and heavyweight unrelated ML assets must remain on-demand without breaking existing gallery features.

## Acceptance tests

1. Fresh install: no microphone capture before opt-in and permission.
2. Permission denied: gallery still opens; voice feature explains disabled state without crash or repeated prompt loops.
3. Opted-in launch: short, visible, foreground-only listening starts automatically; no tap required.
4. Registered owner: repeated natural utterances are correctly matched in supported test conditions and greeted by registered name.
5. Different speaker, silence, noise, short utterance, clipped audio, and uncertain score: no false name greeting.
6. Background/lock/stop: microphone is released immediately; no background capture.
7. Each of the exactly three models: download/install/initialize/infer/remove works; checksum mismatch and network failure are handled honestly.
8. Model switch: prevents comparing embeddings from different model spaces and requires correct re-enrolment.
9. Offline after model installation: enrolment and recognition continue without network.
10. Regression: existing gallery, face grouping, albums, viewer, editor, vault, and media permissions continue working.
11. CI: unit tests for audio preprocessing, embedding normalization, profile encryption/lifecycle, thresholds and download integrity; Android build and instrumentation/device tests where hardware is required.
12. Inspect final APK/AAB size, package ID, manifest permissions, model files, and signatures. Do not publish or merge to main without separate approval.

## Current known gap

The current FaceMate owner screen is a camera-photo flow using TakePicturePreview and the existing face helper. It has no AudioRecord capture, voice enrolment, speaker embeddings, speaker-model catalogue, or voice model download manager. The previous successful CI run proves only that the old debug source compiled and its configured tests passed; it does not prove this voice feature exists.
