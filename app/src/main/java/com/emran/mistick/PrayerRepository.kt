package com.emran.mistick

import android.content.Context
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

/**
 * Ambil waktu solat sebulan dari e-Solat JAKIM dan simpan cache,
 * supaya waktu tetap keluar walaupun TV tiada internet.
 */
class PrayerRepository(context: Context) {

    companion object {
        const val ZONE = "JHR02" // Johor Bahru, Kota Tinggi, Mersing, Kulai (termasuk Taman Kempas)
        private const val URL_MONTH =
            "https://www.e-solat.gov.my/index.php?r=esolatApi/TakwimSolat&period=month&zone="
        private const val PREF = "prayer_cache"
    }

    private val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    /** Data dari cache (boleh kosong). */
    fun cached(): List<PrayerDay> {
        val json = prefs.getString("json_$ZONE", null) ?: return emptyList()
        return try { PrayerLogic.parse(json) } catch (e: Exception) { emptyList() }
    }

    /** Perlu muat turun? Tiada data untuk hari ini, atau cache lebih 12 jam. */
    fun needsRefresh(days: List<PrayerDay>, today: LocalDate): Boolean {
        if (PrayerLogic.dayFor(days, today) == null) return true
        val age = System.currentTimeMillis() - prefs.getLong("time_$ZONE", 0L)
        return age > 12 * 60 * 60 * 1000L
    }

    /** Muat turun (panggil dari background thread). Pulangkan true jika berjaya. */
    fun fetch(): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(URL_MONTH + ZONE).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                setRequestProperty("User-Agent", "MistickLauncher/1.0 (Android TV)")
            }
            if (conn.responseCode != 200) return false
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            if (PrayerLogic.parse(body).isEmpty()) return false
            prefs.edit()
                .putString("json_$ZONE", body)
                .putLong("time_$ZONE", System.currentTimeMillis())
                .apply()
            true
        } catch (e: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }
}
