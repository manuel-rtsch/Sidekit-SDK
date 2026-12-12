package hrln.interactive.sidekit.conventions

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/**
 * The English text of app string resources, for source-scanning convention tests: a label written
 * as `stringResource(R.string.mail_delete)` is checked as the "Delete" it shows.
 *
 * Apps build one from their own `res/values` directory via [EnglishStrings.fromResValues] and pass
 * it to [ActionCalls.scan]; the kit itself never assumes a particular resource layout.
 */
class EnglishStrings private constructor(private val byName: Map<String, String>) {

    private val reference = Regex("""R\.string\.(\w+)""")

    /** The English text of every `R.string.*` named in [expression]. */
    fun referencedIn(expression: String): List<String> = reference.findAll(expression).mapNotNull { byName[it.groupValues[1]] }.toList()

    companion object {
        /** For consumers whose labels are plain string literals. */
        val empty = EnglishStrings(emptyMap())

        fun of(byName: Map<String, String>) = EnglishStrings(byName)

        /** Reads every `<string>` name/value pair from an Android `res/values` directory. */
        fun fromResValues(dir: File): EnglishStrings {
            require(dir.isDirectory) { "${dir.path} is not a directory" }
            val strings = dir.listFiles { f -> f.extension == "xml" }.orEmpty().flatMap { file ->
                val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
                val nodes = doc.getElementsByTagName("string")
                (0 until nodes.length).map { nodes.item(it) as Element }
                    .map { it.getAttribute("name") to it.textContent.replace("\\'", "'").replace("\\\"", "\"") }
            }.toMap()
            return EnglishStrings(strings)
        }
    }
}

/** Locates the source trees a convention test scans. */
object ConventionSources {

    /**
     * The Kotlin files under [projectRelativePath] (e.g. `app/src/main/java`), found by walking up
     * from the working directory — the same lookup Gradle test tasks run from.
     */
    fun kotlinFilesUnder(projectRelativePath: String, start: File = File("").absoluteFile): List<File> = findDir(projectRelativePath, start)
        .walkTopDown()
        .filter { it.isFile && it.extension == "kt" }
        .toList()

    /** The app's English string resources; see [EnglishStrings]. */
    fun englishStrings(
        projectRelativePath: String = "app/src/main/res/values",
        start: File = File("").absoluteFile
    ): EnglishStrings = EnglishStrings.fromResValues(findDir(projectRelativePath, start))

    private fun findDir(projectRelativePath: String, start: File): File {
        var dir: File? = start
        while (dir != null) {
            val candidate = File(dir, projectRelativePath)
            if (candidate.isDirectory) return candidate
            dir = dir.parentFile
        }
        error("Could not find $projectRelativePath from ${start.path}")
    }
}
