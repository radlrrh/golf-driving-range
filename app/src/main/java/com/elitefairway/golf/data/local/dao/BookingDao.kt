package com.elitefairway.golf.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.elitefairway.golf.data.local.entity.Booking
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {

    @Insert
    suspend fun insert(booking: Booking): Long

    @Query(
        """
        SELECT COUNT(*) FROM bookings
        WHERE course_id = :courseId AND date_millis = :dateMillis AND status != 'CANCELLED'
        AND start_minutes < :endMinutes AND (start_minutes + duration_hours * 60) > :startMinutes
        """
    )
    suspend fun countOverlapping(
        courseId: Long,
        dateMillis: Long,
        startMinutes: Int,
        endMinutes: Int
    ): Int


    @Transaction
    suspend fun insertIfAvailable(booking: Booking): Long {
        val endMinutes = booking.startMinutes + booking.durationHours * 60
        val overlapping = countOverlapping(
            booking.courseId,
            booking.dateMillis,
            booking.startMinutes,
            endMinutes
        )
        if (overlapping > 0) return -1L
        return insert(booking)
    }

    @Update
    suspend fun update(booking: Booking)

    @Delete
    suspend fun delete(booking: Booking)

    @Query("SELECT * FROM bookings WHERE user_id = :userId ORDER BY date_millis DESC, start_minutes DESC")
    fun observeByUser(userId: Long): Flow<List<Booking>>

    @Query(
        """
        SELECT * FROM bookings
        WHERE user_id = :userId AND status = :status
        ORDER BY date_millis DESC, start_minutes DESC
        """
    )
    fun observeByUserAndStatus(userId: Long, status: String): Flow<List<Booking>>

    @Query(
        """
        SELECT * FROM bookings
        WHERE user_id = :userId AND status = :status AND date_millis >= :fromMillis
        ORDER BY date_millis ASC, start_minutes ASC LIMIT 1
        """
    )
    fun observeNextUpcoming(userId: Long, status: String, fromMillis: Long): Flow<Booking?>

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): Booking?

    @Query("SELECT COUNT(*) FROM bookings WHERE user_id = :userId")
    fun observeCount(userId: Long): Flow<Int>

    @Query("SELECT IFNULL(SUM(total_price), 0) FROM bookings WHERE user_id = :userId AND status != 'CANCELLED'")
    fun observeTotalSpent(userId: Long): Flow<Long>

    @Query(
        """
        SELECT * FROM bookings
        WHERE course_id = :courseId AND date_millis = :dateMillis AND status != 'CANCELLED'
        """
    )
    fun observeByCourseAndDate(courseId: Long, dateMillis: Long): Flow<List<Booking>>

    @Query("SELECT IFNULL(SUM(total_price), 0) FROM bookings WHERE status != 'CANCELLED'")
    fun observeAllTotalSpent(): Flow<Long>

    @Query("SELECT * FROM bookings ORDER BY date_millis DESC, start_minutes DESC")
    fun observeAllBookings(): Flow<List<Booking>>

    @Query("UPDATE bookings SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}
