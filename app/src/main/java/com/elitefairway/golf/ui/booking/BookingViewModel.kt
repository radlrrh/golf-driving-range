package com.elitefairway.golf.ui.booking

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elitefairway.golf.data.local.entity.Booking
import com.elitefairway.golf.data.local.entity.GolfCourse
import com.elitefairway.golf.data.model.BookingStatus
import com.elitefairway.golf.data.repository.BookingRepository
import com.elitefairway.golf.data.repository.GolfCourseRepository
import com.elitefairway.golf.util.Resource
import com.elitefairway.golf.util.SessionManager
import kotlinx.coroutines.launch
import java.util.Calendar

import androidx.lifecycle.asLiveData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import com.elitefairway.golf.ui.common.TimeSlotItem
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalCoroutinesApi::class)
class BookingViewModel(
    private val courseRepository: GolfCourseRepository,
    private val bookingRepository: BookingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _course = MutableLiveData<GolfCourse?>()
    val course: LiveData<GolfCourse?> = _course

    private val selectedDateFlow = MutableStateFlow(todayMillis())
    val selectedDate: LiveData<Long> = selectedDateFlow.asLiveData()

    private val durationHoursFlow = MutableStateFlow(1)
    val durationHours: LiveData<Int> = durationHoursFlow.asLiveData()

    private val _startMinutes = MutableLiveData<Int?>(null)
    val startMinutes: LiveData<Int?> = _startMinutes

    private val _total = MutableLiveData(0)
    val total: LiveData<Int> = _total

    private val _bookingResult = MutableLiveData<Resource<Long>>()
    val bookingResult: LiveData<Resource<Long>> = _bookingResult

    private val baseTimeSlots = (8..18).map { it * 60 }

    private val courseIdFlow = MutableStateFlow<Long?>(null)

    val timeSlots: LiveData<List<TimeSlotItem>> = combine(
        courseIdFlow,
        selectedDateFlow,
        durationHoursFlow
    ) { courseId, dateMillis, duration ->
        Triple(courseId, dateMillis, duration)
    }.flatMapLatest { (courseId, date, duration) ->
        if (courseId == null) {
            flowOf(baseTimeSlots.map { TimeSlotItem(it, false) })
        } else {
            bookingRepository.observeBookingsForCourseDate(courseId, date)
                .map { bookings ->
                    baseTimeSlots.map { candidateStart ->
                        val candidateEnd = candidateStart + duration * 60
                        val isOverlapping = bookings.any { b ->
                            val bStart = b.startMinutes
                            val bEnd = bStart + b.durationHours * 60
                            // Check for overlap: candidate starts before booking ends AND candidate ends after booking starts
                            candidateStart < bEnd && candidateEnd > bStart
                        }
                        TimeSlotItem(candidateStart, isOverlapping)
                    }
                }
        }
    }.asLiveData()

    fun loadCourse(courseId: Long) {
        viewModelScope.launch {
            val course = courseRepository.getCourse(courseId)
            _course.value = course
            recalculateTotal()
        }
        courseIdFlow.value = courseId
    }

    fun selectDate(dateMillis: Long) {
        selectedDateFlow.value = dateMillis
    }

    fun selectDuration(hours: Int) {
        durationHoursFlow.value = hours
        recalculateTotal()
    }

    fun selectStart(minutes: Int) {
        _startMinutes.value = if (minutes == -1) null else minutes
    }

    private fun recalculateTotal() {
        val price = _course.value?.pricePerHour ?: 0
        _total.value = price * durationHoursFlow.value
    }

    fun confirmBooking() {
        val course = _course.value ?: return
        val start = _startMinutes.value
        if (start == null) {
            _bookingResult.value = Resource.Error(ERROR_NO_TIME)
            return
        }
        val hours = durationHoursFlow.value
        val booking = Booking(
            userId = sessionManager.userId,
            courseId = course.id,
            courseName = course.name,
            bayLabel = "Bay ${(course.id % 12 + 1)} - Premium",
            dateMillis = selectedDateFlow.value,
            startMinutes = start,
            durationHours = hours,
            pricePerHour = course.pricePerHour,
            totalPrice = course.pricePerHour * hours,
            status = BookingStatus.CONFIRMED.name
        )
        _bookingResult.value = Resource.Loading
        viewModelScope.launch {
            val id = bookingRepository.createBooking(booking)
            _bookingResult.value = if (id == -1L) {
                Resource.Error(ERROR_SLOT_TAKEN)
            } else {
                Resource.Success(id)
            }
        }
    }

    private fun todayMillis(): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    companion object {
        const val ERROR_NO_TIME = "NO_TIME"
        const val ERROR_SLOT_TAKEN = "SLOT_TAKEN"
    }
}
