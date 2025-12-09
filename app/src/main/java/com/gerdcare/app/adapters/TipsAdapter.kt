package com.gerdcare.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.gerdcare.app.R
import com.gerdcare.app.models.TipCategory

class TipsAdapter(
    private var categories: List<TipCategory>
) : RecyclerView.Adapter<TipsAdapter.TipViewHolder>() {

    fun updateList(newCategories: List<TipCategory>) {
        categories = newCategories
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TipViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tip_category, parent, false)
        return TipViewHolder(view)
    }

    override fun onBindViewHolder(holder: TipViewHolder, position: Int) {
        holder.bind(categories[position])
    }

    override fun getItemCount(): Int = categories.size

    inner class TipViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: CardView = itemView.findViewById(R.id.card_tip_category)
        private val ivIcon: ImageView = itemView.findViewById(R.id.iv_tip_icon)
        private val tvTitle: TextView = itemView.findViewById(R.id.tv_tip_title)
        private val tvSubtitle: TextView = itemView.findViewById(R.id.tv_tip_subtitle)
        private val tvItemCount: TextView = itemView.findViewById(R.id.tv_item_count)
        private val ivExpand: ImageView = itemView.findViewById(R.id.iv_expand_icon)
        private val llContent: LinearLayout = itemView.findViewById(R.id.ll_tip_content)

        fun bind(category: TipCategory) {
            ivIcon.setImageResource(category.iconRes)
            tvTitle.text = category.title
            tvSubtitle.text = category.subtitle
            tvItemCount.text = "${category.items.size} tips"

            // Set color
            val color = ContextCompat.getColor(itemView.context, category.colorRes)
            ivIcon.setColorFilter(color)

            // Update expand icon
            ivExpand.setImageResource(
                if (category.expanded) R.drawable.ic_expand_less
                else R.drawable.ic_expand_more
            )

            // Show/hide content
            llContent.visibility = if (category.expanded) View.VISIBLE else View.GONE
            llContent.removeAllViews()

            if (category.expanded) {
                // Add subtitle header
                val headerView = LayoutInflater.from(itemView.context)
                    .inflate(R.layout.item_tip_header, llContent, false)
                val tvHeader = headerView.findViewById<TextView>(R.id.tv_tip_header)
                tvHeader.text = category.subtitle
                llContent.addView(headerView)

                // Add items
                category.items.forEach { text ->
                    val itemView = LayoutInflater.from(itemView.context)
                        .inflate(R.layout.item_tip_item, llContent, false)
                    val tvItem = itemView.findViewById<TextView>(R.id.tv_tip_item)
                    val ivCheck = itemView.findViewById<ImageView>(R.id.iv_check_icon)

                    tvItem.text = text
                    ivCheck.setColorFilter(color)

                    llContent.addView(itemView)
                }
            }

            // Click listener
            cardView.setOnClickListener {
                category.expanded = !category.expanded
                notifyItemChanged(adapterPosition)
            }
        }
    }
}