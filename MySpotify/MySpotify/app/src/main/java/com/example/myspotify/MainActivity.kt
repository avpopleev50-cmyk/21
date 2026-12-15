package com.example.myspotify

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var auth: SpotifyAuth
    private lateinit var api: SpotifyApi
    private lateinit var themes: ThemeStore
    private var loggedIn by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = SpotifyAuth(this); api = SpotifyApi(auth); themes = ThemeStore(this)
        loggedIn = auth.isLoggedIn()
        handle(intent)
        setContent {
            var palette by remember { mutableStateOf(themes.load()) }
            AppTheme(palette) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.statusBarsPadding().padding(16.dp)) {
                        ThemePicker(palette) { palette = it; themes.save(it) }
                        Spacer(Modifier.height(24.dp))
                        if (loggedIn) Player() else Login()
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); handle(intent) }

    private fun handle(i: Intent?) {
        val data = i?.data ?: return
        if (data.scheme == "myspotify") androidx.lifecycle.lifecycleScope.launch { loggedIn = auth.handleCallback(data) }
    }


    @Composable
    private fun Login() {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("MySpotify", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(16.dp))
            Button(onClick = { startActivity(auth.loginIntent()) }) { Text("Войти через Spotify") }
        }
    }

    @Composable
    private fun Player() {
        val scope = rememberCoroutineScope()
        var now by remember { mutableStateOf<NowPlaying?>(null) }
        LaunchedEffect(Unit) { while (true) { now = api.nowPlaying(); delay(4000) } }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(now?.title ?: "Ничего не играет", style = MaterialTheme.typography.headlineSmall)
            Text(now?.artist ?: "Запустите музыку в Spotify на этом телефоне")
            Spacer(Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { scope.launch { api.previous() } }) { Text("⏮") }
                Button(onClick = { scope.launch { if (now?.isPlaying == true) api.pause() else api.play() } }) {
                    Text(if (now?.isPlaying == true) "⏸" else "▶")
                }
                Button(onClick = { scope.launch { api.next() } }) { Text("⏭") }
            }
            Spacer(Modifier.height(24.dp))
            TextButton(onClick = { auth.logout(); loggedIn = false }) { Text("Выйти") }
        }
    }

    @Composable
    private fun ThemePicker(current: AppPalette, onPick: (AppPalette) -> Unit) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Palettes.forEach { p ->
                FilterChip(selected = p.id == current.id, onClick = { onPick(p) }, label = { Text(p.name) })
            }
        }
    }
}
