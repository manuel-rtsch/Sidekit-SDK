package hrln.interactive.sidekit.design.action

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Undo has one shape: the bar keeps its two slots and the exit never moves. While a delete can be
 * taken back the right slot offers "Undo" instead of the main action; the main action returns when
 * the window closes. (The drift check — no app hand-builds an Undo action — lives in
 * `sidekit-conventions`.)
 */
class UndoBarShapeTest {

    private fun action(key: String, label: String) = SideAction(key, label) {}

    @Test
    fun `undo joins the primary on the right and adds nothing else`() {
        val bar = undoBar(continueWith = action("new", "New"), undo = SideAction.undo {})
        assertEquals(listOf("new", "undo"), bar.map { it.key })
    }

    @Test
    fun `the primary keeps the left slot and the exit steps aside`() {
        val bar = undoBar(continueWith = action("compose", "Compose"), undo = SideAction.undo {})
        assertEquals(listOf("compose", "undo"), bar.map { it.key })
        assertEquals(2, bar.size)
    }

    @Test
    fun `the bar is unchanged when there is nothing to undo`() {
        val bar = undoBar(continueWith = action("back", "Back"), undo = null)
        assertEquals(listOf("back"), bar.map { it.key })
    }

    @Test
    fun `a draft never grows an undo button`() {
        val bar = undoBar(continueWith = action("send", "Send"), undo = null)
        assertEquals(listOf("send"), bar.map { it.key })
    }
}
