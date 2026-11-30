package ma7moud3ly.fast.compose.playground.ui.theme

import androidx.compose.ui.text.font.FontFamily

actual fun fontFamilyFromBytes(fonts: List<PreviewFontData>, fallback: FontFamily): FontFamily =
    FontFamily(fonts.map { androidx.compose.ui.text.platform.Font(it.identity, it.bytes, it.weight, it.style) })
