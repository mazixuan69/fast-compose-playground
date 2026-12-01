package ma7moud3ly.fast.compose.playground.feature.playground

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ma7moud3ly.fast.compose.playground.feature.playground.dialog.ShareDialog
import ma7moud3ly.fast.compose.playground.feature.playground.model.PlaygroundEvent
import ma7moud3ly.fast.compose.playground.platform.currentPlatform
import ma7moud3ly.fast.compose.playground.platform.isAndroid
import ma7moud3ly.fast.compose.playground.platform.rememberCopyText
import ma7moud3ly.fast.compose.playground.ui.theme.PreviewFontData
import ma7moud3ly.fast.compose.playground.ui.theme.cachedFontBytes
import ma7moud3ly.fast.compose.playground.ui.theme.codeFontFamily
import ma7moud3ly.fast.compose.playground.ui.theme.codeNeedsCjkFont
import ma7moud3ly.fast.compose.playground.ui.theme.fetchFontBytes
import ma7moud3ly.fast.compose.playground.ui.theme.fontFamilyFromBytes
import ma7moud3ly.fast.compose.playground.ui.theme.previewFontMappings
import ma7moud3ly.fast.compose.playground.ui.theme.remoteFontsNeededFor
import ma7moud3ly.fast.compose.playground.resources.Res
import ma7moud3ly.fast.compose.ui.ComposeCode
import ma7moud3ly.fast.compose.ui.rememberFullRegistry
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** The background of a line with an error, in the editor. */
private const val ERROR_LINE_COLOR = 0x40E53935L

