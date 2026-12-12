package hrln.interactive.sidekit.conventions

/**
 * The app's vocabulary for the tone conventions in `docs/design/actions.md`, so the same rules can
 * judge any app: which labels name destruction, which name a commit, and which share a word with a
 * commit action but are not one.
 */
data class ActionToneRules(
    /** Labels that name destruction; the action must carry `ActionTone.Destructive`. */
    val destructive: Set<String>,
    /** Labels that name a commit; the action must carry `ActionTone.Secondary`. */
    val commit: Set<String>,
    /** Labels that back out of something; the action must carry `ActionTone.Muted`. */
    val reversing: Set<String>,
    /**
     * `"FileName.kt:Label"` entries that share a word with a commit action but are not one — a
     * bookmark toggle called Save, or a Done that leaves an arrange mode. The app knows which of
     * its own labels are homonyms; the rule cannot.
     */
    val commitHomonyms: Set<String> = emptySet()
)

/**
 * The tone conventions as rules over `ActionCall`s. Every function returns violations formatted as
 * `"FileName.kt:line labels tone"`, empty when the source complies; the consumer test turns them
 * into an assertion with its own guidance text.
 *
 * Calls whose tone is computed at runtime (`ActionCalls.COMPUTED`) are never violations: they map
 * the tone through from the source app's design and there is nothing to assert in the source.
 */
object ActionToneConventions {

    /** Destructive actions use the destructive tone. */
    fun destructiveViolations(calls: List<ActionCall>, rules: ActionToneRules): List<String> = calls
        .filter { call ->
            call.tone != ActionCalls.COMPUTED &&
                call.labels.any { it.lowercase() in rules.destructive } &&
                call.tone != "ActionTone.Destructive"
        }
        .map { violation(it) }

    /** Commit actions use the secondary tone. */
    fun commitViolations(calls: List<ActionCall>, rules: ActionToneRules): List<String> = calls.mapNotNull { call ->
        val label = call.labels.firstOrNull { it.lowercase() in rules.commit } ?: return@mapNotNull null
        val homonym = "${call.fileName}:$label" in rules.commitHomonyms
        if (call.tone == ActionCalls.COMPUTED || homonym || call.tone == "ActionTone.Secondary") {
            null
        } else {
            violation(call)
        }
    }

    /** Reversing actions use the muted tone. */
    fun reversingViolations(calls: List<ActionCall>, rules: ActionToneRules): List<String> = calls
        .filter { call ->
            call.tone != ActionCalls.COMPUTED &&
                call.labels.any { it.lowercase() in rules.reversing } &&
                call.tone != "ActionTone.Muted"
        }
        .map { violation(it) }

    private fun violation(call: ActionCall) = "${call.fileName}:${call.line} ${call.labels} ${call.tone}"
}
