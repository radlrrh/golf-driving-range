package com.elitefairway.golf.data.repository

import com.elitefairway.golf.data.local.dao.GolfCourseDao
import com.elitefairway.golf.data.local.entity.GolfCourse
import kotlinx.coroutines.flow.Flow

class GolfCourseRepository(private val courseDao: GolfCourseDao) {

    fun observeCourses(): Flow<List<GolfCourse>> = courseDao.observeAll()

    fun searchCourses(query: String): Flow<List<GolfCourse>> =
        if (query.isBlank()) courseDao.observeAll() else courseDao.search(query.trim())

    fun observeCourse(id: Long): Flow<GolfCourse?> = courseDao.observeById(id)

    suspend fun getCourse(id: Long): GolfCourse? = courseDao.findById(id)

    fun observeCourseCount(): Flow<Int> = courseDao.observeCount()
}