/**
 * The playground: keeps [code] up to date with the editor, marks the lines with errors, opens the logs when there are
 * problems, and carries out the events that need the screen, such as opening the share dialog.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun PlaygroundScreen(
    viewModel: PlaygroundViewModel,
    code: ComposeCode
) {
    val snackBarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copyText = rememberCopyText()
    val codeState = viewModel.codeState
    val codeFont = codeFontFamily()
    val problems = code.diagnostics.size + code.logs.count { it.isError || it.isWarning }

    // The web preview has no system fonts: the generic families would all fall back to the same
    // default face. Override them here, on the host side, with the real bundled faces. The library
    // registers its own `Serif`/`Monospace` first, but the registry checks this registry's entries
    // before its parent's, so these win. (The Color.Red test proved the registry itself is reached:
    // red text turned blue. What failed before was the font object: a family built from a resource
    // reference does not render inside previews, so these families are built from the font files'
    // bytes instead, the same way the preview's interpreter builds `Font(R.font.x)`.)
    // Which fonts are used lives in `previewFontMappings`: add a file and one line there, and it
    // works. The bytes load after the first frame, so the preview is rebuilt once they arrive.
    var previewFonts by remember { mutableStateOf<Map<String, FontFamily>>(emptyMap()) }
    var bundledFontData by remember { mutableStateOf<Map<String, List<PreviewFontData>>>(emptyMap()) }
    var fontsLoaded by remember { mutableStateOf(false) }
    var dynamicFontBytes by remember { mutableStateOf<Map<String, ByteArray>>(emptyMap()) }
    var dynamicFontsLoading by remember { mutableStateOf(false) }
    // Temporary debug: shows which step the dynamic font download is on, so a failed download
    // can be seen on the screen instead of guessed from the rendered text. Remove once fixed.
    var fontStatus by remember { mutableStateOf("动态字体：准备中") }
    LaunchedEffect(fontStatus) {
        snackBarHostState.showSnackbar(fontStatus, duration = SnackbarDuration.Indefinite)
    }
    LaunchedEffect(Unit) {
        if (!currentPlatform.isAndroid) {
            bundledFontData = previewFontMappings.associate { mapping ->
                mapping.familyName to mapping.files.mapNotNull { file ->
                    runCatching { Res.readBytes(file.path) }.getOrNull()?.let { bytes ->
                        PreviewFontData(file.path, bytes, file.weight, file.style)
                    }
                }
            }
            previewFonts = bundledFontData.mapValues { (name, fonts) ->
                val mapping = previewFontMappings.first { it.familyName == name }
                if (fonts.isEmpty()) mapping.fallback
                else fontFamilyFromBytes(fonts, mapping.fallback)
            }
            fontsLoaded = true
        }
    }

    // Scheme 3: when the code uses Chinese with a mapped family, download the whole matching
    // Noto SC file once (10-15 MB the first time), cache it in the browser, and swap it in as
    // that family's face for its weight. Each file already holds Latin too, so one file covers
    // both scripts. While it loads, or when it can't be fetched, the preview keeps the bundled
    // fonts and the Chinese falls back to the plain sans face, so a failed download never
    // breaks the preview.
    // The effect also watches fontsLoaded: when the page opens with the test code already in
    // the address bar, the first run happens before the bundled fonts finish loading and must
    // run again once they are ready, or the download would never start.
    LaunchedEffect(codeState.code, fontsLoaded) {
        if (currentPlatform.isAndroid) return@LaunchedEffect
        if (!fontsLoaded) {
            fontStatus = "动态字体：等字加载完…"
            return@LaunchedEffect
        }
        if (dynamicFontsLoading) return@LaunchedEffect
        val needed = remoteFontsNeededFor(codeState.code)
            .filter { it.cacheKey !in dynamicFontBytes }
        if (needed.isEmpty()) {
            if (dynamicFontBytes.isEmpty()) fontStatus = "动态字体：这段代码不用下载"
            return@LaunchedEffect
        }
        delay(500)
        val fresh = remoteFontsNeededFor(codeState.code)
            .filter { it.cacheKey !in dynamicFontBytes }
        if (fresh.isEmpty()) return@LaunchedEffect
        dynamicFontsLoading = true
        try {
            val swapped = mutableListOf<String>()
            for (font in fresh) {
                fontStatus = "动态字体：查缓存 ${font.familyName}…"
                val cached = cachedFontBytes(font.cacheKey)
                val bytes = if (cached != null) {
                    fontStatus = "动态字体：缓存里有 ${font.familyName}，换上…"
                    cached
                } else {
                    fontStatus = "动态字体：下载 ${font.familyName}（约${if (font.familyName == "Serif") 15 else 11}MB）…"
                    fetchFontBytes(font.url, font.cacheKey)
                }
                if (bytes != null) {
                    dynamicFontBytes = dynamicFontBytes + (font.cacheKey to bytes)
                    // The swapped-in file gets a new identity (the download's cache key), not the
                    // old bundled file's path: the font loader remembers faces by identity, so
                    // reusing the old path would keep drawing the old bundled subset (Latin +
                    // 你好世界) instead of the downloaded full file.
                    val data = bundledFontData[font.familyName].orEmpty().map { d ->
                        if (d.weight == font.weight && d.style == FontStyle.Normal) {
                            d.copy(identity = font.cacheKey, bytes = bytes)
                        } else d
                    }
                    val finalData = if (data.any { it.weight == font.weight && it.style == FontStyle.Normal }) {
                        data
                    } else {
                        data + PreviewFontData(font.cacheKey, bytes, font.weight, FontStyle.Normal)
                    }
                    val mapping = previewFontMappings.first { it.familyName == font.familyName }
                    previewFonts = previewFonts + (font.familyName to fontFamilyFromBytes(finalData, mapping.fallback))
                    swapped += font.familyName
                    fontStatus = "动态字体：已换上 ${font.familyName}（${bytes.size / 1024 / 1024}MB）"
                } else {
                    fontStatus = "动态字体：${font.familyName} 下载失败"
                }
            }
            // One stable summary at the end: the per-font message is overwritten by the next
            // font's message before the snackbar can show it, so only the last font was visible.
            if (swapped.isNotEmpty()) fontStatus = "动态字体：已换上 ${swapped.joinToString("、")}"
        } finally {
            dynamicFontsLoading = false
        }
    }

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

    key(fontsLoaded, dynamicFontBytes) {
        val registry = rememberFullRegistry {
            constants<FontFamily.Companion>(
                *previewFontMappings.map { mapping ->
                    mapping.familyName to (previewFonts[mapping.familyName] ?: mapping.fallback)
                }.toTypedArray()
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
}
