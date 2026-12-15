package com.example.myspotify

object Config {
    // Вставьте свой Client ID из Spotify Developer Dashboard
    const val CLIENT_ID = "YOUR_CLIENT_ID"
    const val REDIRECT_URI = "myspotify://callback"
    const val SCOPES = "user-read-private user-read-playback-state user-modify-playback-state " +
        "user-read-currently-playing user-top-read user-library-read user-library-modify playlist-read-private"
}
