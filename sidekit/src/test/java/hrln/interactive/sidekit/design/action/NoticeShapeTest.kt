package hrln.interactive.sidekit.design.action

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A transient message has one shape: the bar is replaced by a single dense Muted notice that
 * dismisses on tap. Screens ask for it with [withNotice] instead of hand-building the action, so
 * the same save/delete/error feedback appears in the same place across every Sidekit app — this is
 * the shape that API has to keep honouring. (The drift check — no app hand-builds a notice — lives
 * in `sidekit-conventions`.)
 */
class NoticeShapeTest {

    private fun action(key: String, label: String) = SideAction(key, label) {}

    @Test
    fun `a notice replaces the bar with one dismissible message`() {
        val bar = withNotice("Saved", {}, listOf(action("back", "Back"), action("save", "Save")))
        assertEquals(1, bar.size)
        val notice = bar.single()
        assertEquals("notice", notice.key)
        assertEquals("Saved", notice.label)
        assertEquals(ActionTone.Muted, notice.tone)
        assertTrue(notice.dense)
        assertEquals(ActionMotion.Up, notice.motion)
        assertEquals(NoticeKind.Other.autoDismissMs, notice.autoDismissMs)
    }

    @Test
    fun `a success notice leaves sooner than an error`() {
        val success = withNotice("Saved", {}, emptyList(), NoticeKind.Success).single()
        val other = withNotice("Could not save", {}, emptyList(), NoticeKind.Other).single()
        assertEquals(2_000L, success.autoDismissMs)
        assertEquals(5_000L, other.autoDismissMs)
    }

    @Test
    fun `no notice leaves the bar alone`() {
        val actions = listOf(action("back", "Back"), action("save", "Save"))
        assertSame(actions, withNotice(null, {}, actions))
    }
}
