# CLAUDE.md — Mistick Launcher

## Ringkasan
Launcher (Home) Android TV ringan untuk **Mi TV Stick (MITV-AESP0, Android TV 10 / API 29)** milik EMRAN.
Ganti Home asal yang penuh iklan/sponsored. Repo: `CW-Fyp/mistick-launcher` (public).

Home memaparkan:
- Jam (HH:mm), tarikh Melayu, tarikh Hijri
- Waktu solat JAKIM (Subuh, Syuruk, Zohor, Asar, Maghrib, Isyak), solat seterusnya diserlah + kiraan masa
- Pilih lokasi: 60 zon JAKIM, lalai **KDH01** (Kota Setar, Kubang Pasu/Jitra, Pokok Sena)
- Grid semua app terpasang (LEANBACK + LAUNCHER), tiada iklan. SmartTube/YouTube TV dipaparkan dahulu.
- Butang Tetapan (buka Settings Android).

## Struktur fail
```
app/src/main/java/com/emran/mistick/
  MainActivity.kt      UI Home, jam (tick 1s), dialog pilih zon, muat turun waktu solat
  PrayerLogic.kt       Logik tulen: hurai JSON e-Solat, solat seterusnya, tarikh Melayu/Hijri, tukar format sandaran
  PrayerRepository.kt  HTTP + cache SharedPreferences ikut zon (json_<ZON>, time_<ZON>, zone)
  Zones.kt             Senarai 60 zon JAKIM (sumber: api.waktusolat.app/zones)
  AppRepository.kt     Senarai app terpasang + susunan (PINNED dahulu, kemudian abjad)
  AppAdapter.kt        RecyclerView tile (banner 16:9 atau ikon), zoom bila fokus
app/src/main/res/      layout (activity_main, item_app, item_prayer), drawable, color, values
app/src/test/.../PrayerLogicTest.kt   Unit test (JUnit + org.json)
app/mistick.keystore   Kunci tandatangan tetap (pass: android, alias: mistick) supaya APK boleh update
.github/workflows/build.yml  Build + unit test + emulator API 29 + screenshot + release "latest"
SETUP.md               Panduan pasang guna phone (Bugjaeger), buang Home/sponsored stok, SmartTube
```

## Keputusan penting
- Bahasa: Kotlin, View biasa (tanpa Compose/Leanback) supaya ringan. minSdk 26, target 34. AGP 8.5.2, Gradle 8.9, Kotlin 1.9.24, Java 17.
- Build hanya di GitHub Actions (tiada Android SDK di persekitaran Claude). APK di Releases → tag `latest`.
- Hasil CI (build.log, screenshot home.png/home-focus.png, app.log, crash.log, api-check.txt) ditolak ke branch **`ci-out`** → Claude baca dengan `git fetch origin +refs/heads/ci-out:refs/remotes/origin/ci-out`.
- Sumber waktu solat: e-Solat JAKIM `period=month`; sandaran `api.waktusolat.app/v2/solat/<ZON>` (data JAKIM, masa Unix → ditukar ke format e-Solat).
- Cuba semula: 30s jika tiada data langsung (TV baru hidup), 5 min jika ada cache; refresh cache setiap 12 jam.
- YouTube: ReVanced tak sesuai untuk TV → guna **SmartTube** (dari GitHub rasmi yuliskov/SmartTube), tidak dibundel.
- Iklan stok dibuang dengan ADB dari phone (`pm disable-user` tvlauncher + tvrecommendations) — lihat SETUP.md.

## Status peranti (6 Dis 2026)
- Dipasang & berjalan di Mi TV Stick sebenar; jadi Home lalai (screenshots/selepas-mi-tv-stick-sebenar.jpg).
- Dimatikan via Bugjaeger: com.google.android.tvlauncher, com.google.android.tvrecommendations, com.mitv.tvhome.michannel.
- Home asal Xiaomi (com.mitv.tvhome.atv) BUKAN Home aktif — biarkan.
- Belum: com.xiaomi.statistic (had sesi Bugjaeger). Xiaomi TV+ (com.mitv.tvhome.mitvplus): tunggu keputusan EMRAN.
- Jangan matikan: mitv.service, updateservice, videoplayer, partnersetup, partnercustomizer, wfdsinkhelperservice.

## Isu tertunggak
- Hari terakhir bulan selepas Isyak: "solat seterusnya" kosong sehingga data bulan baru dimuat turun.
- Keystore dalam repo public: sesiapa boleh tandatangan APK dengan kunci sama (risiko rendah untuk kegunaan peribadi).
