version = 4
cloudstream {
    language = "fr"
    description = "Movix — films et séries VF/VOSTFR. Domaine auto-détecté via domains.json."
    authors = listOf("DostiFR")
    status = 1
    tvTypes = listOf("Movie", "TvSeries")
}
dependencies { implementation(project(":shared")) }
