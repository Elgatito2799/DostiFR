package com.dostifr.shared

import com.lagradost.cloudstream3.app
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONObject

object DomainResolver {
    private const val REMOTE_DOMAINS_URL =
        "https://raw.githubusercontent.com/Elgatito2799/DostiFR/main/domains.json"
    private const val CACHE_MS = 10 * 60 * 1000L
    private val mutex = Mutex()
    private var cachedJson: String? = null
    private var cacheTimestamp = 0L
    private val localFallback = mapOf(
        "movix" to listOf("https://movix.dog", "https://movix.cash", "https://movix.fun", "https://movix.men", "https://movix.luxe"),
        "wiflix" to listOf("https://wiflix.hair", "https://wiflix.top"),
        "flemmix" to listOf("https://flemmix.hair", "https://flemmix.top"),
        "frenchstream" to listOf("https://fs26.lol", "https://fs016.lol", "https://fstream.info"),
        "purstream" to listOf("https://purstream.tv"),
        "streamcloud" to listOf("https://streamcloud.eu")
    )

    suspend fun getDomains(providerKey: String): List<String> {
        val config = fetchConfig()
        val section = config?.optJSONObject(providerKey) ?: return localFallback[providerKey].orEmpty()
        val list = mutableListOf<String>()
        section.optString("primary").takeIf { it.isNotBlank() }?.let { list.add(it) }
        section.optJSONArray("fallbacks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val d = arr.optString(i)
                if (d.isNotBlank() && d !in list) list.add(d)
            }
        }
        return list.ifEmpty { localFallback[providerKey].orEmpty() }
    }

    suspend fun resolveWorking(providerKey: String): String? {
        val candidates = getDomains(providerKey)
        for (url in candidates) {
            if (isReachable(url)) return url.trimEnd('/')
        }
        return candidates.firstOrNull()?.trimEnd('/')
    }

    private suspend fun fetchConfig(): JSONObject? = mutex.withLock {
        val now = System.currentTimeMillis()
        if (cachedJson != null && now - cacheTimestamp < CACHE_MS) {
            return@withLock runCatching { JSONObject(cachedJson!!) }.getOrNull()
        }
        return@withLock try {
            val body = app.get(REMOTE_DOMAINS_URL, timeout = 8).text
            if (body.isNotBlank() && body.trimStart().startsWith("{")) {
                cachedJson = body
                cacheTimestamp = now
                JSONObject(body)
            } else cachedJson?.let { JSONObject(it) }
        } catch (_: Exception) {
            cachedJson?.let { JSONObject(it) }
        }
    }

    private suspend fun isReachable(url: String): Boolean = try {
        val resp = app.get(url, timeout = 6, allowRedirects = true)
        resp.isSuccessful || resp.code in 200..399
    } catch (_: Exception) { false }
}
