# Input, focus and typing

The keypad is the primary input; touch is equal, never primary. A screen is finished only when every
action has both.

## The keys

| Input | Role |
| --- | --- |
| D-pad | moves focus through the body, the bar and Options; Enter presses |
| Options key | opens the screen's Options list; held, it focuses the bar even when Options is empty |
| Back | closes the current prompt or Options first, then the screen's own sub-state, then leaves |
| Touch | every focusable element is also a tap target, with the same label and description |

The Sundial has no Back or Options key: hold Tab for Back, hold Enter for Options (or the bar when
the screen has none), and the two upper corners are spare holds for Search and Now Playing. The
mapping is described in [`../keypad-mapping.md`](../keypad-mapping.md); the design rule it serves
is that **no screen depends on a key that a supported module does not have**.

## Focus

- **Focus order follows visual order.** Rows, then the bar, then the prompt. A bar does not put the
  destructive press first.
- **The close square is the safe landing.** In a prompt, Enter on it performs no write; Left moves
  to the decision.
- **A prompt returns the cursor.** It remembers the element the user was on and restores it
  whichever way it closes. If the edit removed that row for good, the row that took its place gets
  the cursor **[Sidetrack]**.
- **A row bar replaces the screen bar**, so closing it returns focus to the row that opened it, not
  to a button that no longer exists.
- **Options closes before its entry runs**, so focus is never stranded in a bar that has been
  replaced.
- **The keypad can always leave a list.** A screen that captures keys for typing must release them
  on Done, Back or a press outside the field.

## Typing

While T9 typing is live, the typing bar replaces the action bar: suggestions, Done, and the host's
trailing controls. The typing bar owns the strip for the duration, and the body underneath stays at
full height so a lazy form still composes every field.

- **Done leaves the field**, not the screen, so the keypad can walk the rest of the form.
- **Backspace clears the field** without leaving it. A grey "clear" square in the bar is not a
  substitute: that glyph and tone already mean "this changes nothing".
- **An edit that would be a square in the bar is a labelled Options entry** (`Clear query`, red and
  last), or a key, or nothing.
- **A field's clear control belongs to the typing bar**, which is host chrome; a screen does not
  publish it as `trailingActions` (see [`actions.md`](actions.md#the-trailing-zone)).

## Touch parity

- **A finger drops the keypad cursor.** Touching a passive control clears the focus ring after the
  press has reached its target, so a ring never stays on a row the finger has already left. A text
  input is not passive: it marks its own tap on the way down and keeps the cursor, the caret and
  the typing session it already had. A tap in a quiet text field still takes focus, as text entry
  requires.
- **A focus stop has an action.** A passive surface takes the cursor only when Enter would do
  something. A label that opens nothing is not a stop, even when it sits between two rows.
- A square is large enough to hit and has a spoken description.
- A wide button is at least as tall as the bar and accepts the full surface, not just the text.
- A row's gutter is a tap target of its own, not a sliver at the edge.
- Hover, focus and press are drawn; touch must not be the only way to discover an action.
- The Options key has a touch equivalent in the header corner. A held key's touch equivalent is a
  long press **and** a visible route that does not require knowing the hold exists.

## Text and scrolling

- The T9 bar's dense mode is for short choices; a notice is dense too. Neither invents a smaller
  type scale for the whole app.
- Scrolling keeps the focused row visible; a list that jumps to the top when focus moves is broken.
- A footer ("More …", "Try again") takes focus and scrolls into view like any row.

## Guardrails

- `ActionToneConventionTest`, `UndoConventionTest`, `NoticeConventionTest` and
  `SurfaceConventionTest` in the app suite **[Sidekit]**.
- `UndoWindowTest` for the visible-time window **[Sidekit]**.
- App tests for focus restoration and for every key path a new action introduces.
- Review for the Sundial/Sidephone key availability of any new shortcut.
