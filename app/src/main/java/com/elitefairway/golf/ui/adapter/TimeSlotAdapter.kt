package com.elitefairway.golf.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.elitefairway.golf.R
import com.elitefairway.golf.databinding.ItemTimeslotBinding
import com.elitefairway.golf.util.Formatters

import com.elitefairway.golf.ui.common.TimeSlotItem

class TimeSlotAdapter(
    private var slots: List<TimeSlotItem>,
    private val onSlotSelected: (Int) -> Unit
) : RecyclerView.Adapter<TimeSlotAdapter.SlotViewHolder>() {

    private var selectedPosition = RecyclerView.NO_POSITION

    fun updateSlots(newSlots: List<TimeSlotItem>) {
        // Reset selected if it's now booked
        val currentSlot = if (selectedPosition != RecyclerView.NO_POSITION && selectedPosition < slots.size) slots[selectedPosition] else null
        slots = newSlots
        if (currentSlot != null) {
            val newIndex = slots.indexOfFirst { it.minutes == currentSlot.minutes }
            if (newIndex != -1 && slots[newIndex].isBooked) {
                selectedPosition = RecyclerView.NO_POSITION
                onSlotSelected(-1) // Signal to clear selection
            } else if (newIndex != -1) {
                selectedPosition = newIndex
            }
        }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlotViewHolder {
        val binding = ItemTimeslotBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SlotViewHolder(binding)
    }

    override fun getItemCount(): Int = slots.size

    override fun onBindViewHolder(holder: SlotViewHolder, position: Int) {
        holder.bind(slots[position], position == selectedPosition)
    }

    inner class SlotViewHolder(
        private val binding: ItemTimeslotBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TimeSlotItem, isSelected: Boolean) = with(binding) {
            val context = root.context
            slotText.text = Formatters.minutesToClock(item.minutes)
            
            if (item.isBooked) {
                slotText.isSelected = false
                slotText.setTextColor(ContextCompat.getColor(context, R.color.on_surface_variant))
                slotText.setBackgroundResource(R.drawable.bg_slot_unselected)
                slotText.alpha = 0.5f
                root.setOnClickListener(null)
            } else {
                slotText.alpha = 1.0f
                slotText.isSelected = isSelected
                slotText.setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (isSelected) R.color.on_primary else R.color.on_surface
                    )
                )
                slotText.setBackgroundResource(R.drawable.bg_slot_selector)
                
                root.setOnClickListener {
                    val previous = selectedPosition
                    selectedPosition = this@SlotViewHolder.adapterPosition
                    notifyItemChanged(previous)
                    notifyItemChanged(selectedPosition)
                    onSlotSelected(item.minutes)
                }
            }
        }
    }
}
