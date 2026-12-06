package com.emran.mistick

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable

data class AppEntry(
    val packageName: String,
    val label: String,
    val banner: Drawable?,   // banner TV 16:9 (jika ada)
    val icon: Drawable,
    val launch: Intent,
)

/** Senarai semua app yang terpasang dan boleh dibuka (tiada iklan, tiada cadangan). */
object AppRepository {

    // YouTube untuk TV: dipaparkan dahulu jika ada
    private val PINNED = listOf(
        "com.teamsmart.videomanager.tv",      // SmartTube stable
        "com.liskovsoft.smarttubetv.beta",    // SmartTube beta
        "com.liskovsoft.smarttubetv",
        "com.google.android.youtube.tv",      // YouTube rasmi
    )

    fun load(context: Context): List<AppEntry> {
        val pm = context.packageManager
        val self = context.packageName
        val seen = LinkedHashMap<String, AppEntry>()

        fun add(list: List<ResolveInfo>, leanback: Boolean) {
            for (ri in list) {
                val ai = ri.activityInfo ?: continue
                val pkg = ai.packageName
                if (pkg == self || seen.containsKey(pkg)) continue
                val launch = (if (leanback) pm.getLeanbackLaunchIntentForPackage(pkg) else null)
                    ?: pm.getLaunchIntentForPackage(pkg)
                    ?: continue
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                val banner = try { ai.loadBanner(pm) ?: ai.applicationInfo.loadBanner(pm) } catch (e: Exception) { null }
                seen[pkg] = AppEntry(
                    packageName = pkg,
                    label = ri.loadLabel(pm).toString().trim(),
                    banner = banner,
                    icon = ri.loadIcon(pm),
                    launch = launch,
                )
            }
        }

        val tv = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val phone = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        add(pm.queryIntentActivities(tv, 0), leanback = true)
        add(pm.queryIntentActivities(phone, 0), leanback = false)

        return seen.values.sortedWith(
            compareBy<AppEntry> { PINNED.indexOf(it.packageName).let { i -> if (i < 0) Int.MAX_VALUE else i } }
                .thenBy { it.label.lowercase() }
        )
    }
}
