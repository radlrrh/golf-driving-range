package com.elitefairway.golf.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.elitefairway.golf.data.local.entity.GolfCourse
import com.elitefairway.golf.data.repository.GolfCourseRepository

class DetailViewModel(private val repository: GolfCourseRepository) : ViewModel() {

    fun course(courseId: Long): LiveData<GolfCourse?> =
        repository.observeCourse(courseId).asLiveData(viewModelScope.coroutineContext)
}
