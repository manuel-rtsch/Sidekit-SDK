package hrln.interactive.sidekit.design.action

import hrln.interactive.sidekit.design.icons.SidekitIcon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/**
 * The shape of a prompt bar, pinned where the shape lives: what the user has to decide takes the
 * leading slot, a grey close square on the right never changes the world, and the two tones never
 * collide — or the bar shows two buttons of equal weight and only the label says which one changes
 * the world. Apps build prompts with [restoreBar]/[confirmBar]; these tests are why they can.
 */
class PromptShapeTest {

    @Test
    fun `a restore bar offers the inverse and a grey close square that changes nothing`() {
        var restored = false
        var dismissed = false
        val bar = restoreBar(
            restore = SideAction.restore(contentDescription = "Restore Buy carrots", onClick = { restored = true }),
            onDismiss = { dismissed = true }
        )
        assertEquals(listOf("restore", PROMPT_CLOSE_KEY), bar.map { it.key })
        val offer = bar.first()
        assertEquals(ActionTone.Primary, offer.tone)
        assertEquals(ActionMotion.Up, offer.motion)
        bar.last().let { close ->
            assertEquals(ActionTone.Muted, close.tone)
            assertNotEquals(offer.tone, close.tone)
            assertEquals("Dismiss", close.description)
            close.onClick()
        }
        assertEquals(true, dismissed)
        assertEquals(false, restored)
    }

    @Test
    fun `a confirm bar asks in red, keeps the act's own glyph, and cancels with the square`() {
        var confirmed = false
        var cancelled = false
        val bar = confirmBar(
            confirm = SideAction.confirm("confirmClear", "Clear All Ticked?", "Delete all ticked reminders", icon = SidekitIcon.DeleteForever, onClick = { confirmed = true }),
            onCancel = { cancelled = true }
        )
        assertEquals(listOf("confirmClear", PROMPT_CLOSE_KEY), bar.map { it.key })
        val ask = bar.first()
        assertEquals(ActionTone.Destructive, ask.tone)
        assertEquals(SidekitIcon.DeleteForever, ask.icon)
        assertEquals("Delete all ticked reminders", ask.description)
        bar.last().onClick()
        assertEquals(true, cancelled)
        assertEquals(false, confirmed)
    }

    @Test
    fun `a confirm without a glyph stays glyphless — the colour is the warning, not the shape`() {
        val ask = SideAction.confirm("signOut", "Sign out?", onClick = {})
        assertEquals(null, ask.icon)
        assertEquals(ActionTone.Destructive, ask.tone)
    }
}
