package ma7moud3ly.fast.compose.playground.feature.playground

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.launch
import ma7moud3ly.fast.compose.playground.feature.playground.dialog.ShareDialog
import ma7moud3ly.fast.compose.playground.feature.playground.model.PlaygroundEvent
import ma7moud3ly.fast.compose.playground.platform.rememberCopyText
import ma7moud3ly.fast.compose.playground.ui.theme.codeFontFamily
import ma7moud3ly.fast.compose.playground.ui.theme.serifFontFamily
import ma7moud3ly.fast.compose.ui.ComposeCode
import ma7moud3ly.fast.compose.ui.rememberFullRegistry

/** The background of a line with an error, in the editor. */
private const val ERROR_LINE_COLOR = 0x40E53935L

/**
 * The playground: keeps [code] up to date with the editor, marks the lines with errors, opens the logs when there are
 * problems, and carries out the events that need the screen, such as opening the share dialog.
 */
@Composable
fun PlaygroundScreen(
    viewModel: PlaygroundViewModel,
    code: ComposeCode
) {
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copyText = rememberCopyText()
    // The web preview has no system fonts: the generic families would all fall back to the same
    // default face. Override them here, on the host side, with the real bundled faces. The library
    // registers its own `Serif`/`Monospace` first, but the registry checks this registry's entries
    // before its parent's, so these win. Android is unaffected: its system fonts already work.
    // The families are built here, outside the registry lambda, because that lambda is not a
    // composable and cannot call `serifFontFamily()` / `codeFontFamily()` itself.
    val serifFont = serifFontFamily()
    val codeFont = codeFontFamily()
    // TEMP SWAP TEST (2026-11-30): Serif and Monospace deliberately swapped, plus Color.Red mapped
    // to Blue, to tell whether the registry override reaches the preview at all. If the two News
    // lines swap styles, the override works and the problem is the font object itself; if Red text
    // turns blue but fonts do not swap, the registry works and only the fonts fail; if nothing
    // changes, the override is not applied at all.
    val registry = rememberFullRegistry {
        constants<FontFamily.Companion>(
            "Serif" to codeFont,
            "Monospace" to serifFont
        )
        constants<Color.Companion>(
            "Red" to Color.Blue
        )
    }
    val codeState = viewModel.codeState
    val problems = code.diagnostics.size + code.logs.count { it.isError || it.isWarning }

    // The font arrives once its files are loaded; pass each new value to the editor.
    LaunchedEffect(codeFont) {
        viewModel.setCodeFont(codeFont)
    }
    LaunchedEffect(codeState.code) {
        code.update(codeState.code)
    }
    LaunchedEffect(code.diagnostics, code.errorLines) {
        codeState.clearHighlights()
        (code.diagnostics.map { it.span.line } + code.errorLines).distinct().forEach {
            codeState.toggleHighlight(it, ERROR_LINE_COLOR)
        }
    }
    LaunchedEffect(problems > 0) {
        viewModel.onProblemsChange(problems > 0)
    }

    // the link the share dialog shows; it opens once the code is compressed into it
    var shareLink by remember { mutableStateOf<String?>(null) }
    shareLink?.let { link ->
        ShareDialog(
            link = link,
            onCopy = copyText,
            onDismiss = { shareLink = null }
        )
    }

    PlaygroundContent(
        codeState = codeState,
        settings = viewModel.editorSettings,
        code = code,
        registry = registry,
        theme = viewModel.theme,
        mode = viewModel.mode,
        split = viewModel.split,
        fontSize = viewModel.fontSize,
        canUndo = viewModel.canUndo,
        canRedo = viewModel.canRedo,
        showLogs = viewModel.showLogs,
        runs = viewModel.runs,
        problems = problems,
        snackBarHostState = snackBarHostState,
        uiEvents = { event ->
            when (event) {
                is PlaygroundEvent.Share -> scope.launch { shareLink = viewModel.link() }
                is PlaygroundEvent.Restart, is PlaygroundEvent.OpenExample -> {
                    code.clearLogs()
                    viewModel.onEvent(event)
                }

                else -> viewModel.onEvent(event)
            }
        }
    )
}
