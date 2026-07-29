package com.elitefairway.golf.ui.lapangan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.elitefairway.golf.data.local.entity.GolfCourse
import com.elitefairway.golf.data.repository.GolfCourseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest

enum class CourseSort { RATING, PRICE_LOW, PRICE_HIGH }

enum class AvailabilityFilter { ALL, AVAILABLE, FULL }

@OptIn(ExperimentalCoroutinesApi::class)
class LapanganViewModel(repository: GolfCourseRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    private val sort = MutableStateFlow(CourseSort.RATING)
    private val availability = MutableStateFlow(AvailabilityFilter.ALL)

    val courses = combine(
        query.flatMapLatest { repository.searchCourses(it) },
        sort,
        availability
    ) { list, sortMode, availabilityMode ->
        list
            .filter { course ->
                when (availabilityMode) {
                    AvailabilityFilter.ALL -> true
                    AvailabilityFilter.AVAILABLE -> course.isAvailable
                    AvailabilityFilter.FULL -> !course.isAvailable
                }
            }
            .sortedWith(sortComparator(sortMode))
    }.asLiveData(viewModelScope.coroutineContext)

    fun setQuery(value: String) {
        query.value = value
    }

    fun applyFilters(sortMode: CourseSort, availabilityMode: AvailabilityFilter) {
        sort.value = sortMode
        availability.value = availabilityMode
    }

    val currentSort: CourseSort get() = sort.value
    val currentAvailability: AvailabilityFilter get() = availability.value

    private fun sortComparator(mode: CourseSort): Comparator<GolfCourse> = when (mode) {
        CourseSort.RATING -> compareByDescending { it.rating }
        CourseSort.PRICE_LOW -> compareBy { it.pricePerHour }
        CourseSort.PRICE_HIGH -> compareByDescending { it.pricePerHour }
    }
}
