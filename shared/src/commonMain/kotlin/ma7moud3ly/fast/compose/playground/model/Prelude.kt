package ma7moud3ly.fast.compose.playground.model

import ma7moud3ly.fast.compose.interpreter.SourceFile
import ma7moud3ly.fast.compose.interpreter.SourceProvider
import ma7moud3ly.fast.compose.playground.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** The package the prelude files declare; editor code imports from it, e.g. `import com.example.ui.theme.AppTheme`. */
private const val PRELUDE_PACKAGE = "com.example.ui.theme"

/** The prelude files among the compose resources, under `files/prelude/`. */
private val PRELUDE_FILES = listOf("Theme.kt", "Color.kt", "Type.kt")

/**
 * The user's own theme code (AppTheme, its colors and typography), served to previews as extra project files so it
 * does not have to be pasted into the editor. The files live in `composeResources/files/prelude/`; replace them
 * there to update the theme. Only [PRELUDE_PACKAGE] is served: names imported from anywhere else keep the old
 * behaviour (bindings or stand-ins, no missing-import warnings).
 */
@OptIn(ExperimentalResourceApi::class)
object PreludeSources : SourceProvider {

    /** The prelude files' text by file name, read once. */
    private var texts: Map<String, String>? = null

    override suspend fun find(packageName: String, name: String): SourceFile? {
        if (packageName != PRELUDE_PACKAGE) return null
        val loaded = texts ?: PRELUDE_FILES.associateWith { file ->
            Res.readBytes("files/prelude/$file").decodeToString()
        }.also { texts = it }
        // a top-level declaration of [name]: `fun AppTheme`, `val primaryLight`, `data class ColorFamily`, …
        val declaration = Regex(
            """(?m)^(?:private\s+|internal\s+)?(?:data\s+class|class|object|fun|val|var)\s+""" +
                Regex.escape(name) + """\b"""
        )
        val file = PRELUDE_FILES.firstOrNull { declaration.containsMatchIn(loaded.getValue(it)) } ?: return null
        return SourceFile("prelude/$file", loaded.getValue(file))
    }

    override suspend fun isProjectPackage(packageName: String): Boolean = packageName == PRELUDE_PACKAGE
}
