package br.com.ondeto.ui.map

import org.mapsforge.core.model.LatLong

class MapViewController {
    var zoomIn: (() -> Unit)? = null
    var zoomOut: (() -> Unit)? = null
    var centerTo: ((LatLong, Byte?) -> Unit)? = null
    var refresh: (() -> Unit)? = null
}

