package ma7moud3ly.fast.compose.playground.ui.theme

import androidx.compose.ui.text.font.FontWeight

/**
 * A full font file to download on the web when the preview code needs it.
 * [url] is a direct file address (not a page that picks a format by browser), so the file that
 * comes back is always a TTF, never a woff2: the byte route below only draws TTF/OTF.
 * [cacheKey] is the key the downloaded bytes are stored under in the browser.
 */
data class RemoteFont(
    val familyName: String,
    val weight: FontWeight,
    val url: String,
    val cacheKey: String
)

/**
 * Serif Regular, the first dynamic font: the whole Noto Serif SC file, Latin + all Chinese.
 * 14.8 MB the first time, then cached in the browser, so it is only downloaded once.
 */
val remoteSerifRegular = RemoteFont(
    familyName = "Serif",
    weight = FontWeight.Normal,
    url = "https://fonts.gstatic.com/s/notoserifsc/v36/H4cyBXePl9DZ0Xe7gG9cyOj7uK2-n-D2rd4FY7SCqyWv.ttf",
    cacheKey = "noto-serif-sc-400-v36"
)

/**
 * True when [code] has characters that need a Chinese font: CJK ideographs, Hiragana, Katakana,
 * Hangul, CJK punctuation, or full-width forms. Latin text alone returns false.
 */
fun codeNeedsCjkFont(code: String): Boolean = code.any { ch ->
    ch in '\u2E80'..'\u9FFF' || ch in '\u3040'..'\u30FF' || ch in '\uAC00'..'\uD7AF' ||
        ch in '\u3000'..'\u303F' || ch in '\uFF00'..'\uFFEF'
}

/** True when [code] uses the Serif family. */
fun codeUsesSerif(code: String): Boolean = code.contains("FontFamily.Serif")

/**
 * Downloads the file at [url], or null when it can't be fetched or isn't a TTF/OTF file.
 * Web only; null on every other platform.
 */
expect suspend fun fetchFontBytes(url: String): ByteArray?

/** The cached bytes for [key], or null when nothing is cached. Web only; null elsewhere. */
expect suspend fun cachedFontBytes(key: String): ByteArray?

/** Stores [bytes] under [key] for later visits. Does nothing when it can't be stored. */
expect suspend fun storeFontBytes(key: String, bytes: ByteArray)
