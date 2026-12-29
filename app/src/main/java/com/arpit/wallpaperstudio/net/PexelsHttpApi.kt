package com.arpit.wallpaperstudio.net

import com.arpit.wallpaperstudio.core.PexelsError
import com.arpit.wallpaperstudio.core.PexelsErrors
import com.arpit.wallpaperstudio.core.PexelsOutcome
import com.arpit.wallpaperstudio.core.PexelsParser
import com.arpit.wallpaperstudio.core.PexelsApi
import com.arpit.wallpaperstudio.core.PexelsUrls
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext

/** Outcome of one plain HTTP GET. Nothing here carries raw server text. */
internal sealed class FetchResult {
    class Body(val bytes: ByteArray) : FetchResult()
    class Status(val code: Int) : FetchResult()
    object TooLarge : FetchResult()
    object Failed : FetchResult()
}

/**
 * Plain HTTP GET on the IO dispatcher with 15 second timeouts.
 * Cancelling the caller disconnects the socket straight away.
 */
internal object HttpFetch {
    const val TIMEOUT_MS = 15_000
    private const val BUFFER_SIZE = 8192

    suspend fun get(url: String, headers: Map<String, String>, maxBytes: Int): FetchResult =
        withContext(Dispatchers.IO) {
            var connection: HttpURLConnection? = null
            val handle = coroutineContext.job.invokeOnCompletion { connection?.disconnect() }
            try {
                val conn = URL(url).openConnection() as HttpURLConnection
                connection = conn
                conn.requestMethod = "GET"
                conn.connectTimeout = TIMEOUT_MS
                conn.readTimeout = TIMEOUT_MS
                conn.instanceFollowRedirects = false
                headers.forEach { (name, value) -> conn.setRequestProperty(name, value) }
                val code = conn.responseCode
                if (code !in 200..299) return@withContext FetchResult.Status(code)
                val out = ByteArrayOutputStream()
                conn.inputStream.use { input ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        out.write(buffer, 0, read)
                        if (out.size() > maxBytes) return@withContext FetchResult.TooLarge
                    }
                }
                FetchResult.Body(out.toByteArray())
            } catch (e: IOException) {
                FetchResult.Failed
            } catch (e: SecurityException) {
                FetchResult.Failed
            } finally {
                handle.dispose()
                connection?.disconnect()
            }
        }
}

/** Talks to api.pexels.com. The key goes only in the Authorization header. */
class PexelsHttpApi(
    private val apiKey: String,
    private val hasNetwork: () -> Boolean,
) : PexelsApi {

    override suspend fun photos(query: String?, page: Int): PexelsOutcome {
        if (!hasNetwork()) return PexelsOutcome.Failed(PexelsError.NoNetwork)
        val url = PexelsUrls.build(query, page)
        val headers = mapOf("Authorization" to apiKey, "Accept" to "application/json")
        return when (val result = HttpFetch.get(url, headers, MAX_JSON_BYTES)) {
            is FetchResult.Status -> PexelsOutcome.Failed(PexelsErrors.forHttpCode(result.code))
            is FetchResult.Failed -> PexelsOutcome.Failed(if (hasNetwork()) PexelsError.Network else PexelsError.NoNetwork)
            is FetchResult.TooLarge -> PexelsOutcome.Failed(PexelsError.BadResponse)
            is FetchResult.Body -> {
                val text = String(result.bytes, Charsets.UTF_8)
                val parsed = PexelsParser.parsePage(text, page)
                if (parsed == null) PexelsOutcome.Failed(PexelsError.BadResponse) else PexelsOutcome.Ok(parsed)
            }
        }
    }

    private companion object {
        const val MAX_JSON_BYTES = 2_000_000
    }
}
