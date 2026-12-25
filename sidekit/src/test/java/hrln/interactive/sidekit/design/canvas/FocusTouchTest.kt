package hrln.interactive.sidekit.design.canvas

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FocusTouchTest {
    @Test
    fun `a kept focus belongs to the gesture that claimed it`() {
        val touch = FocusTouch()

        assertFalse(touch.consumeKeepFocus())
        touch.keepFocus()
        assertTrue(touch.consumeKeepFocus())
        assertFalse(touch.consumeKeepFocus())

        touch.keepFocus()
        touch.reset()
        assertFalse(touch.consumeKeepFocus())
    }
}
