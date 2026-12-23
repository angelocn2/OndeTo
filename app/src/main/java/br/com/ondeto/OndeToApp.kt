package br.com.ondeto

import android.app.Application
import org.mapsforge.map.android.graphics.AndroidGraphicFactory

class OndeToApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Mapsforge requires initializing its AndroidGraphicFactory with Application context
        // before any map objects, layers or renderers are created.
        AndroidGraphicFactory.createInstance(this)
    }
}

