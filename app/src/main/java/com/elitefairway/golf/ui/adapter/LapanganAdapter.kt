package com.elitefairway.golf.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.elitefairway.golf.R
import com.elitefairway.golf.data.local.entity.GolfCourse
import com.elitefairway.golf.databinding.ItemLapanganBinding
import com.elitefairway.golf.util.Formatters
import com.elitefairway.golf.util.loadCourseImage

class LapanganAdapter(
    private val onDetailClick: (GolfCourse) -> Unit
) : ListAdapter<GolfCourse, LapanganAdapter.CourseViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val binding = ItemLapanganBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CourseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CourseViewHolder(
        private val binding: ItemLapanganBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(course: GolfCourse) = with(binding) {
            val context = root.context
            courseName.text = course.name
            courseRating.text = String.format(java.util.Locale.getDefault(), "%.1f", course.rating)
            courseLocation.text = course.location
            coursePrice.text = context.getString(
                R.string.per_hour_idr,
                Formatters.groupedNumber(course.pricePerHour)
            )
            courseImage.loadCourseImage(course.imageUrl)

            if (course.isAvailable) {
                statusChip.text = context.getString(R.string.available)
                statusChip.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    R.drawable.ic_check_circle, 0, 0, 0
                )
                statusChip.backgroundTintList =
                    ContextCompat.getColorStateList(context, R.color.secondary_container)
                statusChip.setTextColor(ContextCompat.getColor(context, R.color.on_secondary_container))
            } else {
                statusChip.text = context.getString(R.string.full)
                statusChip.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    R.drawable.ic_schedule, 0, 0, 0
                )
                statusChip.backgroundTintList =
                    ContextCompat.getColorStateList(context, R.color.error_container)
                statusChip.setTextColor(ContextCompat.getColor(context, R.color.on_error_container))
            }

            detailButton.setOnClickListener { onDetailClick(course) }
            root.setOnClickListener { onDetailClick(course) }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<GolfCourse>() {
            override fun areItemsTheSame(oldItem: GolfCourse, newItem: GolfCourse) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: GolfCourse, newItem: GolfCourse) =
                oldItem == newItem
        }
    }
}
