package com.kidblunt.pitchsong.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Color
import com.kidblunt.pitchsong.ui.theme.AmberText
import com.kidblunt.pitchsong.ui.theme.CyanText
import com.kidblunt.pitchsong.ui.theme.SuccessText
import com.kidblunt.pitchsong.ui.theme.Violet2Text
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class RequestStatus(val label: String) {
    REQUESTED("Requested"),
    PAID("Paid"),
    IN_PROGRESS("In progress"),
    COMPLETED("Completed");

    val color: Color
        @androidx.compose.runtime.Composable get() = when (this) {
            REQUESTED -> Violet2Text
            PAID -> CyanText
            IN_PROGRESS -> AmberText
            COMPLETED -> SuccessText
        }

    val rawValue: String get() = name.lowercase()

    companion object {
        fun fromRaw(raw: String): RequestStatus =
            entries.firstOrNull { it.rawValue == raw } ?: REQUESTED
    }
}

data class SongRequest(
    val id: String = UUID.randomUUID().toString(),
    val artistName: String,
    val songTitle: String,
    val songLink: String,
    val genre: String,
    val packageID: String,
    val packageName: String,
    val categoryTitle: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: RequestStatus = RequestStatus.REQUESTED,
)

/// Keeps the artist's order history on this device only (no server).
class RequestStore(context: Context) {

    private val sp: SharedPreferences =
        context.getSharedPreferences("pitchsong.requests", Context.MODE_PRIVATE)

    private val key = "pitchsong.requests.v1"

    private val _requests = mutableStateListOf<SongRequest>()
    val requests: List<SongRequest> get() = _requests

    init {
        load()
    }

    fun add(request: SongRequest) {
        _requests.add(0, request)
        save()
    }

    fun setStatus(status: RequestStatus, id: String) {
        val index = _requests.indexOfFirst { it.id == id }
        if (index >= 0) {
            _requests[index] = _requests[index].copy(status = status)
            save()
        }
    }

    fun delete(id: String) {
        _requests.removeAll { it.id == id }
        save()
    }

    private fun load() {
        val raw = sp.getString(key, null) ?: return
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                _requests.add(
                    SongRequest(
                        id = o.getString("id"),
                        artistName = o.getString("artistName"),
                        songTitle = o.getString("songTitle"),
                        songLink = o.getString("songLink"),
                        genre = o.getString("genre"),
                        packageID = o.getString("packageID"),
                        packageName = o.getString("packageName"),
                        categoryTitle = o.getString("categoryTitle"),
                        createdAt = o.getLong("createdAt"),
                        status = RequestStatus.fromRaw(o.getString("status")),
                    )
                )
            }
        } catch (_: Exception) {
            _requests.clear()
        }
    }

    private fun save() {
        val array = JSONArray()
        for (r in _requests) {
            array.put(
                JSONObject()
                    .put("id", r.id)
                    .put("artistName", r.artistName)
                    .put("songTitle", r.songTitle)
                    .put("songLink", r.songLink)
                    .put("genre", r.genre)
                    .put("packageID", r.packageID)
                    .put("packageName", r.packageName)
                    .put("categoryTitle", r.categoryTitle)
                    .put("createdAt", r.createdAt)
                    .put("status", r.status.rawValue)
            )
        }
        sp.edit().putString(key, array.toString()).apply()
    }
}
