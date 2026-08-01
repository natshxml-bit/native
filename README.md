# TsukiNest Native (Kotlin + Jetpack Compose)

Native Android rewrite (bukan webview) buat 3 fitur: Home, Manga Detail, Chapter Reader.
Konek langsung ke proxy production lu di `https://tsukinest.my.id/api/proxy/...` — sama kayak
web app, jadi backend cnest URL + API key tetap gak pernah kesentuh di sisi app.

## Struktur
```
app/src/main/java/com/tsukinest/app/
├── MainActivity.kt
├── data/
│   ├── model/Models.kt          # data class + mapper (setara transformItem() di web)
│   ├── remote/ApiService.kt     # Retrofit interface + client
│   └── repository/MangaRepository.kt
└── ui/
    ├── theme/Theme.kt           # dark OLED theme
    ├── components/MangaCard.kt
    ├── home/                    # HomeScreen + HomeViewModel
    ├── detail/                  # MangaDetailScreen + ViewModel
    ├── reader/                  # ChapterReaderScreen + ViewModel
    └── navigation/NavGraph.kt   # home -> detail/{slug} -> reader/{chapterId}
```

## Cara build
Paling gampang: buka folder ini di **Android Studio** (File > Open), biarin Gradle sync
(bakal auto-generate gradlew). Run ke device/emulator, atau Build > Generate Signed Bundle/APK.

Kalo mau coba dari Termux, install `gradle` (berat, butuh JDK 17) lalu:
```
gradle wrapper --gradle-version 8.7
./gradlew assembleDebug
```
APK hasil ada di `app/build/outputs/apk/debug/app-debug.apk`.

## Yang perlu lu cek/sesuaiken
- Field response API (`data/model/Models.kt`) gue susun berdasarkan tipe TypeScript
  (`lib/api.ts`, `types/manga.ts`) di project Next.js lu — tapi gue belum liat JSON asli
  dari `/api/proxy/home`, `/detail/{slug}`, `/chapter/{slug}`. Kalo ada field yang null/kepotong
  pas jalan, kemungkinan besar nama field di JSON beda dikit — tinggal cocokin di Models.kt.
- Belum ada: search, genre/filter, library/bookmark (butuh Firebase Auth + Firestore native
  SDK kalo mau port fitur itu), offline caching, image proxy (wsrv.nl) resizing.
- Chapter reader masih vertical scroll polos, belum ada zoom/pinch atau page mode kayak web.
