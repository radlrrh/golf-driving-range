package com.elitefairway.golf.ui.common

data class DateItem(
    val dateMillis: Long,
    val weekday: String,
    val dayNumber: String
)
data class BaySlot(
    val time: String,
    val bayName: String,
    val tag: String,
    val isBooked: Boolean
)

data class TimeSlotItem(
    val minutes: Int,
    val isBooked: Boolean
)
