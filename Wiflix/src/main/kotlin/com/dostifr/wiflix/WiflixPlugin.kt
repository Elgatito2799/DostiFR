package com.dostifr.wiflix
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin
import android.content.Context
@CloudstreamPlugin
class WiflixPlugin : Plugin() {
    override fun load(context: Context) { registerMainAPI(WiflixProvider()) }
}
