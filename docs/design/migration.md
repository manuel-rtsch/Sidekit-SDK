# Migration from the old chrome

The contract in this directory is the target. The suite does not match it yet, and the shared chrome
does not implement all of it. This page is the order of work, so each sub-app can be brought over
without reopening the same questions.

## What changes, and where

| Change | Lives in | Replaces | Guard |
| --- | --- | --- | --- |
| Restore / confirm / notice prompts | shared chrome (`PromptBars` equivalent) | `SideAction.undo`, `undoBar` | `PromptConventionTest`, `RestoreWindowTest` (target) |
| Container roles: neutral, active, play, accent, muted | shared design module | `ItemColour` used as a mood | app tests for tiles/toggles (target) |
| App screens publish no `trailingActions` | `SidekitScaffold` signature or lint | apps passing the trailing zone | scaffold test (target) |
| Two labelled slots; two squares at most | already in the bar | three-button bars | `ActionToneConventionTest` |
| Failure bar = Back + Try again | each screen | three-button failure bars | review |
| Options never navigates; destructive last + confirm | each screen | navigation and silent deletes in Options | new options test (target) |
| Rows: one gutter, two labelled actions, no nested menu | shared chrome | private row menus, swipe action sets | row-bar test (target) |
| Real busy state | `SideAction` | clickable `Saving…`/`Working…` | review + test |

The old audit ([`../ui-patterns-remaining.md`](../ui-patterns-remaining.md)) still owns the per-app
list; where its undo wording disagrees with this page, this page wins.

## Phase 1 — the shared chrome

1. Add `SideAction.restore` (Primary, restore glyph, `Up`, description names the object) and the
   three prompt constructors. Reuse `UndoWindow` for the visible-time window.
2. Make `undoBar` and `SideAction.undo` deprecated shims, then delete them once no app calls them.
3. Add the container roles, or map `ItemColour` onto them, so an app can say "active" without
   inventing a green.
4. Guard the trailing zone: remove it from the public scaffold, or fail a screen that publishes it.
5. Replace `UndoConventionTest` with prompt tests; extend `ActionToneConventionTest` to confirm and
   restore labels.

Do not migrate apps before step 1 lands, or every app grows a private prompt bar.

## Phase 2 — the per-app checklist

A sub-app is converged when all of these are true:

- [ ] The bar has at most two labelled actions; a third verb moved to Options or to the page.
- [ ] One destination may sit beside Back; no bar is a row of destinations.
- [ ] A failure swaps the screen's action for **Try again**; in-flight and empty keep their bar.
- [ ] Every destructive write is either asked in a red confirm bar before it, or offered back in a
      restore bar after it. Nothing destructive is silent.
- [ ] A confirm asks a question and then says nothing; a restore names the kind, not the item.
- [ ] No receipt notice follows a confirmed destructive press.
- [ ] Options never navigates, contains no square, lists destructives last, and confirms them.
- [ ] An empty Options is transient, or the screen records why it has none.
- [ ] Tone: commit green, destroy red, cancel/close/notice grey, live destination accent. No commit
      action is plain Primary.
- [ ] Containers: neutral off, green on/selected/saved, muted disabled; at most one accent anchor.
- [ ] The screen publishes no `trailingActions`.
- [ ] A busy action cannot be re-fired; no clickable no-op label.
- [ ] Every action has a keypad path and a touch target; the D-pad order is visual order.
- [ ] Prompt close is the safe first press; focus returns to the row that raised the prompt.
- [ ] The app's tests pin what the app owns; the shared chrome pins the rest.

## Recommended rollout

1. **Music / Now Playing** — the pilot. It exercises one wide action plus two squares, a stateful
   control, a container play tile and the row bar.
2. **Destructive-heavy apps** — Calendar, Apps, Vault, Translate. They carry the safety changes and
   make the prompt family real.
3. **Undo-heavy lists** — Banking, Mail, Web, Sidenotes, Sideticks, Clock, Trip. Replace the four
   takeover bars and six appended-Undo bars with the prompt family.
4. **Surface-heavy apps** — Settings, Sideport, Files. Settle navigation-in-Options and the failure
   bar.
5. **The rest** — mechanical tone, shape and notice passes.

After each app: run its unit and screenshot tests, update its screenshots only for screens that
moved, and tick the audit's per-app entry. A pattern that only one app needs does not enter this
contract; it stays in that app and is written down there.
