package com.elitefairway.golf.data.model

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.elitefairway.golf.R


enum class BookingStatus(
    @StringRes val labelRes: Int,
    @ColorRes val colorRes: Int
) {
    CONFIRMED(R.string.tab_confirmed, R.color.status_confirmed),
    PENDING(R.string.tab_pending, R.color.status_pending),
    COMPLETED(R.string.tab_completed, R.color.status_completed),
    CANCELLED(R.string.status_cancelled_label, R.color.status_cancelled);

    companion object {
        fun fromName(value: String): BookingStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
    }
}
