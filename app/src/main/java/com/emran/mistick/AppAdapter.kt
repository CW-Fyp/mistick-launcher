package com.emran.mistick

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class AppAdapter : RecyclerView.Adapter<AppAdapter.VH>() {

    private var items: List<AppEntry> = emptyList()

    /** Fokus remote terus pada app pertama bila Home mula dibuka. */
    var focusFirst = true

    fun submit(list: List<AppEntry>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val banner: ImageView = v.findViewById(R.id.banner)
        val icon: ImageView = v.findViewById(R.id.icon)
        val label: TextView = v.findViewById(R.id.label)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val app = items[position]
        h.label.text = app.label
        if (position == 0 && focusFirst) {
            focusFirst = false
            h.itemView.post { h.itemView.requestFocus() }
        }
        if (app.banner != null) {
            h.banner.setImageDrawable(app.banner)
            h.banner.visibility = View.VISIBLE
            h.icon.visibility = View.GONE
        } else {
            h.icon.setImageDrawable(app.icon)
            h.icon.visibility = View.VISIBLE
            h.banner.visibility = View.GONE
        }
        h.itemView.setOnClickListener {
            try {
                it.context.startActivity(app.launch)
            } catch (e: Exception) {
                Toast.makeText(it.context, "Tak dapat buka ${app.label}", Toast.LENGTH_SHORT).show()
            }
        }
        h.itemView.setOnFocusChangeListener { v, focused ->
            val s = if (focused) 1.08f else 1f
            v.animate().scaleX(s).scaleY(s).setDuration(140).start()
            h.label.isSelected = focused // marquee bila nama panjang
        }
    }
}
