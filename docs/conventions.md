# Running the design conventions in your app

`docs/design/` is the written contract. `sidekit-conventions` is the checkable part of it: a
plain-Kotlin artifact whose rules scan your app's Kotlin sources and report violations. Run them
in your unit-test suite and they run in your CI.

## Depend on it

```kotlin
// Gradle (GitHub Pages repository as configured for the other Sidekit artifacts)
testImplementation("hrln.interactive.sidekit:sidekit-conventions:<version>")
```

The kit has no Android or Compose dependency, so convention tests stay fast.

## What it checks

| Rule | Convention |
|---|---|
| `ActionToneConventions.destructiveViolations` | a destructive label ("Delete", "Erase", …) must pass `tone = ActionTone.Destructive` |
| `ActionToneConventions.commitViolations` | a commit label ("Save", "Send", "Done", …) must pass `tone = ActionTone.Secondary` |
| `ActionToneConventions.reversingViolations` | a reversing label ("Cancel", "Undo") must pass `tone = ActionTone.Muted` |
| `LineConventions.handbuiltNotices` | notices are built with `withNotice`, never as a hand-built `SideAction("notice", …)` |
| `LineConventions.ownWithNoticeDefinitions` | the one notice shape belongs to the SDK; an app never declares its own `withNotice` |
| `LineConventions.handbuiltUndos` | Undo is built with `SideAction.undo` and placed with `undoBar` |
| `LineConventions.lineButtons` | no in-body `SidekitLineButton` in scopes where the list is the navigation surface |

Source-scanning rather than reflection because action bars are built inside composables: the only
place the label and the tone sit next to each other is the source itself. Labels written as
`stringResource(R.string.x)` are resolved through your `res/values` via `EnglishStrings`, so a rule
judges the label the user sees.

## Wire it up

```kotlin
class MyConventionTest {

    private val rules = ActionToneRules(
        destructive = setOf("delete", "remove"),      // your app's vocabulary
        commit = setOf("save", "send"),
        reversing = setOf("cancel", "undo"),
        // "File.kt:Label" entries that share a word with a commit action but are not one.
        commitHomonyms = emptySet(),
    )

    @Test
    fun `destructive actions use the destructive tone`() {
        val offences = ActionToneConventions.destructiveViolations(actions(), rules)
        assertTrue(offences.joinToString("\n"), offences.isEmpty())
    }

    private fun actions() = ActionCalls.scan(
        ConventionSources.kotlinFilesUnder("app/src/main/java/com/example"),
        ConventionSources.englishStrings(),
    )
}
```

Tone rules skip calls whose tone is worked out at runtime (`computed`), and the commit rule honours
your homonym list — the kit cannot know which of *your* labels are homonyms.

## Notes

- The scanner is deliberately tolerant: it finds `SideAction(...)` and `SideAction.role(...)` calls
  by text, skipping parens and commas inside string literals. Deliberately formatted or
  generated call sites it cannot read are a reason to keep the call literal, not to relax the rule.
- Every function returns violations as `"File.kt:line …"` strings; assert them empty in your test
  with guidance text of your own. Start by verifying a violation actually fails — a convention test
  that has never caught anything may be passing vacuously.