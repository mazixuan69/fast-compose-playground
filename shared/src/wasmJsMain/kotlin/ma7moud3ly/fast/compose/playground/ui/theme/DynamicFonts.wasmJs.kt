@file:OptIn(ExperimentalWasmJsInterop::class)

package ma7moud3ly.fast.compose.playground.ui.theme

import kotlin.io.encoding.Base64
import kotlin.js.Promise
import kotlinx.coroutines.await

/**
 * The old path turned the whole 14.8 MB file into one giant text string, then one giant base64
 * string, then back into bytes again, plus another base64 round-trip to store it: several
 * 15-40 MB copies alive at once. On a phone tab that runs out of memory and the page dies
 * halfway through the download. The new path keeps the file as raw bytes in the browser and
 * pulls it over in 1 MB pieces, each written into one pre-made byte array, so the extra memory
 * at any moment is about one piece, not several whole copies.
 */
actual suspend fun fetchFontBytes(url: String, cacheKey: String): ByteArray? {
    val size = jsFetchToBuffer(url, cacheKey).await()?.toString()?.toIntOrNull() ?: return null
    return readBufferToBytes(size)
}

actual suspend fun cachedFontBytes(key: String): ByteArray? {
    val size = jsLoadCachedToBuffer(key).await()?.toString()?.toIntOrNull() ?: return null
    return readBufferToBytes(size)
}

/** Pulls the buffered file over in 1 MB pieces, then releases the browser-side copy. */
private suspend fun readBufferToBytes(size: Int): ByteArray? {
    val bytes = ByteArray(size)
    var offset = 0
    while (offset < size) {
        val length = minOf(1024 * 1024, size - offset)
        val base64 = jsBufferChunk(offset, length).await() ?: run {
            jsReleaseBuffer()
            return null
        }
        val chunk = runCatching { Base64.Default.decode(base64.toString()) }.getOrNull() ?: run {
            jsReleaseBuffer()
            return null
        }
        chunk.copyInto(bytes, offset)
        offset += chunk.size
    }
    jsReleaseBuffer()
    return bytes
}

/**
 * The file at [url], fetched as raw bytes and kept in the browser under `globalThis.__fcFontBuf`,
 * plus a copy stored in IndexedDB straight from those bytes (no base64 round-trip). Returns the
 * file size as text, or null when it can't be fetched or isn't a TTF/OTF file. A failed store
 * does not fail the download: the bytes are still returned, just not cached.
 */
private fun jsFetchToBuffer(url: String, key: String): Promise<JsString?> = js(
    """(async () => {
        try {
            const res = await fetch(url);
            if (!res.ok) return null;
            const buf = new Uint8Array(await res.arrayBuffer());
            if (buf.length < 4) return null;
            const isTtf = buf[0] === 0 && buf[1] === 1 && buf[2] === 0 && buf[3] === 0;
            const isOtf = buf[0] === 79 && buf[1] === 84 && buf[2] === 84 && buf[3] === 79;
            if (!isTtf && !isOtf) return null;
            try {
                const db = await new Promise((resolve, reject) => {
                    const req = indexedDB.open('playground-fonts', 1);
                    req.onupgradeneeded = () => { req.result.createObjectStore('fonts'); };
                    req.onsuccess = () => resolve(req.result);
                    req.onerror = () => reject(req.error);
                });
                await new Promise((resolve, reject) => {
                    const req = db.transaction('fonts', 'readwrite').objectStore('fonts').put(buf, key);
                    req.onsuccess = () => resolve(null);
                    req.onerror = () => reject(req.error);
                });
            } catch (e) {
            }
            globalThis.__fcFontBuf = buf;
            return "" + buf.byteLength;
        } catch (e) {
            return null;
        }
    })()"""
)

/**
 * The bytes stored under [key] in the browser's IndexedDB, loaded as raw bytes into
 * `globalThis.__fcFontBuf`. Returns the file size as text, or null when nothing is cached.
 */
private fun jsLoadCachedToBuffer(key: String): Promise<JsString?> = js(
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
            const buf = new Uint8Array(value);
            globalThis.__fcFontBuf = buf;
            return "" + buf.byteLength;
        } catch (e) {
            return null;
        }
    })()"""
)

/**
 * One piece of the buffered file, as base64. The piece is encoded in 32766-byte steps: 32766 is
 * a multiple of 3, so encoding each step on its own and joining the results is the same as
 * encoding the whole piece at once, without ever building a giant string.
 */
private fun jsBufferChunk(offset: Int, length: Int): Promise<JsString?> = js(
    """(async () => {
        try {
            const buf = globalThis.__fcFontBuf;
            if (buf == null) return null;
            const slice = buf.subarray(offset, offset + length);
            let out = '';
            for (let i = 0; i < slice.length; i += 32766) {
                out += btoa(String.fromCharCode.apply(null, slice.subarray(i, i + 32766)));
            }
            return out;
        } catch (e) {
            return null;
        }
    })()"""
)

/** Drops the browser-side copy of the buffered file. */
private fun jsReleaseBuffer(): Unit = js("globalThis.__fcFontBuf = null")
