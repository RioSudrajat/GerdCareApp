package com.gerdcare.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gerdcare.app.R
import com.gerdcare.app.models.DailySummary

class HistoryAdapter : ListAdapter<DailySummary, HistoryAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history_day, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDate: TextView = itemView.findViewById(R.id.tv_history_date)
        private val tvWater: TextView = itemView.findViewById(R.id.tv_history_water)
        private val imgMood: ImageView = itemView.findViewById(R.id.img_history_mood)

        fun bind(summary: DailySummary) {
            tvDate.text = summary.date
            tvWater.text = summary.waterCount.toString()
            
            val moodRes = when (summary.avgSymptomSeverity?.takeIf { it > 0 }?.toInt()) {
                1 -> R.drawable.ic_mood_great
                2 -> R.drawable.ic_mood_good
                3 -> R.drawable.ic_mood_okay
                4 -> R.drawable.ic_mood_bad
                5 -> R.drawable.ic_mood_terrible
                else -> R.drawable.ic_mood_good // Default/Empty
            }
            imgMood.setImageResource(moodRes)
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<DailySummary>() {
        override fun areItemsTheSame(oldItem: DailySummary, newItem: DailySummary) = oldItem.date == newItem.date
        override fun areContentsTheSame(oldItem: DailySummary, newItem: DailySummary) = oldItem == newItem
    }
}
