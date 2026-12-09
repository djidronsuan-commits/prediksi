package com.example.prediksisampah

// kode keenam

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DataAdapter(

    private val onKlik: (Data) -> Unit,

    ) : RecyclerView.Adapter<DataAdapter.VH>() {
    private val data = mutableListOf<Data>()

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val id: TextView = v.findViewById(R.id.tvId)
        val info: TextView = v.findViewById(R.id.tvInfo)
        val target: TextView = v.findViewById(R.id.tvTarget)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_data, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val p = data[position]
        h.id.text = "Rumah ${p.Rumah}"
        h.info.text = "Minggu ${p.Minggu} · ${p.Tanggal} · ${p.Orang_Rumah} orang"
        h.target.text = "${formatKg(p.Target_kg)} kg"
        h.itemView.setOnClickListener { onKlik(p) }
    }

    override fun getItemCount() = data.size
    fun setData(newItems: List<Data>) {
        data.clear()
        data.addAll(newItems)
        notifyDataSetChanged()
    }
}

// kode keenam
