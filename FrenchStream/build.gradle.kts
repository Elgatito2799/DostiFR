version = 3
cloudstream {
    language = "fr"
    description = "French-Stream — films, séries, animes VF/VOSTFR."
    authors = listOf("DostiFR")
    status = 1
    tvTypes = listOf("Movie", "TvSeries")
}
dependencies { implementation(project(":shared")) }
