# Sidekit design contract

This directory is the normative description of how a Sidekit screen behaves: one action bar, one
Options menu, one prompt family, one set of tone and shape rules, and one row contract. It is
written for the people changing the shared chrome and for the people bringing a sub-app in line,
not for end users. Setup and feature docs stay in [`../onboarding.md`](../onboarding.md),
[`../keypad-mapping.md`](../keypad-mapping.md) and the rest of `docs/`.

The contract is a **target**, not a snapshot. It was distilled from the model shipped in Sidetrack,
a consumer that pushed the bar well past what most sub-apps do, and adopted here so the whole suite
can converge one app at a time. Each rule carries a status:

| Marker | Meaning |
| --- | --- |
| **[Sidekit]** | Implemented in `sidekit/` or `sidekit-sdk/` and enforced or guarded today. |
| **[Sidetrack]** | Shipped and proven in Sidetrack, not yet absorbed into Sidekit. The reference implementation is named. |
| **[Target]** | Decided here, implemented nowhere yet. A sub-app change that depends on it waits for the chrome. |

Where the older audit documents ([`../ui-patterns-report.md`](../ui-patterns-report.md),
[`../ui-patterns-issue.md`](../ui-patterns-issue.md),
[`../ui-patterns-remaining.md`](../ui-patterns-remaining.md)) describe a different rule, this
directory wins; the audit records how the suite got here and what is still open. Update the audit
only to mark an item landed.

## The model in one page

A Sidekit screen has exactly five parts, and only one of them is the app's own layout:

1. **Header** — one title, drawn by the shared header host.
2. **Body** — rows, tiles, forms and state. Rows navigate, select and change in-place settings.
3. **Action bar** — at most two labelled actions; the screen's verbs, never navigation to a
   deeper screen except the one destination that may sit beside Back.
4. **Options** — a second action bar, opened from the keypad's Options key. Never navigation, never
   a square, never a nested menu.
5. **Prompt** — a bar that replaces the action bar to ask, confirm, or report. One at a time.

Everything else follows from that model: no dialogs, no sheets, no dropdowns, no snackbars, no
toasts, no in-body line buttons, and no second menu primitive. A sub-app that needs a sixth part is
describing a change to Sidekit chrome.

## Reading order

| Page | What it decides |
| --- | --- |
| [`principles.md`](principles.md) | the hardware constraints and the ten rules that follow from them |
| [`tokens.md`](tokens.md) | action tones, container colours, surfaces, shape and motion tokens |
| [`actions.md`](actions.md) | bar grammar, Options, prompts, undo, notices, the trailing zone |
| [`rows.md`](rows.md) | lists, row taps, gutters, row actions, swipe, editable lists |
| [`screens.md`](screens.md) | screen archetypes, loading/empty/failure, feedback channels, copy |
| [`input.md`](input.md) | keypad, D-pad, touch parity, focus, typing and Options keys |
| [`migration.md`](migration.md) | the chrome changes and the per-app checklist, in rollout order |

Start with `principles.md`; the rest are consequences.

## Migration

The current chrome and the target disagree in five places. They are listed in
[`actions.md`](actions.md#legacy-and-migration), with the replacement for each, and
[`migration.md`](migration.md) turns them into an order of work. The short version:

- `SideAction.undo` and `undoBar` are **legacy**: a restore is a decision, not a grey button that
  keeps the continuation.
- `ActionTone` is the right four roles but the doc owes it the container split.
- `trailingActions` is host chrome; sub-apps may not publish it.
- `ItemColour` covers containers only partly; the target roles are neutral, active, play, accent,
  muted.
- `SidekitLineButton`'s `Secondary` means grey, not commit-green; it is not an action-bar tone.

A sub-app is converged when its bar shape, tones, Options list, destructive route, failure bar,
notices and container colours match [`actions.md`](actions.md) and [`rows.md`](rows.md), and it
publishes no `trailingActions`. Its tests must pin whatever the app can pin; the shared chrome owns
the rest.

## Changing the contract

The contract and the guard change together. A rule that cannot be guarded says so in its page and
explains why review is enough. A rule that a sub-app must violate needs a named exception in that
app's code and a line here; "this screen is different" is not an exception until it is written
down.
