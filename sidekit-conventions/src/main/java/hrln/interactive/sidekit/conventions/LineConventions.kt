package hrln.interactive.sidekit.conventions

import java.io.File

/**
 * Line-level conventions: rules a single line can settle, for drift the shape-by-construction API
 * cannot prevent by itself. Every function returns violations formatted as
 * `"FileName.kt:line the-line"`, empty when the source complies.
 */
object LineConventions {

    fun bannedLines(files: List<File>, banned: (String) -> Boolean): List<String> = files.flatMap { file ->
        file.readLines()
            .withIndex()
            .filter { (_, line) -> banned(line) }
            .map { (index, line) -> "${file.name}:${index + 1} ${line.trim()}" }
    }

    /**
     * A transient message has one shape: a dense `Muted` notice that dismisses on tap, built by
     * `withNotice`. A hand-built `SideAction("notice", ...)` is that convention drifting.
     */
    fun handbuiltNotices(files: List<File>): List<String> = bannedLines(files) { it.contains("SideAction(") && it.contains("\"notice\"") }

    /**
     * The one legal notice shape belongs to the SDK's `withNotice`. An app declaring its own means
     * the shape can diverge per screen, which is exactly what the convention forbids.
     */
    fun ownWithNoticeDefinitions(files: List<File>): List<String> = bannedLines(files) { it.contains("fun withNotice(") }

    /**
     * Undo has one shape too (`undoBar`). A hand-built `SideAction("Undo", ...)` — literal or
     * through a string resource — is the convention drifting.
     */
    fun handbuiltUndos(files: List<File>, strings: EnglishStrings): List<String> = bannedLines(files) { it.contains("SideAction(") && (it.contains("\"Undo\"") || "Undo" in strings.referencedIn(it)) }

    /**
     * The list is the navigation surface and the action bar is the action surface; an in-body line
     * button is a third surface. Which scopes may not use one is the consumer's call — pass it the
     * files it wants judged.
     */
    fun lineButtons(files: List<File>): List<String> = bannedLines(files) { it.contains("SidekitLineButton(") }
}
