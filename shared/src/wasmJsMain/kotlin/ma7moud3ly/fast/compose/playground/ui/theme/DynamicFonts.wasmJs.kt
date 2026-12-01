@file:OptIn(ExperimentalWasmJsInterop::class)

package ma7moud3ly.fast.compose.playground.ui.theme

import kotlin.io.encoding.Base64
import kotlin.js.Promise
import kotlinx.coroutines.await

actual suspend fun fetchFontBytes(url: String): ByteArray? {
    val base64 = jsFetchFont(url).await() ?: return null
    return runCatching { Base64.Default.decode(base64.toString()) }.getOrNull()
}

actual suspend fun cachedFontBytes(key: String): ByteArray? {
    val base64 = jsGetFont(key).await() ?: return null
    return runCatching { Base64.Default.decode(base64.toString()) }.getOrNull()
}

actual suspend fun storeFontBytes(key: String, bytes: ByteArray) {
    jsPutFont(key, Base64.Default.encode(bytes)).await()
}

/**
 * The file at [url], as Base64, or null when it can't be fetched or isn't a TTF/OTF file.
 * Bytes cross to Kotlin as Base64, the same way the platform compression helper does it.
 */
private fun jsFetchFont(url: String): Promise<JsString?> = js(
    """(async () => {
        try {
            const res = await fetch(url);
            if (!res.ok) return null;
            const buf = new Uint8Array(await res.arrayBuffer());
            if (buf.length < 4) return null;
            const isTtf = buf[0] === 0 && buf[1] === 1 && buf[2] === 0 && buf[3] === 0;
            const isOtf = buf[0] === 79 && buf[1] === 84 && buf[2] === 84 && buf[3] === 79;
            if (!isTtf && !isOtf) return null;
            let text = '';
            for (let i = 0; i < buf.length; i += 0x8000) {
                text += String.fromCharCode.apply(null, buf.subarray(i, i + 0x8000));
            }
            return btoa(text);
        } catch (e) {
            return null;
        }
    })()"""
)

/** The bytes stored under [key] in the browser's IndexedDB, as Base64, or null. */
private fun jsGetFont(key: String): Promise<JsString?> = js(
    """(async () => {
        try {
            const db = await new Promise((resolve, reject) => {
                const req = indexedDB.open('playground-fonts', 1);
                req.onupgradeneeded = () => { req.result.createObjectStore('fonts'); };
                req.onsuccess = () => resolve(req.result);
                req.onerror = () => reject(req.error);
            });
            const value = await new Promise((resolve, reject) => {
                const req = db.transaction('fonts', 'readonly').objectStore('fonts').get(key);
                req.onsuccess = () => resolve(req.result);
                req.onerror = () => reject(req.error);
            });
            if (value == null) return null;
            const bytes = new Uint8Array(value);
            let text = '';
            for (let i = 0; i < bytes.length; i += 0x8000) {
                text += String.fromCharCode.apply(null, bytes.subarray(i, i + 0x8000));
            }
            return btoa(text);
        } catch (e) {
            return null;
        }
    })()"""
)

/** Stores the Base64 [base64] bytes under [key] in the browser's IndexedDB. */
private fun jsPutFont(key: String, base64: String): Promise<JsString?> = js(
    """(async () => {
        try {
            const binary = atob(base64);
            const input = new Uint8Array(binary.length);
            for (let i = 0; i < binary.length; i++) input[i] = binary.charCodeAt(i);
            const db = await new Promise((resolve, reject) => {
                const req = indexedDB.open('playground-fonts', 1);
                req.onupgradeneeded = () => { req.result.createObjectStore('fonts'); };
                req.onsuccess = () => resolve(req.result);
                req.onerror = () => reject(req.error);
            });
            await new Promise((resolve, reject) => {
                const req = db.transaction('fonts', 'readwrite').objectStore('fonts').put(input, key);
                req.onsuccess = () => resolve(null);
                req.onerror = () => reject(req.error);
            });
        } catch (e) {
        }
        return null;
    })()"""
)
