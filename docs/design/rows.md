# Lists, rows and row actions

A list is the primary navigation surface in Sidekit: rows open pages, select objects and change
in-place settings. The bar acts on the current object and reports; it is not a second list control.
A row that opens another page carries a right arrow. There are no in-body line buttons as a third
surface.

The gutter and row bar below are shipped in Sidetrack and not yet in Sidekit **[Sidetrack]**; the
row-tap, editing and ordering rules apply to both.

## The row tap

The tap is the row's **direct** action and is never duplicated by a bar entry. What it does is
decided by the list, not by the row chrome:

- A catalogue row opens its page.
- A settings row changes its value in place.
- A media row starts the thing now. Starting the item is the tap; a second "play this" entry in the
  row bar would be a third verb in a two-slot bar.

A row action that persists nothing but is not the tap is **rare and named**. Sidetrack allows one:
an episode's Notes. An app that finds itself wanting three such verbs has a page or an Options list
to grow, not a row.

## The gutter

A row has **one** gutter square and never two. The square is the row's affordance, not its state,
so it sits on `surfaceA4`, one step *lighter* than the row's `surfaceA3`. It is the one place a
neutral sits lighter than its surface. The delete square beside a row keeps the destructive red.

- Pressing the square opens the **row bar**: the same action bar, holding that row's actions, both
  labelled.
- Swiping the row left reveals the same square. Swipe is a second way to the one gutter, not a
  second action set.
- The square is reachable by the D-pad, and its content description names the row ("Actions for
  Night Signals").
- A row with no capability has no gutter. An empty gutter that opens an empty bar is worse than no
  affordance.

**[Sidetrack]** `RowGutter.kt` / `RowActionBar.kt` are the reference implementation. **[Target]**
Sidekit absorbs the gutter and the row bar, so an app does not carry its own.

## Three kinds of row action

Every action belongs to exactly one category, decided by what it writes:

1. **Direct** — changes navigation or the current object now and persists nothing. It is the row
   tap, or the one named exception above.
2. **Membership** — changes whether the item belongs to one of the user's collections on the
   service: Save/Unsave, Follow/Unfollow, Save to. Capability-gated by the app's action flags.
3. **Local** — changes only this app's state for the item: Queue, Move, Remove from queue, Remove
   from history.

A list-wide maintenance edit is not a row action. It belongs to the page's Options or to the
editor. A row action is about *that row*.

## The row bar

- **At most two actions, both labelled.** A row bar never becomes a row of icons; the close square
  is the only square in it.
- **The list's own verb first, the item's membership verb second.** Everyday use comes before
  management, so the keypad reaches the common action in one step and the service write is one step
  further.
- **A destructive action is always last.** `rowActions` refuses a destructive-first bar because
  the focus ring must not land on it first.
- **No nested, paged or "More" menu.** An action that does not fit moves to the page or the list's
  Options. It never gets a sub-level or a third slot.
- **Membership is one family.** Add is green (`Secondary`), remove is red (`Destructive`),
  whether the verb is Save/Unsave, Follow/Unfollow or Save to. The page tile the action mirrors
  keeps the state tone (green while saved), because it stays in place while the value changes.
  Neither surface borrows the other's rule.
- **A row bar replaces the screen bar**, including the one destination that may sit beside Back.

The cap and order are guarded by `RowActionBarTest` in Sidetrack **[Sidetrack]**.

## Editable lists

A list the account can edit has **one management surface: its editor**. The page plays; the editor
changes.

- Nothing on the page writes as it is pressed. Name and staged removals stay a draft until Save.
- A row in the editor carries no always-visible delete glyph; focus or swipe reveals one red
  gutter, and pressing it asks in the confirm bar.
- Confirming only removes the row from the draft. Save writes the batch; a refused step leaves the
  rest of the draft in place.
- Removal of a collection item usually cannot be restored into its original slot, so Save raises no
  Undo. The editor is the way back before the write.
- Deleting the object itself stays the editor's one destructive Options entry, red and last.

## Ordering and categories

- If a screen has category cells, the order is the enum's declaration order, and the first cell is
  the screen's default. Two screens that show the same categories share one order and one test.
- Flat lists lead: a category set goes from the most direct list to the most curated.
- Destinations (a pagination footer, a terminal row, a "More …" row) wear the ordinary row surface.
  Green is not a navigation colour.

## Row states

| State | Shape |
| --- | --- |
| Normal | row surface, title, optional secondary value, optional right arrow for a page |
| Selected/on | container `Active` green, plus a label or state description |
| Disabled | container `Muted`; still readable, not pressable |
| Loading more | footer with a progress indicator; the list stays usable |
| Failed footer | one whole sentence with ` · Try again` inside the resource, not concatenated |
| Terminal | a final row that says the list ended; no action, no green |

## Guardrails

- `SurfaceConventionTest` — no in-body line buttons in Settings and Sideport **[Sidekit]**.
- `RowActionBarTest` — cap, order, destructive-last **[Sidetrack]**.
- `CategoryOrderTest` — category order shared across screens **[Sidetrack]**.
- Review — one gutter per row, gutter on `surfaceA4`, row tap not duplicated by an entry.
