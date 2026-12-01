package ma7moud3ly.fast.compose.playground.ui.theme

// Dynamic fonts are a web-only feature: on Android the system already has real Chinese faces.
actual suspend fun fetchFontBytes(url: String): ByteArray? = null

actual suspend fun cachedFontBytes(key: String): ByteArray? = null

actual suspend fun storeFontBytes(key: String, bytes: ByteArray) {}
