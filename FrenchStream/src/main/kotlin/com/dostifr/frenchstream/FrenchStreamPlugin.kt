package com.dostifr.frenchstream
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin
import android.content.Context
@CloudstreamPlugin
class FrenchStreamPlugin : Plugin() {
    override fun load(context: Context) { registerMainAPI(FrenchStreamProvider()) }
}
