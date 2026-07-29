package com.elitefairway.golf.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.elitefairway.golf.data.model.CourseFacility
import com.elitefairway.golf.databinding.ItemFacilityBinding

class FacilityAdapter(
    private val facilities: List<CourseFacility>
) : RecyclerView.Adapter<FacilityAdapter.FacilityViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FacilityViewHolder {
        val binding = ItemFacilityBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FacilityViewHolder(binding)
    }

    override fun getItemCount(): Int = facilities.size

    override fun onBindViewHolder(holder: FacilityViewHolder, position: Int) {
        holder.bind(facilities[position])
    }

    class FacilityViewHolder(
        private val binding: ItemFacilityBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(facility: CourseFacility) = with(binding) {
            facilityIcon.setImageResource(facility.iconRes)
            facilityLabel.text = facility.label
        }
    }
}
