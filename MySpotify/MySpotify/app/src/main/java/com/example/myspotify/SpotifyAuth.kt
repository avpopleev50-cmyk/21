package com.example.myspotify

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

class SpotifyAuth(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("auth", Context.MODE_PRIVATE)
    private val http = OkHttpClient()

    private fun b64(b: ByteArray) =
        Base64.encodeToString(b, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)

    fun loginIntent(): Intent {
        val verifier = b64(ByteArray(48).also { SecureRandom().nextBytes(it) })
        prefs.edit().putString("verifier", verifier).apply()
        val challenge = b64(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray()))
        val uri = Uri.parse("https://accounts.spotify.com/authorize").buildUpon()
            .appendQueryParameter("client_id", Config.CLIENT_ID)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", Config.REDIRECT_URI)
            .appendQueryParameter("scope", Config.SCOPES)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", challenge)
            .build()
        return Intent(Intent.ACTION_VIEW, uri)
    }

    suspend fun handleCallback(uri: Uri): Boolean {
        val code = uri.getQueryParameter("code") ?: return false
        val verifier = prefs.getString("verifier", null) ?: return false
        return token(
            FormBody.Builder()
                .add("client_id", Config.CLIENT_ID)
                .add("grant_type", "authorization_code")
                .add("code", code)
                .add("redirect_uri", Config.REDIRECT_URI)
                .add("code_verifier", verifier)
                .build()
        )
    }

    suspend fun refresh(): Boolean {
        val rt = prefs.getString("refresh", null) ?: return false
        return token(
            FormBody.Builder()
                .add("client_id", Config.CLIENT_ID)
                .add("grant_type", "refresh_token")
                .add("refresh_token", rt)
                .build()
        )
    }

    private suspend fun token(body: FormBody): Boolean = withContext(Dispatchers.IO) {
        val req = Request.Builder().url("https://accounts.spotify.com/api/token").post(body).build()
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) return@withContext false
            val j = JSONObject(r.body!!.string())
            prefs.edit().putString("access", j.getString("access_token")).apply()
            if (j.has("refresh_token")) prefs.edit().putString("refresh", j.getString("refresh_token")).apply()
            true
        }
    }

    fun accessToken(): String? = prefs.getString("access", null)
    fun isLoggedIn() = prefs.getString("refresh", null) != null
    fun logout() = prefs.edit().clear().apply()
}
