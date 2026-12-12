package hrln.interactive.sidekit.conventions

import java.io.File

/**
 * One `SideAction(...)` call found in a source file, with the label and tone read out of the
 * source text.
 */
data class ActionCall(
    val fileName: String,
    val line: Int,
    /** The literal labels the call can render, with `R.string.*` references resolved. */
    val labels: List<String>,
    /**
     * The literal `ActionTone.*` the call passes, [ActionCalls.COMPUTED] when the tone is worked
     * out at runtime, or null when the call passes none.
     */
    val tone: String?,
    /** The call's argument list, for consumers that need more than label and tone. */
    val body: String
)

/**
 * Finds every `SideAction(...)` call in a source tree and reads its label and tone.
 *
 * Source-scanning rather than reflection: action bars are built inside composables, so the only
 * place the label and the tone sit next to each other is the source itself. The rules that judge
 * what they find live in [ActionToneConventions]; this scanner deliberately makes no judgement.
 */
object ActionCalls {

    /** The tone value meaning "worked out at runtime"; tone rules skip calls carrying it. */
    const val COMPUTED = "computed"

    private val callStart = Regex("""SideAction(?:\.\w+)?\(""")

    // The tone argument, if it is a literal. Null when absent; COMPUTED when a screen works the
    // tone out at runtime (the ported apps map the original app's tone) — nothing to assert there.
    private fun toneOf(args: List<String>): String? {
        val arg = args.firstOrNull { it.trimStart().startsWith("tone") } ?: return null
        return Regex("""ActionTone\.(Primary|Secondary|Destructive|Muted)""").find(arg)?.value ?: COMPUTED
    }

    // The role factory, if any (SideAction.save / send / delete / cancel / undo), fixes the tone
    // in one place; a call through one has nothing to get wrong.
    private fun roleOf(callee: String): String? = Regex("""SideAction\.(save|send|delete|cancel|undo)\(""").matchEntire(callee)?.groupValues?.get(1)

    fun scan(files: List<File>, strings: EnglishStrings = EnglishStrings.empty): List<ActionCall> = files.flatMap { file ->
        val text = file.readText()
        callStart.findAll(text).mapNotNull { match ->
            val open = match.range.last
            val close = matchingParen(text, open) ?: return@mapNotNull null
            val body = text.substring(open + 1, close)
            val args = splitTopLevel(body)
            // SideAction(key, label, ...): the label is the second argument.
            val labelExpr = args.getOrNull(1)?.let { it.substringAfter("label =", it).trim() }
                ?: return@mapNotNull null
            val labels = (
                Regex("\"((?:[^\"\\\\]|\\\\.)*)\"").findAll(labelExpr).map { it.groupValues[1] }.toList() +
                    strings.referencedIn(labelExpr)
                ).filter { it.isNotBlank() }
            if (labels.isEmpty()) return@mapNotNull null
            ActionCall(
                fileName = file.name,
                line = text.take(match.range.first).count { it == '\n' } + 1,
                labels = labels,
                tone = if (roleOf(match.value) != null) COMPUTED else toneOf(args),
                body = body
            )
        }.toList()
    }

    private fun matchingParen(text: String, open: Int): Int? {
        var depth = 0
        var i = open
        while (i < text.length) {
            when (text[i]) {
                '"' -> {
                    i = skipString(text, i)
                }

                '\'' -> {
                    i = skipChar(text, i)
                }

                '(' -> depth++

                ')' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
            i++
        }
        return null
    }

    /** The index of the `"` closing the literal that starts at [start], or the last index. */
    private fun skipString(text: String, start: Int): Int {
        var i = start + 1
        while (i < text.length) {
            when {
                text[i] == '\\' -> i += 2
                text[i] == '"' -> return i
                else -> i++
            }
        }
        return text.length - 1
    }

    /** The index of the `'` closing the char literal that starts at [start], or the last index. */
    private fun skipChar(text: String, start: Int): Int {
        var i = start + 1
        while (i < text.length) {
            when {
                text[i] == '\\' -> i += 2
                text[i] == '\'' -> return i
                else -> i++
            }
        }
        return text.length - 1
    }

    /** Splits an argument list on top-level commas, ignoring commas inside strings and nested calls. */
    private fun splitTopLevel(body: String): List<String> {
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var depth = 0
        var i = 0
        while (i < body.length) {
            val c = body[i]
            when {
                c == '"' -> {
                    val end = skipString(body, i)
                    current.append(body, i, end + 1)
                    i = end
                }

                c == '\'' -> {
                    val end = skipChar(body, i)
                    current.append(body, i, end + 1)
                    i = end
                }

                c in "([{" -> {
                    depth++
                    current.append(c)
                }

                c in ")]}" -> {
                    depth--
                    current.append(c)
                }

                c == ',' && depth == 0 -> {
                    out += current.toString()
                    current.clear()
                }

                else -> current.append(c)
            }
            i++
        }
        if (current.isNotBlank()) out += current.toString()
        return out
    }
}
