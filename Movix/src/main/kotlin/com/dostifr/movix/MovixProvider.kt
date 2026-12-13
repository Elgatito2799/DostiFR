package com.dostifr.movix

import com.dostifr.shared.DomainResolver
import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*
import org.jsoup.nodes.Element

class MovixProvider : MainAPI() {
    override var name = "Movix"
    override var lang = "fr"
    override val hasMainPage = true
    override val hasQuickSearch = true
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)
    override var mainUrl = "https://movix.dog"
    private var resolved = false

    private suspend fun ensureDomain() {
        if (resolved) return
        DomainResolver.resolveWorking("movix")?.let { mainUrl = it; resolved = true }
    }

    override val mainPage = mainPageOf(
        "/films" to "Films",
        "/series" to "Séries",
        "/films?sort=year" to "Films récents",
        "/series?sort=year" to "Séries récentes",
        "/animes" to "Animés"
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        ensureDomain()
        val url = if (page <= 1) "$mainUrl${request.data}" else "$mainUrl${request.data}?page=$page"
        val doc = app.get(url, timeout = 15).document
        val items = doc.select("a[href*='/film/'], a[href*='/serie/'], a[href*='/anime/'], .card a, .movie-card a")
            .mapNotNull { toSearchResponse(it) }.distinctBy { it.url }
        return newHomePageResponse(request.name, items, hasNext = items.size >= 20)
    }

    override suspend fun search(query: String): List<SearchResponse> {
        ensureDomain()
        val doc = app.get("$mainUrl/search?q=${java.net.URLEncoder.encode(query, "UTF-8")}", timeout = 15).document
        return doc.select("a[href*='/film/'], a[href*='/serie/'], a[href*='/anime/'], .card a")
            .mapNotNull { toSearchResponse(it) }.distinctBy { it.url }
    }

    override suspend fun quickSearch(query: String) = search(query)

    override suspend fun load(url: String): LoadResponse? {
        ensureDomain()
        val doc = app.get(url, timeout = 15).document
        val title = doc.selectFirst("h1, .title")?.text()?.trim()
            ?: doc.selectFirst("meta[property=og:title]")?.attr("content")?.trim()
            ?: return null
        val poster = doc.selectFirst("meta[property=og:image]")?.attr("content")
            ?: doc.selectFirst("img.poster, .poster img")?.attr("src")
        val plot = doc.selectFirst("meta[property=og:description]")?.attr("content")
            ?: doc.selectFirst(".synopsis, .description")?.text()
        val isSeries = url.contains("/serie") || url.contains("/anime") ||
            doc.select("a[href*='/episode'], .episode").isNotEmpty()
        if (isSeries) {
            val episodes = doc.select("a[href*='/episode'], .episode a").mapIndexed { i, a ->
                newEpisode(a.absUrl("href")) {
                    name = a.text().ifBlank { "Épisode ${i+1}" }
                    episode = i + 1
                    season = 1
                }
            }.ifEmpty { listOf(newEpisode(url) { name = "Épisode 1"; episode = 1; season = 1 }) }
            return newTvSeriesLoadResponse(title, url, TvType.TvSeries, episodes) {
                posterUrl = poster; this.plot = plot
            }
        }
        return newMovieLoadResponse(title, url, TvType.Movie, url) {
            posterUrl = poster; this.plot = plot
        }
    }

    override suspend fun loadLinks(
        data: String, isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        ensureDomain()
        val doc = app.get(data, timeout = 20).document
        var found = false
        Regex("""(https?://[^\s"'<>]+\.m3u8[^\s"'<>]*)""").findAll(doc.html()).forEach { m ->
            callback(newExtractorLink(name, "HLS", m.groupValues[1], ExtractorLinkType.M3U8) { referer = mainUrl })
            found = true
        }
        doc.select("iframe[src], embed[src]").forEach { frame ->
            val src = frame.absUrl("src")
            if (src.isNotBlank()) {
                try {
                    loadExtractor(src, mainUrl, subtitleCallback, callback)
                    found = true
                } catch (_: Exception) {}
            }
        }
        doc.select("[data-url], [data-src], [data-link]").forEach { el ->
            val link = el.attr("data-url").ifBlank { el.attr("data-src").ifBlank { el.attr("data-link") } }
            if (link.startsWith("http")) {
                try { loadExtractor(link, mainUrl, subtitleCallback, callback); found = true } catch (_: Exception) {}
            }
        }
        return found
    }

    private fun toSearchResponse(el: Element): SearchResponse? {
        val href = el.absUrl("href")
        if (href.isBlank() || (!href.contains("/film") && !href.contains("/serie") && !href.contains("/anime"))) return null
        val title = el.attr("title").ifBlank { el.selectFirst("img")?.attr("alt").orEmpty() }.ifBlank { el.text().trim() }
        if (title.isBlank()) return null
        val poster = el.selectFirst("img")?.let { it.attr("data-src").ifBlank { it.attr("src") } }
        val type = if (href.contains("/serie") || href.contains("/anime")) TvType.TvSeries else TvType.Movie
        return newMovieSearchResponse(title, href, type) { posterUrl = poster }
    }
}
