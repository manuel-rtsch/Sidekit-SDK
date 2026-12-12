# Tokens and colour roles

Two colour systems exist because two kinds of surface answer different questions. A **bar** has no
shape of its own to say "press me", so its colour says what the press does. A **container** (tile,
chip, settings row) is already obviously pressable, so its colour says what the thing is. Using one
system for both is how an off toggle starts looking like a live destination.

## Action tones (bars)

`ActionTone` in `sidekit/.../design/action/SideAction.kt` **[Sidekit]**:

| Role | Token | Meaning on a bar | Examples |
| --- | --- | --- | --- |
| `Primary` | `primaryA1` (the user's case colour) | live, and writes nothing / navigates | a destination beside Back, a live Options entry, Back itself |
| `Secondary` | `successA1` | the press commits or adds | Save, Send, Done, Follow, Save to a collection |
| `Destructive` | `dangerA1` | the press destroys or removes | Delete, Clear, Remove, Uninstall, Unsave, Unfollow |
| `Muted` | `surfaceA3` | the press changes nothing | Close, Cancel, a notice, an alternative |

Rules:

- **An option is live wherever it leads.** Tone never says how far the press travels; that is the
  motion's job (`Forward` for deeper, `Back` for out, `Up` for in-place).
- **A bar has no state to show, only a press.** A row's `Unsave` is red even when the item is
  saved, because the bar answers "what happens if I press this?"; the page's `Saved` tile stays
  green because it answers "what is this now?".
- **One green for two jobs.** Green is the affirmative state and the press that commits it. A
  transport toggle and a play tile share the same green; a transport toggle never invents a second
  "on" tone.
- **Green is never a navigation colour.** A destination, a pagination footer and a terminal row wear
  the ordinary surface, not green.
- **Red never has to carry "this can come back" alone.** A reversible removal is offered back in a
  restore bar; a red press that cannot be undone is asked first.
- **Grey is not a choice.** A prompt shows one decision plus the close square, never two buttons of
  equal weight.

The current `undoBar` implementation makes `Undo` Muted and keeps the continuation. That is the
legacy shape; see [`actions.md`](actions.md#legacy-and-migration).

## Container roles

Containers use state, not press. The target roles are:

| Role | Meaning | Sidetrack `TileTone` | Sidekit today |
| --- | --- | --- | --- |
| Neutral | off, unselected, still pressable | `surfaceA3` | `ItemColour.Primary` = `surfaceA3` |
| Active | on, selected, saved, followed | `successA1` | `ItemColour.Success` = `successA1`, but named for success |
| Attention | not yet read, not yet acted on | `emphasisA2` | `ItemColour.Attention` = `emphasisA2` |
| Play | the player's commit; green in both transport states | `emphasisA1` | no role |
| Accent | a page anchor that is a way in, not a state | `primaryA1` | no role |
| Muted | the control cannot be pressed | `surfaceA2` | `ItemColour.Muted` = `surfaceA2` |

**[Sidetrack]** `TileTone` is the reference implementation. **[Target]** Sidekit grows the same
roles on `ItemColour` (or a replacement) so sub-apps stop carrying private enums.

Rules:

- **A container does not use the theme accent**, with one exception: the page's own anchor (a queue
  tile beside a two-action bar) may wear it, and a page has at most one. A second accent tile reads
  as a second anchor.
- **A disabled container is muted, not transparent.** A grey tile reads idle; a ghost tile reads
  broken.
- **`Attention` is not `Active`.** Unread is not an affirmative state; it is a state of not-yet-
  handled. Painting it `successA1` would make green mean both "done" and "outstanding" in one list.
  `Attention` is also the only role that describes the *content's* state rather than the container's,
  which is why it is a ramp value and not a surface value. It is sanctioned for this one meaning only.
- **`Attention` must be said twice.** A tint alone is a colour-only state. Until `SidekitItem` grows
  a state description, an app using `ItemColour.Attention` owes a second signal and must record the
  omission where its migration is tracked. See `docs/sidemessage-migration.md` §1.2.
- **`ItemColour.Secondary` is not action green.** It is `emphasisA2`, a content ramp value.
  `SidekitLineButtonVariant.Secondary` is `surfaceA3` (grey). Neither is a substitute for
  `ActionTone.Secondary`; line buttons are not action-bar actions.

## Surfaces

| Token | Use |
| --- | --- |
| `surfaceA1` | page background |
| `surfaceA2` | inset or muted container, disabled container |
| `surfaceA3` | the normal item/tile/row surface, Muted action tone |
| `surfaceA4` | a row's gutter control — the one neutral a step *lighter* than its row |
| `surfaceA5` | secondary chrome, separators |
| `surfaceA6` | secondary text and values |
| `dark` / `light` | content on fills, never a surface |

A gutter square sits on `surfaceA4` because a gutter is the row's affordance, not its state; on the
row's own `surfaceA3` it would disappear. Its destructive variant keeps `dangerA1`/`dangerA2`, not
the neutral.

## Shape and size

From `SidekitDimens.kt` **[Sidekit]**:

| Token | Value | Use |
| --- | --- | --- |
| `shapes.item` | 36 dp radius | tiles, items, keys |
| `shapes.actionButton` | 48 dp radius | action-bar buttons and squares |
| `shapes.control` | 12 dp radius | small controls |
| `shapes.artwork` | 24 dp radius | cover art inside an item |
| `itemHeight` | 104 dp | a normal row/tile |
| `compactRowHeight` | 74 dp | list-level actions, settings, files |
| `headerHeight` | 65 dp | one title line |
| `ActionBarHeightTouch` | 100 dp | touch bar |
| `ActionBarHeightKeypad` | 80 dp | keypad bar |

The bar grows to the touch height on a keypad when a wide label needs two lines; a label is never
truncated to protect the height.

## Content emphasis

`emphasisA1..3` are deliberately the commit green, **not** `primaryA1`: the case colour is user
hardware, so body content painted in it would change meaning per skin. Only actions and the
case-colour picker may use `primaryA1`. A progress fill, a selected day, your own message and a
route marker use `emphasisA*`.

`readableContentOn(background)` chooses black or white for content on an arbitrary fill (a colour
swatch); `contentColorFor` keeps labels readable when a light case colour replaces the default blue.

## Motion

From `SidekitMotion.kt` **[Sidekit]**:

| Spec | Shape | Use |
| --- | --- | --- |
| `morph` | spring, 0.82 | action button split/merge |
| `content` | spring, 0.68 | label and icon swap |
| `title` | spring, 1.0 | screen title swap |
| `enter` | spring, 0.86 | bar sliding in/out |
| `barHeight` | 250 ms tween | touch/keypad height change |
| `press` | spring, 0.6 | press squash |
| `settle` | spring, 0.86 | swipe reveal |
| `tone` | spring, 1.0 | colour change |

Springs rather than tweens for anything the user's finger hands off to, because a spring can be
retargeted mid-flight. The one tween is the bar height, which moves between two known values and
carries no fling.

`ActionMotion` (`Forward`, `Back`, `Up`, `None`) describes the change the action makes, so the
button points before it is pressed. It is currently advisory; the F6 motion contract in
[`../ui-patterns-remaining.md`](../ui-patterns-remaining.md) is where it becomes enforceable
**[Target]**.

## Typography

`SidekitTypography.kt` owns the scale. The contract only requires that the roles are used by name
(`title`, `label`, `body`, and the compact equivalents) and that a screen never invents a size to
fit a label. If a label does not fit, the shape changes (wide to two lines, or the entry moves to
Options), not the type scale.
