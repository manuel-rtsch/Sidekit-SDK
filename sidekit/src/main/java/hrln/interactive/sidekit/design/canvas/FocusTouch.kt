package hrln.interactive.sidekit.design.canvas

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/**
 * The one gesture on the canvas that must keep the keypad cursor: a tap in a text input. A passive
 * control drops the cursor on touch (see [SidekitCanvas]); a text field marks its own press before
 * the canvas sees the same gesture, so the field keeps its focus, its T9 session and its caret
 * instead of being unfocused and focused again around a word it is still settling.
 */
@Stable
internal class FocusTouch {
    private var keep = false

    fun keepFocus() {
        keep = true
    }

    fun consumeKeepFocus(): Boolean {
        val kept = keep
        keep = false
        return kept
    }

    fun reset() {
        keep = false
    }
}

internal val LocalFocusTouch = staticCompositionLocalOf<FocusTouch?> { null }

/** Called by the text input on the Main pass, before the canvas's parent Main pass runs. */
internal fun Modifier.keepTextEntryFocus(focusTouch: FocusTouch?): Modifier = if (focusTouch == null) {
    this
} else {
    pointerInput(focusTouch) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            focusTouch.keepFocus()
        }
    }
}
