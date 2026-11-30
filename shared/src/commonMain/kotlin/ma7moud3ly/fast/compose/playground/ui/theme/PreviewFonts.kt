package ma7moud3ly.fast.compose.playground.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/** One font file behind a preview family: its bytes plus the weight and style it covers. */
data class PreviewFontData(
    val identity: String,
    val bytes: ByteArray,
    val weight: FontWeight,
    val style: FontStyle
)

/**
 * A font family built from the raw bytes of TTF/OTF files, the same way the preview's interpreter
 * builds `Font(R.font.x)`: the bytes become platform fonts at once, so text renders with them
 * immediately. A family built from a resource reference (`Font(Res.font.x)`) does not render inside
 * previews on the web: the text falls back to the default face even though the same family draws
 * fine in the host UI, as the Color.Red test proved the registry itself is reached.
 *
 * On Android the system already has real serif and monospace faces, so [fallback] is returned as-is
 * and the bytes are never used there.
 */
expect fun fontFamilyFromBytes(fonts: List<PreviewFontData>, fallback: FontFamily): FontFamily
