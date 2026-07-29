package com.elitefairway.golf.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.elitefairway.golf.R
import com.elitefairway.golf.databinding.ItemDateBinding
import com.elitefairway.golf.ui.common.DateItem

class DateAdapter(
    private val dates: List<DateItem>,
    private val onDateSelected: (DateItem) -> Unit
) : RecyclerView.Adapter<DateAdapter.DateViewHolder>() {

    private var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DateViewHolder {
        val binding = ItemDateBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DateViewHolder(binding)
    }

    override fun getItemCount(): Int = dates.size

    override fun onBindViewHolder(holder: DateViewHolder, position: Int) {
        holder.bind(dates[position], position == selectedPosition)
    }

    inner class DateViewHolder(
        private val binding: ItemDateBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DateItem, isSelected: Boolean) = with(binding) {
            val context = root.context
            dateDay.text = item.weekday
            dateNumber.text = item.dayNumber
            dateCard.isChecked = isSelected

            if (isSelected) {
                dateCard.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.primary_container)
                )
                dateDay.setTextColor(ContextCompat.getColor(context, R.color.inverse_primary))
                dateNumber.setTextColor(ContextCompat.getColor(context, R.color.on_primary))
            } else {
                dateCard.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.surface_container_lowest)
                )
                dateDay.setTextColor(ContextCompat.getColor(context, R.color.on_surface_variant))
                dateNumber.setTextColor(ContextCompat.getColor(context, R.color.on_surface))
            }

            root.setOnClickListener {
                val previous = selectedPosition
                selectedPosition = this@DateViewHolder.adapterPosition
                notifyItemChanged(previous)
                notifyItemChanged(selectedPosition)
                onDateSelected(item)
            }
        }
    }
}
