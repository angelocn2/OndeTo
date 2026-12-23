package br.com.ondeto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.ondeto.data.manager.BookmarkManager
import br.com.ondeto.data.manager.OfflineLocationManager
import br.com.ondeto.data.manager.OfflineMapManager
import br.com.ondeto.ui.screens.MainScreen
import br.com.ondeto.ui.theme.OndeToTheme

class MainActivity : ComponentActivity() {

    private lateinit var mapManager: OfflineMapManager
    private lateinit var locationManager: OfflineLocationManager
    private lateinit var bookmarkManager: BookmarkManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        mapManager = OfflineMapManager(this)
        locationManager = OfflineLocationManager(this)
        bookmarkManager = BookmarkManager(this)

        setContent {
            OndeToTheme {
                MainScreen(
                    mapManager = mapManager,
                    locationManager = locationManager,
                    bookmarkManager = bookmarkManager
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        mapManager.refreshInstalledMaps()
    }

    override fun onStop() {
        super.onStop()
        locationManager.stopTracking()
    }
}

