package com.gerdcare.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gerdcare.app.R
import com.gerdcare.app.models.Reminder
import com.google.android.material.switchmaterial.SwitchMaterial

class ReminderAdapter(
    private val onToggle: (Reminder) -> Unit,
    private val onDelete: (Reminder) -> Unit,
    private val onItemClick: (Reminder) -> Unit
) : ListAdapter<Reminder, ReminderAdapter.ReminderViewHolder>(ReminderDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_reminder, parent, false)
        return ReminderViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ReminderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tv_reminder_name)
        private val tvTime: TextView = itemView.findViewById(R.id.tv_reminder_time)
        private val switchEnabled: SwitchMaterial = itemView.findViewById(R.id.switch_reminder_enabled)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_reminder)

        fun bind(reminder: Reminder) {
            tvName.text = reminder.name
            tvTime.text = reminder.time
            switchEnabled.isChecked = reminder.enabled

            // Update opacity based on enabled state
            itemView.alpha = if (reminder.enabled) 1.0f else 0.5f

            itemView.setOnClickListener {
                onItemClick(reminder)
            }

            switchEnabled.setOnCheckedChangeListener { _, _ ->
                onToggle(reminder)
            }

            btnDelete.setOnClickListener {
                onDelete(reminder)
            }
        }
    }

    private class ReminderDiffCallback : DiffUtil.ItemCallback<Reminder>() {
        override fun areItemsTheSame(oldItem: Reminder, newItem: Reminder): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Reminder, newItem: Reminder): Boolean {
            return oldItem == newItem
        }
    }
}