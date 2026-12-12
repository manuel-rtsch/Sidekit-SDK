package hrln.interactive.sidekit.conventions

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * The kit judges other people's source, so it has to prove it reads its own sample source
 * correctly first: a rule that silently misses calls would make every consumer's convention test
 * pass vacuously.
 */
class ActionCallsTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun source(name: String, content: String): List<File> = listOf(tmp.newFile(name).apply { writeText(content) })

    @Test
    fun `reads the label and the literal tone out of a call`() {
        val calls = ActionCalls.scan(
            source("Screen.kt", """SideAction("back", "Back", tone = ActionTone.Muted) {}""")
        )
        val call = calls.single()
        assertEquals("Screen.kt", call.fileName)
        assertEquals(1, call.line)
        assertEquals(listOf("Back"), call.labels)
        assertEquals("ActionTone.Muted", call.tone)
    }

    @Test
    fun `a role factory fixes the tone, so it reports computed`() {
        val calls = ActionCalls.scan(source("Screen.kt", """SideAction.delete("k", "Delete") {}"""))
        assertEquals(ActionCalls.COMPUTED, calls.single().tone)
    }

    @Test
    fun `a tone worked out at runtime is computed, not a literal`() {
        val calls = ActionCalls.scan(source("Screen.kt", """SideAction("k", "Delete", tone = tone) {}"""))
        assertEquals(ActionCalls.COMPUTED, calls.single().tone)
    }

    @Test
    fun `parens and commas inside the label do not fool the scanner`() {
        val calls = ActionCalls.scan(
            source("Screen.kt", """SideAction("k", "Save (\"really\"), ok", tone = ActionTone.Secondary) {}""")
        )
        val call = calls.single()
        // The scanner reads source text; it does not unescape Kotlin string literals.
        assertEquals(listOf("Save (\\\"really\\\"), ok"), call.labels)
        assertEquals("ActionTone.Secondary", call.tone)
    }

    @Test
    fun `string resources resolve to the English they show`() {
        val calls = ActionCalls.scan(
            source("Screen.kt", """SideAction("k", stringResource(R.string.mail_delete)) {}"""),
            EnglishStrings.of(mapOf("mail_delete" to "Delete"))
        )
        assertEquals(listOf("Delete"), calls.single().labels)
    }

    @Test
    fun `a call without a literal label is skipped`() {
        val calls = ActionCalls.scan(source("Screen.kt", """SideAction("k", label = labelFromState()) {}"""))
        assertTrue(calls.isEmpty())
    }
}

class ActionToneConventionsTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val rules = ActionToneRules(
        destructive = setOf("delete"),
        commit = setOf("save"),
        reversing = setOf("cancel"),
        commitHomonyms = setOf("WebBrowserScreen.kt:Save")
    )

    private fun violations(content: String, file: String = "NotesScreen.kt") = ActionToneConventions.commitViolations(
        ActionCalls.scan(listOf(tmp.newFile(file).apply { writeText(content) })),
        rules
    )

    @Test
    fun `a mis-toned commit action is a violation`() {
        assertTrue(violations("""SideAction("k", "Save", tone = ActionTone.Muted) {}""").isNotEmpty())
    }

    @Test
    fun `a correctly toned commit action is not`() {
        assertTrue(violations("""SideAction("k", "Save", tone = ActionTone.Secondary) {}""").isEmpty())
    }

    @Test
    fun `a listed homonym is not a violation`() {
        assertTrue(
            violations("""SideAction("k", "Save", tone = ActionTone.Muted) {}""", "WebBrowserScreen.kt")
                .isEmpty()
        )
    }

    @Test
    fun `the destructive rule reports file line labels and tone`() {
        val file = tmp.newFile("TrashScreen.kt").apply {
            writeText("""SideAction("k", "Delete", tone = ActionTone.Muted) {}""")
        }
        val violations = ActionToneConventions.destructiveViolations(
            ActionCalls.scan(listOf(file)),
            rules.copy(commitHomonyms = emptySet())
        )
        assertEquals(listOf("TrashScreen.kt:1 [Delete] ActionTone.Muted"), violations)
    }
}

class LineConventionsTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun files(content: String): List<File> = listOf(tmp.newFile("Screen.kt").apply { writeText(content) })

    @Test
    fun `hand-built notices are found`() {
        val violations = LineConventions.handbuiltNotices(files("""SideAction("notice", "Saved") {}"""))
        assertEquals(listOf("Screen.kt:1 SideAction(\"notice\", \"Saved\") {}"), violations)
    }

    @Test
    fun `a legal notice shape is not a violation`() {
        assertTrue(LineConventions.handbuiltNotices(files("""val bar = withNotice("Saved", {})""")).isEmpty())
    }

    @Test
    fun `hand-built undos are found through resources too`() {
        val strings = EnglishStrings.of(mapOf("undo" to "Undo"))
        val violations = LineConventions.handbuiltUndos(files("""SideAction("k", stringResource(R.string.undo)) {}"""), strings)
        assertEquals(1, violations.size)
    }
}
