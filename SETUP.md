# Panduan pasang Mistick Launcher di Mi TV Stick (guna phone sahaja)

Peranti: **Mi TV Stick (MITV-AESP0), Android TV 10**. Tiada laptop diperlukan.

## 1. Hidupkan Developer options di TV
1. TV: **Settings → Device Preferences → About**.
2. Tekan **Build** 7 kali sehingga keluar "You are now a developer".
3. Kembali: **Device Preferences → Developer options → USB debugging = ON**.
4. Catat IP TV: **Settings → Network & Internet → (Wi-Fi anda)**, cth. `192.168.1.23`.

## 2. Sambung phone ke TV (Bugjaeger)
1. Phone dan TV mesti guna **Wi-Fi yang sama**.
2. Buka **Bugjaeger** → ikon **+ / Connect to network device** → isi `IP-TV:5555` (cth. `192.168.1.23:5555`).
3. Di TV akan keluar "Allow USB debugging?" → tanda **Always allow** → **OK**.

## 3. Pasang Mistick Launcher
1. Di phone, buka: **https://github.com/CW-Fyp/mistick-launcher/releases/latest**
2. Download **mistick-launcher.apk**.
3. Bugjaeger → tab **Apps / Packages** → **Install APK** → pilih fail tadi.
   (Versi baru nanti: ulang langkah sama, ia akan update atas yang lama.)

## 4. Pasang SmartTube (YouTube tanpa iklan untuk TV)
1. Download APK **hanya** dari GitHub rasmi: **https://github.com/yuliskov/SmartTube/releases**
   (jangan ambil dari laman APK lain).
2. Pasang guna Bugjaeger seperti langkah 3. Ia akan muncul **paling depan** dalam launcher.

## 5. Jadikan Mistick sebagai Home + buang iklan/sponsored stok
Dalam Bugjaeger → tab **Shell / Terminal**, taip satu demi satu:

```
pm disable-user --user 0 com.google.android.tvlauncher
pm disable-user --user 0 com.google.android.tvrecommendations
```

- Baris 1: matikan Home asal Android TV (yang penuh baris sponsored). Tekan butang **Home** di remote → Mistick terus keluar.
- Baris 2: matikan servis cadangan/sponsored.

**Nak cari app iklan Xiaomi lain?** Taip ini dan hantar hasilnya kepada Claude dulu sebelum matikan apa-apa:
```
pm list packages | grep -i -E "xiaomi|mitv|tvplus|partner"
```

### Kalau ada masalah (pulihkan Home asal)
```
pm enable com.google.android.tvlauncher
pm enable com.google.android.tvrecommendations
```

## 6. Guna launcher
- **Jam, tarikh, tarikh Hijri** di atas.
- **Waktu solat JAKIM**: kotak hijau = solat seterusnya, dengan kiraan masa.
- **📍 Lokasi** (atas kanan): tekan untuk pilih zon. Lalai **KDH01 (Kota Setar, Kubang Pasu/Jitra, Pokok Sena)**.
- **⚙ Tetapan**: buka Settings Android TV.
- Waktu solat disimpan sebulan; tetap keluar walaupun internet terputus.
