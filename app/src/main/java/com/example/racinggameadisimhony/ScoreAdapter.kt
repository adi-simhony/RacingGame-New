package com.example.racinggameadisimhony

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScoreAdapter(
    private val scores: List<ScoreEntry>,
    private val onItemClick: (ScoreEntry) -> Unit
) : RecyclerView.Adapter<ScoreAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvRank: TextView = view.findViewById(R.id.tv_rank)
        val tvName: TextView = view.findViewById(R.id.tv_name)
        val tvScore: TextView = view.findViewById(R.id.tv_score)
        val tvDate: TextView = view.findViewById(R.id.tv_date)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.score_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val entry = scores[position]
        holder.tvRank.text = "${position + 1}."
        holder.tvName.text = entry.name
        holder.tvScore.text = entry.score.toString()
        holder.tvDate.text = SimpleDateFormat("dd/MM/yy", Locale.getDefault())
            .format(Date(entry.timestamp))
        holder.itemView.setOnClickListener { onItemClick(entry) }
    }

    override fun getItemCount() = scores.size
}