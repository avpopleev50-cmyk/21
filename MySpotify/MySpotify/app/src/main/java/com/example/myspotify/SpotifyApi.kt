package com.example.myspotify

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

data class NowPlaying(val title: String, val artist: String, val isPlaying: Boolean)

class SpotifyApi(private val auth: SpotifyAuth) {
    private val http = OkHttpClient()
    private val base = "https://api.spotify.com/v1"

    private suspend fun call(method: String, path: String): String? = withContext(Dispatchers.IO) {
        suspend fun once(): okhttp3.Response {
            val body = if (method == "GET") null else "".toRequestBody("application/json".toMediaType())
            val req = Request.Builder().url(base + path)
                .header("Authorization", "Bearer ${auth.accessToken()}")
                .method(method, body).build()
            return http.newCall(req).execute()
        }
        var r = once()
        if (r.code == 401 && auth.refresh()) { r.close(); r = once() }
        r.use { if (it.code == 200) it.body?.string() else null }
    }

    suspend fun nowPlaying(): NowPlaying? {
        val s = call("GET", "/me/player/currently-playing") ?: return null
        val j = JSONObject(s)
        val item = j.optJSONObject("item") ?: return null
        val artist = item.getJSONArray("artists").getJSONObject(0).getString("name")
        return NowPlaying(item.getString("name"), artist, j.optBoolean("is_playing"))
    }

    suspend fun play() { call("PUT", "/me/player/play") }
    suspend fun pause() { call("PUT", "/me/player/pause") }
    suspend fun next() { call("POST", "/me/player/next") }
    suspend fun previous() { call("POST", "/me/player/previous") }
}
