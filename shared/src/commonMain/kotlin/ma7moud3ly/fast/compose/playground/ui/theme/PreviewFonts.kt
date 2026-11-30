package ma7moud3ly.fast.compose.playground.ui.theme

import androidx.compose.ui.text.font.FontFamily

/**
 * A font family built from the raw bytes of a TTF/OTF file, the same way the preview's interpreter
 * builds `Font(R.font.x)`: the bytes become a platform font at once, so text renders with it
 * immediately. A family built from a resource reference (`Font(Res.font.x)`) does not render inside
 * previews on the web: the text falls back to the default face even though the same family draws
 * fine in the host UI, as the Color.Red test proved the registry itself is reached.
 *
 * On Android the system already has real serif and monospace faces, so [fallback] is returned as-is
 * and the bytes are never used there.
 */
expect fun fontFamilyFromBytes(identity: String, bytes: ByteArray, fallback: FontFamily): FontFamily
