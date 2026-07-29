package com.elitefairway.golf.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.elitefairway.golf.data.local.entity.Booking
import com.elitefairway.golf.data.repository.AuthRepository
import com.elitefairway.golf.data.repository.BookingRepository
import com.elitefairway.golf.data.repository.GolfCourseRepository
import com.elitefairway.golf.util.SessionManager
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class DashboardStats(
    val courseCount: Int,
    val bookingCount: Int,
    val totalSpent: Long
)

class DashboardViewModel(
    private val authRepository: AuthRepository,
    courseRepository: GolfCourseRepository,
    bookingRepository: BookingRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val userId = sessionManager.userId

    private val _userName = MutableLiveData<String>()
    val userName: LiveData<String> = _userName

    val isAdmin: Boolean = sessionManager.isAdmin

    val stats: LiveData<DashboardStats> = combine(
        courseRepository.observeCourseCount(),
        if (sessionManager.isAdmin) bookingRepository.observeAllBookings().map { it.size }
        else bookingRepository.observeBookingCount(userId),
        if (sessionManager.isAdmin) bookingRepository.observeAllTotalSpent()
        else bookingRepository.observeTotalSpent(userId)
    ) { courses, bookings, spent ->
        DashboardStats(courses, bookings, spent)
    }.asLiveData(viewModelScope.coroutineContext)

    val nextBooking: LiveData<Booking?> =
        if (sessionManager.isAdmin) {
            bookingRepository.observeAllBookings().map { list -> list.firstOrNull { it.status == "CONFIRMED" } }
        } else {
            bookingRepository.observeNextUpcoming(userId, todayStartMillis())
        }.asLiveData(viewModelScope.coroutineContext)

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            _userName.value = authRepository.currentUser()?.fullName.orEmpty()
        }
    }

    private fun todayStartMillis(): Long {
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
