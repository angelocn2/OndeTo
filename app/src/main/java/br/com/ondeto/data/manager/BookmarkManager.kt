package br.com.ondeto.data.manager

import android.content.Context
import br.com.ondeto.data.model.Bookmark
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class BookmarkManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("ondeto_bookmarks", Context.MODE_PRIVATE)
    private val PREF_KEY = "saved_bookmarks"

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()

    init {
        loadBookmarks()
    }

    private fun loadBookmarks() {
        val jsonString = prefs.getString(PREF_KEY, null) ?: return
        val list = mutableListOf<Bookmark>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Bookmark(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        description = obj.optString("description", ""),
                        latitude = obj.getDouble("latitude"),
                        longitude = obj.getDouble("longitude"),
                        timestamp = obj.getLong("timestamp")
                    )
                )
            }
            _bookmarks.value = list
        } catch (_: Exception) {}
    }

    fun addBookmark(title: String, description: String, latitude: Double, longitude: Double) {
        val newBookmark = Bookmark(
            title = title,
            description = description,
            latitude = latitude,
            longitude = longitude
        )
        val current = _bookmarks.value.toMutableList()
        current.add(0, newBookmark)
        _bookmarks.value = current
        saveBookmarks(current)
    }

    fun deleteBookmark(id: String) {
        val current = _bookmarks.value.filter { it.id != id }
        _bookmarks.value = current
        saveBookmarks(current)
    }

    private fun saveBookmarks(list: List<Bookmark>) {
        val array = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("title", item.title)
            obj.put("description", item.description)
            obj.put("latitude", item.latitude)
            obj.put("longitude", item.longitude)
            obj.put("timestamp", item.timestamp)
            array.put(obj)
        }
        prefs.edit().putString(PREF_KEY, array.toString()).apply()
    }
}

