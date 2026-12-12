# Sidekit-SDK

The Sidekit design system and SDK: the Compose chrome every Sidekit app is
built in (`:sidekit`), the app-framework layer (`:sidekit-sdk`), and the
source-scanning rules that keep apps honest about the design contract
(`:sidekit-conventions`).

Artifacts are published as Maven coordinates under `hrln.interactive.sidekit`
(`sidekit-design`, `sidekit-sdk`, `sidekit-conventions`) from the `vX.Y.Z` tag
workflow. Consumers — the Sidekit launcher and Sidetrack alike — pin a version
and can link a local checkout of this repository through a Gradle composite
build when they need to develop against unreleased changes.

The design contract itself lives in [`docs/design/`](docs/design/README.md);
[`docs/conventions.md`](docs/conventions.md) documents what the kit checks.