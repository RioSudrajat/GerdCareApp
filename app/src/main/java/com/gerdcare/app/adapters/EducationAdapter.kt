package com.gerdcare.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gerdcare.app.R
import com.gerdcare.app.models.EducationSection

class EducationAdapter(
    private var sections: List<EducationSection>
) : RecyclerView.Adapter<EducationAdapter.EducationViewHolder>() {

    fun updateList(newSections: List<EducationSection>) {
        sections = newSections
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EducationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_education_section, parent, false)
        return EducationViewHolder(view)
    }

    override fun onBindViewHolder(holder: EducationViewHolder, position: Int) {
        holder.bind(sections[position])
    }

    override fun getItemCount(): Int = sections.size

    inner class EducationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivIcon: ImageView = itemView.findViewById(R.id.iv_section_icon)
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_section_title)
        private val ivExpand: ImageView = itemView.findViewById(R.id.iv_expand_icon)
        private val llContent: LinearLayout = itemView.findViewById(R.id.ll_content_container)

        fun bind(section: EducationSection) {
            ivIcon.setImageResource(section.iconRes)
            tvTitle.text = section.title

            // Update expand icon
            ivExpand.setImageResource(
                if (section.expanded) R.drawable.ic_expand_less
                else R.drawable.ic_expand_more
            )

            // Show/hide content
            llContent.visibility = if (section.expanded) View.VISIBLE else View.GONE
            llContent.removeAllViews()

            if (section.expanded) {
                section.content.forEach { text ->
                    val bulletView = LayoutInflater.from(itemView.context)
                        .inflate(R.layout.item_bullet_text, llContent, false)
                    val tvBullet = bulletView.findViewById<TextView>(R.id.tv_bullet_text)
                    tvBullet.text = text
                    llContent.addView(bulletView)
                }
            }

            // Click listener
            itemView.setOnClickListener {
                section.expanded = !section.expanded
                notifyItemChanged(adapterPosition)
            }
        }
    }
}