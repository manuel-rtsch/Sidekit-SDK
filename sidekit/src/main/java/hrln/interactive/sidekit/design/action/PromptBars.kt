package hrln.interactive.sidekit.design.action

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import hrln.interactive.sidekit.design.R
import hrln.interactive.sidekit.design.SidekitStrings
import hrln.interactive.sidekit.design.icons.SidekitIcon

/*
 * The three prompts an edit can raise, in one bar shape: what the user has to decide takes the
 * leading slot, a close square sits on the right.
 *
 * - **Restore** — the edit is applied and can be taken back. The theme accent, the Undo glyph,
 *   rising in place, and the label is the inverse: "Restore queue", "Restore X".
 * - **Confirm** — the edit can never be taken back, so it is asked first. Red, the action keeps its
 *   own glyph, and the label is a question: "Clear cache?", "Sign out?".
 *
 * Tone follows what the press does, not how loud the bar is: accent is the one action on offer, red
 * is the action that cannot be taken back, and grey is left to the close square — the one thing
 * that is not a choice. The square must not share a tone with a restore, or the bar shows two
 * buttons of equal weight and only the label says which one changes the world.
 *
 * The close square **never changes the world**. In a restore the edit stays; in a confirm nothing
 * happens because nothing has happened yet. That is why one glyph can accept in one bar and cancel
 * in the next: it always means "take this bar away". The Back key does the same thing and stays on
 * the page — see [PromptBack]. The cursor lands on the square in both, so Enter is always the press
 * that changes nothing.
 *
 * Apps resolve their own strings; the constructors take plain values. The visible-time window of a
 * restore is the [UndoWindow] the screen already owns — these bars only say what it looks like.
 */

/**
 * The key of the close square in every prompt bar. It is the same string everywhere on purpose:
 * one prompt owns the bar at a time, and the square means the same thing in all of them, so the
 * bar morphs it in place instead of swapping one square for another — and [PromptBack] can name it
 * without every call site passing its own key.
 */
const val PROMPT_CLOSE_KEY = "promptClose"

/**
 * The offer bar: the named inverse ([SideAction.restore]) takes the leading slot, a close square
 * accepts the change by taking the bar away. [onDismiss] is what leaving the bar means — the edit
 * stays applied; wire it to the window's commit.
 */
fun restoreBar(
    restore: SideAction,
    onDismiss: () -> Unit,
    closeDescription: String? = null
): List<SideAction> = listOf(restore, promptClose(closeDescription ?: SidekitStrings.get(R.string.sk_sidekit_prompt_dismiss, "Dismiss"), onDismiss))

/**
 * The confirmation bar: the destructive action ([SideAction.confirm]) takes the leading slot, the
 * close square is "no" — nothing was written, so there is nothing to take back. [onCancel] only
 * takes the bar away; the page stays where it was.
 */
fun confirmBar(
    confirm: SideAction,
    onCancel: () -> Unit,
    closeDescription: String? = null
): List<SideAction> = listOf(confirm, promptClose(closeDescription ?: SidekitStrings.get(R.string.sk_sidekit_prompt_dismiss, "Dismiss"), onCancel))

private fun promptClose(description: String, onClick: () -> Unit) = SideAction.square(
    key = PROMPT_CLOSE_KEY,
    icon = SidekitIcon.Close,
    contentDescription = description,
    tone = ActionTone.Muted,
    onClick = onClick
)

/**
 * Binds a prompt to the keys: Back closes it and stays on the page, and the cursor lands on the
 * close square so Enter is the press that changes nothing and Left is the only step before the
 * decision. A restore's decision is the edit it already made; a confirm's is the edit it has not.
 *
 * The cursor also goes back where it came from once the prompt is gone: [returnTo] names the row
 * that took the place of a removed one, and when it is absent or cannot take focus the page's own
 * memory decides. A prompt must never leave the keypad on a bar that is no longer showing.
 *
 * One prompt owns the Back key while it is live, so a screen with two prompts keeps them exclusive
 * and passes the one that is showing. A host that stacks its own Back consumers (a global prompt
 * that outlives the page) wraps this itself; the stack lives in the host, not here.
 */
@Composable
fun PromptBack(
    live: Boolean,
    onDismiss: () -> Unit,
    returnTo: (() -> Boolean)? = null
) {
    val chrome = LocalChrome.current
    val back by rememberUpdatedState(returnTo)
    BackHandler(enabled = live, onBack = onDismiss)
    LaunchedEffect(live) {
        if (!live) return@LaunchedEffect
        // Remember the row the user was on, so closing the prompt can put them back on it.
        chrome?.saveContentFocus()
        // The new slots exist a frame after the state flips: the host refuses a key it has not
        // built yet, so retry a few frames instead of guessing when the bar is ready.
        repeat(3) {
            withFrameNanos { }
            if (chrome?.focusActionBar(PROMPT_CLOSE_KEY) == true) return@LaunchedEffect
        }
    }
    var wasLive by remember { mutableStateOf(false) }
    LaunchedEffect(live) {
        if (live) {
            wasLive = true
            return@LaunchedEffect
        }
        if (!wasLive) return@LaunchedEffect
        wasLive = false
        // The bar has to leave composition before the page can take the cursor back.
        withFrameNanos { }
        if (back?.invoke() != true) chrome?.restoreContentFocus()
    }
}
