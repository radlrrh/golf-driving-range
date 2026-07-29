package com.elitefairway.golf.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.elitefairway.golf.R
import com.elitefairway.golf.databinding.ItemAvailableBayBinding
import com.elitefairway.golf.ui.common.BaySlot

class AvailableBayAdapter(
    private val slots: List<BaySlot>
) : RecyclerView.Adapter<AvailableBayAdapter.BayViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BayViewHolder {
        val binding = ItemAvailableBayBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BayViewHolder(binding)
    }

    override fun getItemCount(): Int = slots.size

    override fun onBindViewHolder(holder: BayViewHolder, position: Int) {
        holder.bind(slots[position])
    }

    class BayViewHolder(
        private val binding: ItemAvailableBayBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(slot: BaySlot) = with(binding) {
            val context = root.context
            bayTime.text = slot.time
            bayNumber.text = slot.bayName
            bayStatus.text = slot.tag
            if (slot.isBooked) {
                bayStatus.backgroundTintList =
                    ContextCompat.getColorStateList(context, R.color.surface_container_high)
                bayStatus.setTextColor(ContextCompat.getColor(context, R.color.on_surface_variant))
                root.alpha = 0.6f
            } else {
                bayStatus.backgroundTintList =
                    ContextCompat.getColorStateList(context, R.color.secondary_container)
                bayStatus.setTextColor(ContextCompat.getColor(context, R.color.on_secondary_container))
                root.alpha = 1f
            }
        }
    }
}
