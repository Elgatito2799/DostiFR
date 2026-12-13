package com.dostifr.movix
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin
import android.content.Context
@CloudstreamPlugin
class MovixPlugin : Plugin() {
    override fun load(context: Context) { registerMainAPI(MovixProvider()) }
}
