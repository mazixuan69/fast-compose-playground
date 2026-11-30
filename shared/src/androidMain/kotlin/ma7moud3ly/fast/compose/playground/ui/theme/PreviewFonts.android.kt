package ma7moud3ly.fast.compose.playground.ui.theme

import androidx.compose.ui.text.font.FontFamily

// Android already has real serif and monospace system faces, so the generic families work as-is.
actual fun fontFamilyFromBytes(identity: String, bytes: ByteArray, fallback: FontFamily): FontFamily = fallback
