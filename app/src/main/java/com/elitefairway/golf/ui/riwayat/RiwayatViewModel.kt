package com.elitefairway.golf.ui.riwayat

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.elitefairway.golf.data.local.entity.Booking
import com.elitefairway.golf.data.model.BookingStatus
import com.elitefairway.golf.data.repository.BookingRepository
import com.elitefairway.golf.util.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RiwayatViewModel(
    private val bookingRepository: BookingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val statusFilter = MutableStateFlow<BookingStatus?>(null)

    val bookings: LiveData<List<Booking>> = statusFilter.flatMapLatest { status ->
        if (status == null) {
            bookingRepository.observeUserBookings(sessionManager.userId)
        } else {
            bookingRepository.observeUserBookingsByStatus(sessionManager.userId, status)
        }
    }.asLiveData(viewModelScope.coroutineContext)

    fun setStatusFilter(status: BookingStatus?) {
        statusFilter.value = status
    }

    fun cancelBooking(booking: Booking) {
        viewModelScope.launch {
            bookingRepository.cancelBooking(booking)
        }
    }
}
