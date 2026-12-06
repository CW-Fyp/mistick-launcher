package com.emran.mistick

import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private val main = Handler(Looper.getMainLooper())
    private val io = Executors.newSingleThreadExecutor()
    private val clockFmt = DateTimeFormatter.ofPattern("HH:mm")

    private lateinit var prayers: PrayerRepository
    private lateinit var adapter: AppAdapter
    private lateinit var grid: RecyclerView
    private lateinit var clock: TextView
    private lateinit var date: TextView
    private lateinit var hijri: TextView
    private lateinit var nextText: TextView
    private lateinit var prayerRow: LinearLayout
    private lateinit var zoneChip: TextView

    private var days: List<PrayerDay> = emptyList()
    private var shownDate: LocalDate? = null
    private var fetching = false
    private var lastTry = 0L
    private var firstLoad = true

    private val tick = object : Runnable {
        override fun run() {
            refreshClockAndPrayers()
            main.postDelayed(this, 1000L)
        }
    }

    // Senarai app dikemas kini bila app dipasang / dibuang
    private val pkgReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) = loadApps()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prayers = PrayerRepository(this)
        clock = findViewById(R.id.clock)
        date = findViewById(R.id.date)
        hijri = findViewById(R.id.hijri)
        nextText = findViewById(R.id.next_prayer)
        prayerRow = findViewById(R.id.prayer_row)
        grid = findViewById(R.id.grid)
        zoneChip = findViewById(R.id.zone)
        zoneChip.setOnClickListener { pickZone() }
        updateZoneChip()

        adapter = AppAdapter()
        grid.layoutManager = GridLayoutManager(this, 5)
        grid.adapter = adapter
        grid.itemAnimator = null

        findViewById<View>(R.id.settings).setOnClickListener {
            try { startActivity(Intent(Settings.ACTION_SETTINGS)) } catch (_: Exception) {}
        }

        registerReceiver(pkgReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        })

        days = prayers.cached()
    }

    override fun onResume() {
        super.onResume()
        loadApps()
        main.removeCallbacks(tick)
        main.post(tick)
    }

    override fun onPause() {
        super.onPause()
        main.removeCallbacks(tick)
    }

    override fun onDestroy() {
        super.onDestroy()
        try { unregisterReceiver(pkgReceiver) } catch (_: Exception) {}
        io.shutdownNow()
    }

    // Ini launcher: butang Back di Home tak buat apa-apa
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {}

    private fun loadApps() {
        io.execute {
            val apps = try { AppRepository.load(this) } catch (e: Exception) { emptyList() }
            main.post {
                adapter.submit(apps)
                if (firstLoad && apps.isNotEmpty()) {
                    firstLoad = false
                    grid.post { grid.getChildAt(0)?.requestFocus() }
                }
            }
        }
    }

    private fun refreshClockAndPrayers() {
        val now = LocalDateTime.now()
        val today = now.toLocalDate()
        clock.text = now.format(clockFmt)

        // Cuba muat turun bila perlu. Jika gagal: cuba semula 30 saat (tiada data langsung,
        // cth. TV baru hidup & Wi-Fi belum sambung) atau 5 minit (ada cache).
        val sinceTry = System.currentTimeMillis() - lastTry
        val wait = if (days.isEmpty()) 30_000L else 5 * 60_000L
        if (!fetching && sinceTry > wait && prayers.needsRefresh(days, today)) {
            fetching = true
            lastTry = System.currentTimeMillis()
            io.execute {
                val ok = prayers.fetch()
                main.post {
                    fetching = false
                    if (ok) { days = prayers.cached(); shownDate = null }
                }
            }
        }

        if (shownDate != today) {
            shownDate = today
            date.text = PrayerLogic.malayDate(today)
            val d = PrayerLogic.dayFor(days, today)
            hijri.text = d?.let { PrayerLogic.hijriText(it.hijri) } ?: ""
            buildPrayerRow(d)
        }

        val next = PrayerLogic.next(days, now)
        nextText.text = when {
            next != null -> "Seterusnya: ${next.prayer.label} ${next.at.toLocalTime().format(clockFmt)}" +
                    " · dalam ${PrayerLogic.countdown(now, next.at)} · ${Zones.find(prayers.zone)?.areas ?: ""}"
            days.isEmpty() -> "Menunggu sambungan internet untuk waktu solat JAKIM…"
            else -> ""
        }
        highlight(next?.takeIf { it.at.toLocalDate() == today }?.prayer?.key)
    }

    /** Pilih lokasi (zon JAKIM) guna remote. */
    private fun pickZone() {
        val all = Zones.ALL
        val labels = all.map { "${it.code} · ${it.state} — ${it.areas}" }.toTypedArray()
        val current = all.indexOfFirst { it.code == prayers.zone }
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Pilih lokasi waktu solat")
            .setSingleChoiceItems(labels, current) { dlg, which ->
                prayers.zone = all[which].code
                days = prayers.cached()
                shownDate = null
                lastTry = 0L          // terus muat turun zon baru
                updateZoneChip()
                refreshClockAndPrayers()
                dlg.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateZoneChip() {
        val z = Zones.find(prayers.zone)
        zoneChip.text = "\uD83D\uDCCD ${z?.state ?: ""} · ${prayers.zone}"
    }

    private fun buildPrayerRow(day: PrayerDay?) {
        prayerRow.removeAllViews()
        if (day == null) return
        val inf = LayoutInflater.from(this)
        for (p in day.times) {
            val v = inf.inflate(R.layout.item_prayer, prayerRow, false)
            v.tag = p.key
            v.findViewById<TextView>(R.id.p_label).text = p.label
            v.findViewById<TextView>(R.id.p_time).text = p.time.format(clockFmt)
            prayerRow.addView(v)
        }
    }

    private fun highlight(key: String?) {
        for (i in 0 until prayerRow.childCount) {
            val v = prayerRow.getChildAt(i)
            v.isActivated = v.tag == key
        }
    }
}
