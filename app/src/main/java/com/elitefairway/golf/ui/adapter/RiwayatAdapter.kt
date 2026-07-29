package com.elitefairway.golf.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.elitefairway.golf.R
import com.elitefairway.golf.data.local.entity.Booking
import com.elitefairway.golf.data.model.BookingStatus
import com.elitefairway.golf.databinding.ItemRiwayatBinding
import com.elitefairway.golf.util.Formatters

class RiwayatAdapter(
    private val onPrimaryAction: (Booking) -> Unit,
    private val onLongPress: (Booking) -> Unit
) : ListAdapter<Booking, RiwayatAdapter.BookingViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val binding = ItemRiwayatBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BookingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BookingViewHolder(
        private val binding: ItemRiwayatBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(booking: Booking) = with(binding) {
            val context = root.context
            val status = BookingStatus.fromName(booking.status)

            historyCourseName.text = booking.courseName
            historyBay.text = booking.bayLabel
            historyDate.text = Formatters.dayDateLabel(booking.dateMillis)
            historyTime.text = Formatters.timeRangeLabel(booking.startMinutes, booking.durationHours)
            historyPrice.text = Formatters.rupiah(booking.totalPrice)

            historyStatus.text = context.getString(status.labelRes)
            historyStatus.backgroundTintList =
                ContextCompat.getColorStateList(context, status.colorRes)
            historyStatus.setTextColor(ContextCompat.getColor(context, R.color.white))

            val actionLabel = when (status) {
                BookingStatus.COMPLETED -> R.string.book_again
                else -> R.string.view_details
            }
            historyAction.setText(actionLabel)
            historyAction.setOnClickListener { onPrimaryAction(booking) }
            root.setOnLongClickListener {
                onLongPress(booking)
                true
            }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Booking>() {
            override fun areItemsTheSame(oldItem: Booking, newItem: Booking) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Booking, newItem: Booking) =
                oldItem == newItem
        }
    }
}
