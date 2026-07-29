package com.elitefairway.golf.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.elitefairway.golf.data.local.entity.GolfCourse
import kotlinx.coroutines.flow.Flow

@Dao
interface GolfCourseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(courses: List<GolfCourse>)

    @Query("SELECT * FROM courses ORDER BY rating DESC")
    fun observeAll(): Flow<List<GolfCourse>>

    @Query(
        """
        SELECT * FROM courses
        WHERE name LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%'
        ORDER BY rating DESC
        """
    )
    fun search(query: String): Flow<List<GolfCourse>>

    @Query("SELECT * FROM courses WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): GolfCourse?

    @Query("SELECT * FROM courses WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<GolfCourse?>

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM courses")
    fun observeCount(): Flow<Int>
}
