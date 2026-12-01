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

/** Serif Bold: the whole Noto Serif SC bold file, 14.8 MB. */
val remoteSerifBold = RemoteFont(
    familyName = "Serif",
    weight = FontWeight.Bold,
    url = "https://fonts.gstatic.com/s/notoserifsc/v36/H4cyBXePl9DZ0Xe7gG9cyOj7uK2-n-D2rd4FY7RlrCWv.ttf",
    cacheKey = "noto-serif-sc-700-v36"
)

/** SansSerif Regular: the whole Noto Sans SC file, 10.5 MB. */
val remoteSansRegular = RemoteFont(
    familyName = "SansSerif",
    weight = FontWeight.Normal,
    url = "https://fonts.gstatic.com/s/notosanssc/v41/k3kCo84MPvpLmixcA63oeAL7Iqp5IZJF9bmaG9_FnYw.ttf",
    cacheKey = "noto-sans-sc-400-v41"
)

/** SansSerif Bold: the whole Noto Sans SC bold file, 10.5 MB. */
val remoteSansBold = RemoteFont(
    familyName = "SansSerif",
    weight = FontWeight.Bold,
    url = "https://fonts.gstatic.com/s/notosanssc/v41/k3kCo84MPvpLmixcA63oeAL7Iqp5IZJF9bmaGzjCnYw.ttf",
    cacheKey = "noto-sans-sc-700-v41"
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

/** True when [code] uses the SansSerif family. */
fun codeUsesSansSerif(code: String): Boolean = code.contains("FontFamily.SansSerif")

/** True when [code] uses a bold weight anywhere. */
fun codeUsesBold(code: String): Boolean = code.contains("FontWeight.Bold")

/**
 * The remote fonts the preview code needs: one per family and weight it uses with Chinese
 * characters. No Chinese, or no explicit family, means an empty list: the default text already
 * falls back to a plain sans face on its own.
 */
fun remoteFontsNeededFor(code: String): List<RemoteFont> {
    if (!codeNeedsCjkFont(code)) return emptyList()
    val needed = mutableListOf<RemoteFont>()
    if (codeUsesSerif(code)) {
        needed += remoteSerifRegular
        if (codeUsesBold(code)) needed += remoteSerifBold
    }
    if (codeUsesSansSerif(code)) {
        needed += remoteSansRegular
        if (codeUsesBold(code)) needed += remoteSansBold
    }
    return needed
}

/**
 * Downloads the file at [url] and stores it under [cacheKey] for later visits, or null when it
 * can't be fetched or isn't a TTF/OTF file. Web only; null on every other platform.
 * A failed store does not fail the download: the bytes are still returned, just not cached.
 */
expect suspend fun fetchFontBytes(url: String, cacheKey: String): ByteArray?

/** The cached bytes for [key], or null when nothing is cached. Web only; null elsewhere. */
expect suspend fun cachedFontBytes(key: String): ByteArray?
