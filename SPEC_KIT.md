# Spec Kit in FaceMate

This repository adopts GitHub Spec Kit's spec-driven development workflow for all substantial FaceMate changes.

## Project integration

- Constitution: `.specify/memory/constitution.md`
- Active feature pointer: `.specify/feature.json`
- Active specification: `specs/001-facemate-owner-experience/`
- Repository AI instructions: `.github/copilot-instructions.md`
- Build verification: `.github/workflows/facemate-ci.yml`

## Required lifecycle

`/speckit.constitution` → `/speckit.specify` → `/speckit.clarify` → `/speckit.plan` → `/speckit.checklist` → `/speckit.tasks` → `/speckit.analyze` → `/speckit.implement` → `/speckit.converge`.

Use the agent's documented command spelling (some agents expose skills with a different prefix). Review each generated artifact before moving to the next stage. For this already-existing repository, read the existing code and project docs before generating or changing artifacts; do not scaffold a new app over the current source.

## CLI and agent integration

The Spec Kit project artifacts and repository instructions are committed here. The Specify CLI and interactive agent skills must be installed in the actual coding-agent environment to run the slash-command workflow. This GitHub repository connector can inspect and commit repository files and observe Actions, but it does not provide a shell, Gradle runtime, or interactive Spec Kit agent session. Do not claim the CLI/skills were executed from this connector. Use the documented official setup in the Spec Kit quickstart: https://github.github.com/spec-kit/quickstart

## Working rules

- Read the constitution and active feature documents before every substantial implementation task.
- Keep tasks dependency ordered and evidence-backed.
- Mark a task complete only when code is committed and the relevant tests have passed.
- Run analyze before implementation and converge after implementation; repeat until no known gaps remain.
- Do not confuse requirements checklist quality with implementation completion.
- Do not merge main or publish a release without separate explicit approval.
