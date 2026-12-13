package com.dostifr.purstream
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin
import android.content.Context
@CloudstreamPlugin
class PurstreamPlugin : Plugin() {
    override fun load(context: Context) { registerMainAPI(PurstreamProvider()) }
}
