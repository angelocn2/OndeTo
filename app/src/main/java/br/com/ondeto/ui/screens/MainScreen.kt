package br.com.ondeto.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import br.com.ondeto.data.manager.BookmarkManager
import br.com.ondeto.data.manager.OfflineLocationManager
import br.com.ondeto.data.manager.OfflineMapManager
import br.com.ondeto.ui.components.BookmarksDialog
import br.com.ondeto.ui.components.CapitalsDialog
import br.com.ondeto.ui.components.GpsInfoDialog
import br.com.ondeto.ui.components.MapManagerDialog
import br.com.ondeto.ui.components.OfflineBadge
import br.com.ondeto.ui.map.MapViewController
import br.com.ondeto.ui.map.MapsforgeMapView
import br.com.ondeto.ui.theme.AmberAccent
import br.com.ondeto.ui.theme.GreenAccent
import br.com.ondeto.ui.theme.GreenPrimary
import kotlinx.coroutines.launch
import org.mapsforge.core.model.LatLong

@Composable
fun MainScreen(
    mapManager: OfflineMapManager,
    locationManager: OfflineLocationManager,
    bookmarkManager: BookmarkManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // State flows
    val installedMaps by mapManager.installedMaps.collectAsState()
    val selectedMap by mapManager.selectedMap.collectAsState()
    val downloadStatus by mapManager.downloadStatus.collectAsState()
    val gpsState by locationManager.gpsState.collectAsState()
    val bookmarks by bookmarkManager.bookmarks.collectAsState()

    // Dialog visibilities
    var showMapManager by remember { mutableStateOf(false) }
    var showCapitals by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    var showGpsInfo by remember { mutableStateOf(false) }

    // Map controller
    val mapController = remember { MapViewController() }

    // SAF File picker launcher for .map files
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val importedFile = mapManager.importMapFromUri(uri)
                if (importedFile != null) {
                    Toast.makeText(context, "Mapa importado com sucesso: ${importedFile.name}", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Erro ao importar arquivo do mapa.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Permission launcher for offline GPS
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                      permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            locationManager.startTracking()
        }
    }

    // Check GPS permissions on start
    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            locationManager.startTracking()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    var hasCenteredOnUser by remember { mutableStateOf(false) }

    // Auto-center map on user GPS location as soon as location is acquired and a map is loaded
    LaunchedEffect(gpsState.location, selectedMap, installedMaps) {
        val loc = gpsState.location
        val hasMap = selectedMap != null || installedMaps.isNotEmpty()
        if (loc != null && hasMap && !hasCenteredOnUser) {
            mapController.centerTo?.invoke(LatLong(loc.latitude, loc.longitude), 15.toByte())
            hasCenteredOnUser = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // The core Mapsforge Offline Vector Map
        MapsforgeMapView(
            modifier = Modifier.fillMaxSize(),
            mapFiles = installedMaps,
            selectedMapFile = selectedMap,
            currentLocation = gpsState.location,
            bookmarks = bookmarks,
            controller = mapController
        )

        // Top Floating Bar (App Branding, Offline Status, Actions)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Offline Badge
                OfflineBadge(
                    activeMap = selectedMap,
                    isGpsLocked = gpsState.location != null,
                    onClick = { showGpsInfo = true }
                )

                // Quick Action Buttons
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showCapitals = true }) {
                            Icon(Icons.Default.LocationCity, contentDescription = "Capitais do Brasil", tint = GreenPrimary)
                        }
                        IconButton(onClick = { showBookmarks = true }) {
                            Icon(Icons.Default.Bookmark, contentDescription = "Pontos Salvos", tint = AmberAccent)
                        }
                        IconButton(onClick = { showMapManager = true }) {
                            Icon(Icons.Default.Map, contentDescription = "Gerenciador de Mapas", tint = GreenPrimary)
                        }
                    }
                }
            }

            // Notice if no map is installed yet
            AnimatedVisibility(
                visible = installedMaps.isEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xF21B5E20)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Nenhum mapa offline encontrado!",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Toque aqui para baixar a região do Brasil desejada.",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 11.sp
                            )
                        }
                        IconButton(onClick = { showMapManager = true }) {
                            Icon(Icons.Default.NearMe, contentDescription = "Baixar", tint = Color.White)
                        }
                    }
                }
            }
        }

        // Bottom-Right Map Navigation Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 32.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // My Location FAB (Offline Satellite GPS)
            FloatingActionButton(
                onClick = {
                    val loc = gpsState.location
                    if (loc != null) {
                        mapController.centerTo?.invoke(LatLong(loc.latitude, loc.longitude), 15)
                        Toast.makeText(context, "Centralizado na sua posição GPS", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Aguardando sinal do satélite GPS...", Toast.LENGTH_SHORT).show()
                        locationManager.startTracking()
                    }
                },
                containerColor = GreenPrimary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Minha Localização GPS"
                )
            }

            // Zoom In FAB
            SmallFloatingActionButton(
                onClick = { mapController.zoomIn?.invoke() },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Aproximar Zoom")
            }

            // Zoom Out FAB
            SmallFloatingActionButton(
                onClick = { mapController.zoomOut?.invoke() },
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Afastar Zoom")
            }
        }
    }

    // Dialogs
    if (showMapManager) {
        MapManagerDialog(
            installedMaps = installedMaps,
            selectedMap = selectedMap,
            downloadStatus = downloadStatus,
            onSelectMap = { file ->
                mapManager.selectMap(file)
                Toast.makeText(context, "Mapa ativo: ${file.name}", Toast.LENGTH_SHORT).show()
            },
            onDownloadRegion = { region ->
                scope.launch {
                    mapManager.downloadRegion(region)
                }
            },
            onImportMapClick = {
                filePickerLauncher.launch(arrayOf("*/*"))
            },
            onDeleteMap = { file ->
                mapManager.deleteMap(file)
                Toast.makeText(context, "Mapa excluído", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showMapManager = false }
        )
    }

    if (showCapitals) {
        CapitalsDialog(
            onCapitalSelected = { capital ->
                mapController.centerTo?.invoke(LatLong(capital.latitude, capital.longitude), capital.zoom)
                Toast.makeText(context, "Indo para ${capital.name} - ${capital.uf}", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showCapitals = false }
        )
    }

    if (showBookmarks) {
        BookmarksDialog(
            bookmarks = bookmarks,
            currentLocation = gpsState.location,
            onSaveCurrentLocation = { title, desc ->
                val loc = gpsState.location
                if (loc != null) {
                    bookmarkManager.addBookmark(title, desc, loc.latitude, loc.longitude)
                    Toast.makeText(context, "Local salvo com sucesso!", Toast.LENGTH_SHORT).show()
                }
            },
            onSelectBookmark = { bookmark ->
                mapController.centerTo?.invoke(LatLong(bookmark.latitude, bookmark.longitude), 15)
            },
            onDeleteBookmark = { id ->
                bookmarkManager.deleteBookmark(id)
            },
            onDismiss = { showBookmarks = false }
        )
    }

    if (showGpsInfo) {
        GpsInfoDialog(
            gpsState = gpsState,
            onDismiss = { showGpsInfo = false }
        )
    }
}

