# Screen archetypes, states and copy

Every screen is the same five parts: a header, a body, an action bar, an Options list, and a prompt
when one is needed. What changes between archetypes is which part carries the work.

## Archetypes

| Archetype | Body | Bar | Options |
| --- | --- | --- | --- |
| **List / catalogue** | scrollable rows, categories or filters, a footer | Back plus the one destination, or the list's own primary | list-wide actions: shuffle, clear, maintenance |
| **Detail** | facts about one object, its rows or sections | Back plus the object's commit (Save, Follow) and controls | the object's secondary acts: queue, related destinations |
| **Form / editor** | fields and staged rows | Cancel plus the one commit (Save, Done), present only while valid/dirty | the destructive act (delete the object), red and last |
| **Picker / target list** | the targets, with creation first where allowed | Back plus nothing until a target is chosen | rarely anything |
| **Settings** | label/value rows that open deeper pages or toggle in place | Back alone on a leaf; the page's own destination otherwise | page-wide maintenance, labelled with its cost |
| **Player / transport** | artwork, title, seek, a row of transport tiles | Back plus save/control squares | queue and the item's own shortcut |

Rules that apply across archetypes:

- **A leaf has only the way out.** A deep settings page does not invent a second button.
- **A form's commit appears only while it would change something.** A Save that writes an unchanged
  draft is a lie.
- **A picker keeps its creation row when the list is empty, failed or loading**, because creating is
  the one target that does not depend on the loaded page.
- **A player's transport tiles are containers**, so they follow the state rule, not the bar rule.
  The play tile is the one container that shows a role instead of a state: it is the commit, and
  it stays green while paused. A transport toggle never invents a second "on" tone.

## States

| State | Body | Bar |
| --- | --- | --- |
| Loading | a skeleton or a quiet placeholder; no invented action | the normal bar; the screen still has somewhere to go |
| Empty | one sentence saying what would be here, and the way to fill it if one exists | the normal bar; an empty list is not a failure |
| In-flight | the action's real busy state; the trigger cannot be re-fired | the action stays, visibly disabled, or is replaced only if it has a true alternate |
| Failed | the failure sentence, with the retry inside the whole sentence | **Back + Try again**, not Back + the page's own action |

- **A failure swaps the screen's action for Try again; it does not keep both.** Three buttons put a
  second dead end beside the one being read.
- **A retry that works returns the bar to what it was.**
- **No fake busy states.** `Saving…`/`Working…` must not be clickable buttons with empty handlers,
  and a busy label must not keep a live handler. If the chrome has no disabled state yet, that is
  the chrome's gap, not a licence to fake one.
- **No dialogs, sheets, snackbars or toasts.** This is already true of the app tree and is not
  negotiable **[Sidekit]**.

## Feedback channels

| Channel | Use | Lifetime |
| --- | --- | --- |
| Bar notice | one-line transient success, info, warning, error | 2 s success, 5 s other; tap dismisses |
| Body row/card | persistent explanation, a status that must stay readable | until the state changes |
| Confirm bar | an irreversible write, asked before | until answered |
| Restore bar | a reversible destructive edit, offered after | 5 visible seconds |
| Inline field error | a field that cannot be committed as typed | until corrected |

- **The bar owns transient feedback; the body owns explanation.** A persistent card is not a
  notification, and a notice is not documentation.
- **A confirmation answers itself.** No receipt follows a confirmed destructive press; only a
  failure still speaks.
- **A restore is not a receipt either.** It is an offer with a deadline.
- **One prompt at a time**; see [`actions.md`](actions.md#prompts).

## Copy

- **The hosting app owns every sentence.** Sidekit supplies structure, component defaults and
  accessibility descriptions; an app that needs a label passes its own resource. A Sidekit default
  must never decide the app's language.
- **A visible label names the kind, not the item.** The item's name travels in the content
  description or click label, where it costs no width and is spoken.
- **A drawn label and a spoken sentence are different surfaces.** Dropping an article on a button
  ("Add to queue") while keeping it in a spoken sentence ("Add Night Signals to the queue") is
  correct, not inconsistent.
- **One sentence, one resource.** Do not concatenate translated fragments; a retry footer is one
  whole sentence with its separator inside the resource.
- **No eager uppercasing in storage.** Store the sentence in normal case; let the overline or
  section label uppercase where it draws.
- **Capability refusals stay whole sentences.** A verb template looks tidy and breaks in locales
  with different valency and word order.

Translation mechanics, locale files and the glossary are in
[`../localisation.md`](../localisation.md).

## Accessibility

- A square's `contentDescription` is mandatory and names the act and the object.
- A toggle says its state (`stateDescription` or on/off labels), not just its colour.
- A prompt's decision and close square are distinguishable by description, not by glyph alone.
- Decorative art is excluded from the accessibility tree; artwork that identifies an item is
  described.
- Focus order follows visual order, and a prompt returns the cursor to where it was.
