
package com.dostifr.flemmix

import com.dostifr.shared.DomainResolver
import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*
import org.jsoup.nodes.Element

class FlemmixProvider : MainAPI() {
    override var name = "Flemmix"
    override var lang = "fr"
    override val hasMainPage = true
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)
    override var mainUrl = "https://flemmix.hair"

    private var resolved = false

    private suspend fun ensureDomain() {
        if (resolved) return
        DomainResolver.resolveWorking("flemmix")?.let {
            mainUrl = it
            resolved = true
        }
    }

    override val mainPage = mainPageOf(
        "/" to "Accueil",
        "/films/" to "Films",
        "/series/" to "Séries"
    )

    override suspend fun getMainPage(
        page: Int,
        request: MainPageRequest
    ): HomePageResponse {
        ensureDomain()
        val path = request.data
        val url = if (page <= 1) "$mainUrl$path"
        else "$mainUrl$path" + "page/$page/"

        val doc = app.get(url, timeout = 15).document
        val items = doc.select(
            ".movie-item a, .film-item a, .poster a, article a, .card a, a[href*='film'], a[href*='serie']"
        ).mapNotNull { toSearch(it) }.distinctBy { it.url }

        return newHomePageResponse(request.name, items, hasNext = items.size >= 12)
    }

    override suspend fun search(query: String): List<SearchResponse> {
        ensureDomain()
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val doc = app.get("$mainUrl/?s=$encoded", timeout = 15).document

        return doc.select(
            ".movie-item a, .film-item a, article a, .card a, a[href*='film'], a[href*='serie']"
        ).mapNotNull { toSearch(it) }.distinctBy { it.url }
    }

    override suspend fun load(url: String): LoadResponse? {
        ensureDomain()
        val doc = app.get(url, timeout = 15).document

        val title = doc.selectFirst("h1, .title, .ftitle")
            ?.text()?.trim()?.takeIf { it.isNotBlank() } ?: return null

        val poster = doc.selectFirst("meta[property=og:image]")
            ?.attr("content")?.takeIf { !it.isNullOrBlank() }
            ?: doc.selectFirst(".poster img, .thumbnail img")
                ?.attr("src")?.takeIf { !it.isNullOrBlank() }

        val plot = doc.selectFirst(".synopsis, .description, .fdesc, .plot")?.text()

        val isSeries = url.contains("serie", ignoreCase = true) ||
            url.contains("manga", ignoreCase = true) ||
            doc.select(".episode, .saison").isNotEmpty()

        if (isSeries) {
            val eps = doc.select(
                "a[href*='episode'], .episode a, .seasontab a"
            ).mapIndexed { i, a ->
                val episodeTitle = a.text().trim()
                newEpisode(a.absUrl("href")) {
                    name = episodeTitle.ifBlank { "Épisode ${i + 1}" }
                    episode = Regex("""(\d+)""").find(episodeTitle)
                        ?.value?.toIntOrNull() ?: (i + 1)
                    season = 1
                }
            }

            val list = if (eps.isEmpty()) {
                listOf(newEpisode(url) {
                    name = "Épisode 1"
                    episode = 1
                    season = 1
                })
            } else eps

            return newTvSeriesLoadResponse(
                title, url, TvType.TvSeries, list
            ) {
                posterUrl = poster
                this.plot = plot
            }
        }

        return newMovieLoadResponse(title, url, TvType.Movie, url) {
            posterUrl = poster
            this.plot = plot
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        ensureDomain()
        val doc = app.get(data, timeout = 15).document
        var found = false

        doc.select("iframe[src], embed[src], .player iframe").forEach { f ->
            val src = f.absUrl("src")
            if (src.isNotBlank()) {
                loadExtractor(src, mainUrl, subtitleCallback, callback)
                found = true
            }
        }

        doc.select("[data-url], [data-link]").forEach { el ->
            val link = el.attr("data-url").ifBlank { el.attr("data-link") }
            if (link.startsWith("http")) {
                try {
                    loadExtractor(link, mainUrl, subtitleCallback, callback)
                    found = true
                } catch (_: Exception) {
                }
            }
        }

        Regex("""(https?://[^\s"'<>]+\.m3u8[^\s"'<>]*)""")
            .findAll(doc.html()).forEach { m ->
                callback(
                    newExtractorLink(
                        name, "HLS", m.groupValues[1], ExtractorLinkType.M3U8
                    ) {
                        referer = mainUrl
                    }
                )
                found = true
            }

        return found
    }

    private fun toSearch(el: Element): SearchResponse? {
        val href = el.absUrl("href")
        if (href.isBlank()) return null

        val image = el.selectFirst("img")
        val title = el.attr("title")
            .ifBlank { image?.attr("alt").orEmpty() }
            .ifBlank { el.text() }
            .trim()

        if (title.isBlank()) return null

        val poster = image?.attr("data-src")
            ?.takeIf { it.isNotBlank() }
            ?: image?.attr("src")?.takeIf { it.isNotBlank() }

        val type = if (
            href.contains("serie", ignoreCase = true) ||
            href.contains("manga", ignoreCase = true)
        ) TvType.TvSeries else TvType.Movie

        return newMovieSearchResponse(title, href, type) {
            posterUrl = poster
        }
    }
}
