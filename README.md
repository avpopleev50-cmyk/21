# MySpotify (личный клиент)

1. Android Studio -> Open -> эта папка (Gradle wrapper создастся сам).
2. В app/src/main/java/com/example/myspotify/Config.kt вставьте CLIENT_ID.
3. В Spotify Dashboard: Redirect URI = myspotify://callback, добавьте свой аккаунт в User Management.
4. Запустите на телефоне. Для управления плеером нужен Premium и запущенный Spotify.

Дальше: библиотека/поиск, раскладки, «Моя волна».

## Сборка APK без компьютера
Загрузите проект в свой репозиторий GitHub (ветка main), вкладка Actions -> Build APK -> Run workflow.
Готовый app-debug.apk скачивается из Artifacts.
