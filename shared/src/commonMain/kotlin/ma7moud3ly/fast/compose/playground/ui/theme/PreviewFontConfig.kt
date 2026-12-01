package ma7moud3ly.fast.compose.playground.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/** One font file behind a preview family. [path] is relative to the compose resources, e.g. "font/xxx.ttf". */
data class PreviewFontFile(
    val path: String,
    val weight: FontWeight,
    val style: FontStyle
)

/**
 * A generic family the web preview maps to real bundled fonts. To add a font: drop its file into
 * `composeResources/font/` and add one line below. No other code changes.
 */
data class PreviewFontMapping(
    val familyName: String,
    val fallback: FontFamily,
    val files: List<PreviewFontFile>
)

/**
 * The fonts the web preview uses for the generic families. The web has no system fonts, so without
 * this every generic family falls back to the same default face.
 * Chinese comes from the dynamic download (see DynamicFonts): when the code uses Chinese with a
 * family, the whole matching Noto SC file is downloaded once, cached in the browser, and swapped
 * in as that family's face. Monospace has no bold-italic file, so bold italic monospace falls
 * back to bold.
 */
val previewFontMappings: List<PreviewFontMapping> = listOf(
    PreviewFontMapping(
        familyName = "Serif",
        fallback = FontFamily.Serif,
        files = listOf(
            PreviewFontFile("font/noto_serif_regular.ttf", FontWeight.Normal, FontStyle.Normal),
            PreviewFontFile("font/noto_serif_bold.ttf", FontWeight.Bold, FontStyle.Normal),
            PreviewFontFile("font/noto_serif_italic.ttf", FontWeight.Normal, FontStyle.Italic),
            PreviewFontFile("font/noto_serif_bolditalic.ttf", FontWeight.Bold, FontStyle.Italic),
        )
    ),
    PreviewFontMapping(
        familyName = "Monospace",
        fallback = FontFamily.Monospace,
        files = listOf(
            PreviewFontFile("font/jetbrains_mono_regular.ttf", FontWeight.Normal, FontStyle.Normal),
            PreviewFontFile("font/jetbrains_mono_bold.ttf", FontWeight.Bold, FontStyle.Normal),
            PreviewFontFile("font/jetbrains_mono_italic.ttf", FontWeight.Normal, FontStyle.Italic),
        )
    ),
    PreviewFontMapping(
        familyName = "SansSerif",
        fallback = FontFamily.SansSerif,
        // No bundled files: the Latin face is the web default, and Chinese comes from the
        // downloaded Noto Sans SC file (see DynamicFonts) when the code uses Chinese.
        files = listOf()
    ),
)
