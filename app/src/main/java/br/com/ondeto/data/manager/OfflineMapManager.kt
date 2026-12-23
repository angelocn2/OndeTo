package br.com.ondeto.data.manager

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import br.com.ondeto.data.model.MapRegion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

sealed class DownloadStatus {
    object Idle : DownloadStatus()
    data class Downloading(
        val regionId: String,
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val speedKbps: Long
    ) : DownloadStatus()
    data class Completed(val regionId: String, val file: File) : DownloadStatus()
    data class Error(val regionId: String, val message: String) : DownloadStatus()
}

class OfflineMapManager(private val context: Context) {

    private val TAG = "OfflineMapManager"

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val _downloadStatus = MutableStateFlow<DownloadStatus>(DownloadStatus.Idle)
    val downloadStatus: StateFlow<DownloadStatus> = _downloadStatus.asStateFlow()

    private val _installedMaps = MutableStateFlow<List<File>>(emptyList())
    val installedMaps: StateFlow<List<File>> = _installedMaps.asStateFlow()

    private val _selectedMap = MutableStateFlow<File?>(null)
    val selectedMap: StateFlow<File?> = _selectedMap.asStateFlow()

    init {
        refreshInstalledMaps()
    }

    /**
     * Returns the primary directory used by OndeTô to store offline .map files.
     */
    fun getMapsDirectory(): File {
        val dir = context.getExternalFilesDir("maps") ?: File(context.filesDir, "maps")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Refreshes the list of locally available .map files across app storage and downloads.
     */
    fun refreshInstalledMaps() {
        val maps = mutableListOf<File>()

        // 1. App external files dir (/Android/data/br.com.ondeto/files/maps)
        val extDir = context.getExternalFilesDir("maps")
        if (extDir != null && extDir.exists()) {
            extDir.listFiles { file -> file.isFile && file.name.endsWith(".map") }?.let {
                maps.addAll(it)
            }
        }

        // 2. App internal files dir
        val intDir = File(context.filesDir, "maps")
        if (intDir.exists()) {
            intDir.listFiles { file -> file.isFile && file.name.endsWith(".map") }?.let { files ->
                files.forEach { file ->
                    if (maps.none { it.name == file.name }) maps.add(file)
                }
            }
        }

        // 3. Check public Downloads folder for .map files
        try {
            val downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (downloadDir != null && downloadDir.exists()) {
                downloadDir.listFiles { file -> file.isFile && file.name.endsWith(".map") }?.let { files ->
                    files.forEach { file ->
                        if (maps.none { it.name == file.name }) maps.add(file)
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Cannot access Downloads directory directly: ${e.message}")
        }

        _installedMaps.value = maps.sortedByDescending { it.length() }

        // Auto-select the first map if none is selected
        if (_selectedMap.value == null || !_selectedMap.value!!.exists()) {
            _selectedMap.value = maps.firstOrNull()
        }
    }

    fun selectMap(file: File) {
        if (file.exists()) {
            _selectedMap.value = file
        }
    }

    fun isRegionInstalled(region: MapRegion): Boolean {
        return _installedMaps.value.any { it.name.equals(region.fileName, ignoreCase = true) }
    }

    fun getInstalledFileForRegion(region: MapRegion): File? {
        return _installedMaps.value.firstOrNull { it.name.equals(region.fileName, ignoreCase = true) }
    }

    /**
     * Downloads a MapRegion directly to the offline maps directory.
     * Uses streaming to write to disk without loading into RAM.
     */
    suspend fun downloadRegion(region: MapRegion) = withContext(Dispatchers.IO) {
        val targetDir = getMapsDirectory()
        val targetFile = File(targetDir, region.fileName)
        val tempFile = File(targetDir, "${region.fileName}.tmp")

        try {
            _downloadStatus.value = DownloadStatus.Downloading(
                regionId = region.id,
                progress = 0f,
                downloadedBytes = 0L,
                totalBytes = region.sizeBytes,
                speedKbps = 0L
            )

            // Try the fast mirror first, fall back to official server if needed
            val urlToUse = region.mirrorUrl
            val request = Request.Builder().url(urlToUse).build()

            val response = httpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                // Try fallback to downloadUrl
                val fallbackRequest = Request.Builder().url(region.downloadUrl).build()
                val fallbackResponse = httpClient.newCall(fallbackRequest).execute()
                if (!fallbackResponse.isSuccessful) {
                    throw Exception("Falha no download (HTTP ${fallbackResponse.code})")
                }
                saveResponseBody(region, fallbackResponse, tempFile, targetFile)
            } else {
                saveResponseBody(region, response, tempFile, targetFile)
            }

            refreshInstalledMaps()
            _selectedMap.value = targetFile
            _downloadStatus.value = DownloadStatus.Completed(region.id, targetFile)
        } catch (e: Exception) {
            Log.e(TAG, "Download error for ${region.id}", e)
            if (tempFile.exists()) tempFile.delete()
            _downloadStatus.value = DownloadStatus.Error(region.id, e.message ?: "Erro desconhecido")
        }
    }

    private fun saveResponseBody(
        region: MapRegion,
        response: okhttp3.Response,
        tempFile: File,
        targetFile: File
    ) {
        val body = response.body ?: throw Exception("Corpo da resposta vazio")
        val contentLength = if (body.contentLength() > 0) body.contentLength() else region.sizeBytes

        body.byteStream().use { input ->
            FileOutputStream(tempFile).use { output ->
                val buffer = ByteArray(64 * 1024)
                var bytesRead: Int
                var totalBytesRead = 0L
                var lastTime = System.currentTimeMillis()
                var bytesSinceLastTime = 0L
                var speedKbps = 0L

                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                    totalBytesRead += bytesRead
                    bytesSinceLastTime += bytesRead

                    val now = System.currentTimeMillis()
                    if (now - lastTime >= 500) {
                        val durationSec = (now - lastTime) / 1000.0
                        speedKbps = ((bytesSinceLastTime / 1024.0) / durationSec).toLong()
                        lastTime = now
                        bytesSinceLastTime = 0L

                        val progress = if (contentLength > 0) {
                            (totalBytesRead.toFloat() / contentLength).coerceIn(0f, 1f)
                        } else 0f

                        _downloadStatus.value = DownloadStatus.Downloading(
                            regionId = region.id,
                            progress = progress,
                            downloadedBytes = totalBytesRead,
                            totalBytes = contentLength,
                            speedKbps = speedKbps
                        )
                    }
                }
                output.flush()
            }
        }

        if (targetFile.exists()) {
            targetFile.delete()
        }
        if (!tempFile.renameTo(targetFile)) {
            tempFile.copyTo(targetFile, overwrite = true)
            tempFile.delete()
        }
    }

    /**
     * Imports a user-selected .map file (e.g. from Downloads or SD card via SAF)
     * into the app's local offline maps directory.
     */
    suspend fun importMapFromUri(uri: Uri): File? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val displayName = getFileNameFromUri(uri) ?: "importado_${System.currentTimeMillis()}.map"
            val targetFile = File(getMapsDirectory(), displayName)

            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }

            refreshInstalledMaps()
            _selectedMap.value = targetFile
            targetFile
        } catch (e: Exception) {
            Log.e(TAG, "Erro importando mapa via URI", e)
            null
        }
    }

    private fun getFileNameFromUri(uri: Uri): String? {
        var name: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        name = it.getString(nameIndex)
                    }
                }
            }
        }
        if (name == null) {
            name = uri.path?.substringAfterLast('/')
        }
        return name
    }

    fun deleteMap(file: File): Boolean {
        val deleted = file.delete()
        if (deleted) {
            refreshInstalledMaps()
            if (_selectedMap.value == file) {
                _selectedMap.value = _installedMaps.value.firstOrNull()
            }
        }
        return deleted
    }

    fun resetDownloadStatus() {
        _downloadStatus.value = DownloadStatus.Idle
    }
}

