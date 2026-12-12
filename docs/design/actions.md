# Actions, Options, prompts and undo

There is one action surface with three states: the **screen bar**, the **Options bar**, and a
**prompt**. They share the same buttons, the same tones and the same key handling, so a user learns
one grammar and meets it everywhere.

## The action bar

A screen publishes at most **two labelled actions** through `SidekitScaffold(actions = …)`. One
action takes the full width; two split it. A wide button holds a label and may hold an icon; it is
given two lines so a longer label wraps instead of truncating. A **square** is fixed-width,
icon-only, and belongs to a control rather than a choice. Squares do not take a labelled slot, but
they do take width: a screen bar is either two labelled actions, or one labelled action with up to
two squares beside it, which is what Now Playing uses (Back, Save, sleep timer). A third square
leaves no room for a label.

| Bar | Left | Right |
| --- | --- | --- |
| One action | the action, full width | — |
| Screen bar | Back, or the screen's own primary when there is no Back | the next labelled thing: Save, Send, Done; square controls follow |
| One destination beside Back | Back | that destination, wide and labelled |
| Row bar | the list's own verb (Queue, Move, Notes) | the item's membership verb (Save, Unsave, Follow) |
| Failure | Back | Try again |
| Prompt | the decision | the close square |

Rules:

- **Two labelled slots, never three.** No appended third labelled button, no button that pushes the
  exit off. A square control may accompany them, but it does not buy a third label. If an action
  does not fit, it moves to Options or to the page.
- **A destructive action is always last.** The shared row-action builder refuses a destructive-first
  bar, because the focus ring must not land on it first.
- **One destination may sit beside Back.** A screen whose own next step is a place puts that one
  destination in the bar, wide and labelled, so the keypad reaches it in one press. It is one, never
  a row of them, and it never displaces Back. A leaf screen keeps Back alone rather than inventing
  a second button.
- **A failed screen keeps Back and swaps its own action for Try again.** Three buttons would put a
  second dead end beside the one being read. In-flight and empty are not failures and keep their
  normal bar.
- **A row bar replaces the screen bar**, including that one destination. It does not share the bar
  with the page.
- **A square is a control, not a choice.** The stateful toggles beside Back (Save, Shuffle, a sleep
  timer) and the prompt's close square are the only squares. No Options entry is a square.
- **Toggle state is said twice:** tone *and* label or content description. A colour-only state is
  invisible to a reader who cannot see the tint.

## Options

The keypad's Options key (or its held variant, which focuses the bar) swaps the action bar for the
screen's `options` list plus a close square.

- **Options is a flat list of labelled `SideAction`s.** No squares, no icon-only rows, no nested
  menu, no sub-level, no "More". A wide button wraps to two lines.
- **Options never navigates.** Navigation is a row with a right arrow. Options acts on the current
  object: modes, creation, toggles, and destructive acts that are too rare for the screen bar.
- **Destructive options are red and last**, and a destructive option asks in a confirm bar before
  it writes. A destructive act is never hidden in Options without a confirmation.
- **The bar closes before the entry runs**, except a toggle that passes `keepOptionsOpen` so it can
  be pressed repeatedly.
- **The close square is always last** and always Muted. Its glyph means "take this bar away", not
  "cancel the edit".
- **An empty Options is a transient state, not a design.** Nothing playing, or a list mid-reorder,
  can defend it; a settled screen with a dead Options key should either gain its one honest entry
  or say why it has none.

## Prompts

A prompt replaces the action bar and shows **one decision plus the close square**. There are three
kinds, told apart by tone and shape.

### Restore — the edit is applied and can be taken back

- Accent (`Primary`), the inverse label, rising in place (`Up`), and an `Undo`/restore glyph.
- The label names the act and the kind, never the item: **Restore queue**, **Restore track**,
  **Restore playlist**, **Restore history**, **Restore search history**. Never a bare **Undo**:
  undo is the mechanism; the button says what comes back. What comes back is always *restored*, so
  the verb is the same everywhere.
- The content description carries the item name ("Restore Night Signals to history"), because it is
  spoken to someone not looking at the list.
- The window is **five visible seconds**: paused while the screen is away, cancelled when the
  screen is disposed. Leaving the screen commits the edit. An offer that outlives its screen is
  the exception and must be named as one.
- **Restore is for destructive edits only.** Creation is not offered back; adding a track reports
  a notice instead, because the way back would be a destructive action wearing a safety label.

### Confirm — the edit can never be taken back

