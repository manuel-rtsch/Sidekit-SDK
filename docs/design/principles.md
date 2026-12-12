# Design principles

The Sidephone fixes most of the design before taste gets a vote. These constraints are not
aspirations; they are the reason the rest of this directory says what it says.

## Constraints

| Constraint | Consequence |
| --- | --- |
| 480-wide canvas, height grows on keypad panels | a bar holds two labels, not five; a wide label wraps to two lines instead of truncating |
| T9 or Mini QWERTY, D-pad, touch | every action needs a key path *and* a touch target; the D-pad needs a focus order, not just a tap order |
| Options is a physical key | the second menu is free to open and must never be the only path to an everyday act |
| no dialogs, sheets, dropdowns, snackbars or toasts | confirmation, error and undo have to be expressed in the bar or in a row |
| one action bar, shared by every screen | a bar is a grammar, not a container an app can invent around |
| app text is localised by the host app | Sidekit supplies structure and defaults, never the app's sentences |
| launcher and two dozen apps in one APK | a pattern that only works for a media player is not a Sidekit pattern |

## The ten rules

### 1. Every action works from the keypad and equally from touch

If it has no key, hold or Options entry, it is not finished. A touch target that is not reachable
from the D-pad is a dead end on the device's primary input.

**Because** the Sidephone is a keypad phone first. **Guard:** review; the keypad and touch columns
in the pull-request template.

### 2. The bar acts; rows navigate

Rows open pages, select objects and change in-place settings. The bar carries the current object's
commit and exit actions and reports transient outcomes. Options holds secondary object actions and
never navigation. There are no in-body line buttons as a third surface.

**Because** two surfaces that can both navigate double the focus model. **Guard:**
`SurfaceConventionTest` in the Sidekit app suite **[Sidekit]**.

### 3. Shape says the class

A **wide, labelled** button is a choice, a destination or a commit. A **square** is a control: an
icon-only toggle beside Back, or the prompt's close. Options never contains a square, because
opening Options must never ask the user to read a row of icons.

**Because** the keypad focus ring cannot say "this one is different" before it lands. **Guard:**
review, plus the shape tests for bars that have them.

### 4. Tone says what the press does on a bar, and what the thing is on a container

A bar is already a bar, so its colour answers "what happens if I press this?": theme accent while
live, green while it commits or adds, red while it destroys or removes, grey while it changes
nothing. A container (tile, chip, settings row) is already obviously pressable, so its colour
answers "what is this now?": neutral while off, green while on/selected/saved, muted while
disabled. A container does not use the theme accent except for the one page anchor that is a way
in rather than a state.

**Because** one colour cannot answer two questions without lying on one of them. **Guard:**
[`tokens.md`](tokens.md); app-level tests for containers.

### 5. One menu primitive, one level

There is exactly one menu: Options. It is a flat list of `SideAction`s. No nested menus, no
sub-menus, no "More", no paged menus, no action sheets. An action that does not fit moves to the
page or the list's Options; it never gets a level.

**Because** a keypad menu with a depth is a maze with no map. **Guard:** review; the audit found
no `AlertDialog`, `Toast` or `Snackbar` under `apps/` **[Sidekit]**.

### 6. Every destructive act is confirmed before it, or offered back after it

There is no third route. An irreversible write is asked in a red confirm bar before it happens. A
reversible edit is applied and offered back in a restore bar for a visible window. Nothing
destructive is ever silent.

**Because** the user cannot rely on a system undo that does not exist. **Guard:**
`ActionToneConventionTest` covers red labels today **[Sidekit]**; the prompt guards extend it (see
[`actions.md`](actions.md#legacy-and-migration)).

### 7. The close square never changes the world

In a restore the edit stays; in a confirm nothing has happened yet; in a notice it only goes away.
Enter on the close square is therefore always the press that changes nothing, and Left is one step
to the decision. Back does the same and stays on the page.

**Because** the first focus target must be safe. **Guard:** prompt tests **[Sidetrack]**, to move
into Sidekit.

### 8. One shared factory per entry; the screen names the act, the factory owns the look

Screens call a role (`save`, `send`, `cancel`, `delete`, `restore`, `notice`, `forward`, `back`),
not a tone. Shared entries are built once so label, icon, shape and tone cannot drift per screen.

**Because** twenty-five apps hand-building "Delete" is how a suite gets five reds. **Guard:**
`UndoConventionTest`, `NoticeConventionTest`, `ActionToneConventionTest` **[Sidekit]**.

### 9. A label names the kind; a name travels in the description

Visible labels are short nouns or verbs ("Queue", "Save to", "Restore playlist"). The item's name
lives in the content description, where it costs no width and is spoken to someone who is not
looking at the list.

**Because** a long track title in a two-slot bar either truncates mid-word or pushes the close
square out. **Guard:** the app's copy policy test; review for the spoken/drawn split.

### 10. Green means one thing; the accent is the hardware; content emphasis is fixed

Green is the affirmative state or the press that commits it. The theme accent belongs to actions
and the case-colour picker, not to body content. Content emphasis uses the fixed `emphasisA1..3`
ramp so a skin cannot change what a chart means.

**Because** the case colour is user hardware, not product state. **Guard:**
`SidekitColors.emphasisA1` is deliberately not `primaryA1` **[Sidekit]**.

## What is deliberately not a principle

- **Consistency of layout across apps.** Apps differ; the grammar does not.
- **One density.** Compact rows and dense notices are allowed where the content demands it.
- **Motion for its own sake.** Motion describes a change; it is not decoration.
- **Feature parity across apps.** An app that cannot do a thing does not show a disabled entry for
  it; it shows nothing.
