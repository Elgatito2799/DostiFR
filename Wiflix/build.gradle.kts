version = 2
cloudstream {
    language = "fr"
    description = "Wiflix — films et séries en VF."
    authors = listOf("DostiFR")
    status = 1
    tvTypes = listOf("Movie", "TvSeries")
}
dependencies { implementation(project(":shared")) }