- Asked **before** the write, red (`Destructive`), the action keeps its own glyph, and the question
  mark lives in the label: **Clear cache?**, **Sign out?**. Cancel has no word of its own; the
  close square is the refusal.
- The close square performs no write. Back does the same and stays on the page.
- **A confirmation answers itself.** The question named the act and the list or number changes in
  front of the user, so no "Cache cleared" receipt follows. Only the failure case still speaks,
  because that is the one outcome the question could not promise.

### Notice — nothing to decide, only to read

- Grey (`Muted`), dense, the message occupies the slot. Success auto-dismisses after 2 seconds;
  information, warnings and errors after 5. Tapping dismisses early.
- Detailed or persistent explanation goes in a body row or card, not in the bar. The bar owns
  transient feedback; the body owns explanation.
- A notice never follows a confirmed destructive press (see above).

### Prompt rules that apply to all three

- **One prompt at a time.** A confirmation is a mode: it pauses a live restore window rather than
  letting it burn behind the question. A notice outranks a restore. A stale prompt never survives
  a newer choice.
- **The close square never changes the world.** In a restore the edit stays, in a confirm nothing
  has happened, in a notice it only goes away. Enter on it is always the press that changes
  nothing; Left is one step to the decision.
- **The cursor comes back with the bar.** A prompt remembers the element the user was on and
  returns there whichever way it closes. If the edit removed that row for good, the row that took
  its place gets the cursor. The keypad is never left on a bar that is gone.
- **A prompt is not a third menu.** It is the bar, doing one thing.

The restore and confirm constructors live in Sidekit only after the migration below **[Target]**;
the visible-time window already exists as `UndoWindow`, and the prompt family reuses it. Sidetrack's
`PromptBars.kt` is the reference implementation **[Sidetrack]**.

## The trailing zone

`ActionBarSpec` has a leading and a trailing zone. The trailing zone exists for **host chrome**:
the Options close square, the typing bar's Done/clear, the launcher's search clear.

- **A screen must not publish `trailingActions`.** Sidekit appends the zone to whichever bar is
  showing, so an app square reappears beside the Options close square and the bar shows two.
- If an edit would be a square in the bar, it is a labelled Options entry instead. A search field's
  clear is the case that taught this: as a grey square it sat in a bar where that glyph and tone
  already meant "this changes nothing".
- **[Target]** Remove `trailingActions` from the public scaffold (or guard it) so an app cannot
  reach the zone by accident.

## Shared factories and guards

Screens call a role, not a tone:

| Factory | Tone | Shape |
| --- | --- | --- |
| `forward` | Primary | wide, label + arrow at end |
| `back` | Primary | wide, arrow at start |
| `save` | Secondary | wide, check at end, rises |
| `send` | Secondary | wide, arrow at end |
| `cancel` | Muted | wide, arrow at start |
| `delete` | Destructive | wide |
| `square` | caller | square, icon-only |
| `notice` | Muted | dense, auto-dismissing |
| `restore` | Primary | wide, restore glyph, rises **[Target]** |
| `confirm` | Destructive | wide, keeps the action's glyph **[Target]** |

One factory per **shared entry** as well as per role: a screen does not hand-build "Open queue" in
two places. The screen names the act; the factory owns label, glyph, shape and tone.

Guards today **[Sidekit]**: `ActionToneConventionTest` (destructive/commit/cancel/undo labels),
`UndoConventionTest` (bar shapes and undo appearance), `NoticeConventionTest` (one notice shape),
`UndoWindowTest` (visible-time pause/resume/expiry), `SurfaceConventionTest` (bar vs rows).

## Legacy and migration

The current chrome predates this contract in five places. Replace, don't add alongside:

| Current | Target | Why |
| --- | --- | --- |
| `SideAction.undo`, `undoBar` | `SideAction.restore` in a prompt bar | A restore is the live decision and owns the accent; the close square is the refusal. Muted `Undo` keeps the old action, so the bar has no room for the way out. |
| Undo on the right, continuation on the left | decision on the left, close on the right | The focus ring lands on the safe press, and Left reaches the decision. |
| `UndoConventionTest` | `PromptConventionTest` + `RestoreWindowTest` | Pin the three prompt kinds and the safe close square, not one grey button. |
| `trailingActions` on the scaffold | host-only zone | An app square competes with the Options close. |
| `SidekitLineButtonVariant.Secondary` = grey | not an action tone | "Secondary" means commit-green in `ActionTone` and grey here; line buttons are not bar actions. |

`ActionTone` itself survives unchanged. `ItemColour` grows the container roles in
[`tokens.md`](tokens.md). `ActionMotion` becomes enforceable under F6.
