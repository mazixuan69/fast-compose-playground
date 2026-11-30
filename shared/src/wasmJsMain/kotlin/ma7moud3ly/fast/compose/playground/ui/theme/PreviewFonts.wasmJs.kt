package ma7moud3ly.fast.compose.playground.ui.theme

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

actual fun fontFamilyFromBytes(identity: String, bytes: ByteArray, fallback: FontFamily): FontFamily =
    FontFamily(androidx.compose.ui.text.platform.Font(identity, bytes, FontWeight.Normal, FontStyle.Normal))
