package com.dostifr.streamcloud

import com.dostifr.shared.DomainResolver
import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.utils.*
import org.jsoup.nodes.Element

/** StreamCloud — statut non vérifié dans domains.json. Sélecteurs génériques. */
class StreamCloudProvider : MainAPI() {
    override var name = "StreamCloud"
    override var lang = "fr"
    override val hasMainPage = true
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)
    override var mainUrl = "https://streamcloud.eu"
    private var resolved = false
    private suspend fun ensureDomain() {
        if (resolved) return
        DomainResolver.resolveWorking("streamcloud")?.let { mainUrl = it; resolved = true }
    }
    override val mainPage = mainPageOf("/" to "Accueil")
    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        ensureDomain()
        val doc = app.get(mainUrl, timeout = 12).document
        val items = doc.select("a[href*='film'], a[href*='serie'], .card a, article a")
            .mapNotNull { toSearch(it) }.distinctBy { it.url }
        return newHomePageResponse(request.name, items, hasNext = false)
    }
    override suspend fun search(query: String): List<SearchResponse> {
        ensureDomain()
        val doc = app.get("$mainUrl/?s=${java.net.URLEncoder.encode(query, "UTF-8")}", timeout = 12).document
        return doc.select("a[href*='film'], a[href*='serie'], .card a").mapNotNull { toSearch(it) }.distinctBy { it.url }
    }
    override suspend fun load(url: String): LoadResponse? {
        ensureDomain()
        val doc = app.get(url, timeout = 12).document
        val title = doc.selectFirst("h1")?.text()?.trim() ?: return null
        val poster = doc.selectFirst("meta[property=og:image]")?.attr("content")
        return newMovieLoadResponse(title, url, TvType.Movie, url) { posterUrl = poster }
    }
    override suspend fun loadLinks(data: String, isCasting: Boolean, subtitleCallback: (SubtitleFile) -> Unit, callback: (ExtractorLink) -> Unit): Boolean {
        ensureDomain()
        val doc = app.get(data, timeout = 12).document
        var found = false
        doc.select("iframe[src]").forEach { f ->
            val src = f.absUrl("src")
            if (src.isNotBlank()) { loadExtractor(src, mainUrl, subtitleCallback, callback); found = true }
        }
        return found
    }
    private fun toSearch(el: Element): SearchResponse? {
        val href = el.absUrl("href"); if (href.isBlank()) return null
        val title = el.attr("title").ifBlank { el.selectFirst("img")?.attr("alt").orEmpty() }.ifBlank { el.text() }
        if (title.isBlank()) return null
        return newMovieSearchResponse(title, href, TvType.Movie) { posterUrl = el.selectFirst("img")?.attr("src") }
    }
}
