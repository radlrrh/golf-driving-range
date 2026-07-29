package com.elitefairway.golf.data.repository

import com.elitefairway.golf.data.local.dao.BookingDao
import com.elitefairway.golf.data.local.entity.Booking
import com.elitefairway.golf.data.model.BookingStatus
import kotlinx.coroutines.flow.Flow

class BookingRepository(private val bookingDao: BookingDao) {

    suspend fun createBooking(booking: Booking): Long = bookingDao.insertIfAvailable(booking)

    fun observeUserBookings(userId: Long): Flow<List<Booking>> =
        bookingDao.observeByUser(userId)

    fun observeUserBookingsByStatus(userId: Long, status: BookingStatus): Flow<List<Booking>> =
        bookingDao.observeByUserAndStatus(userId, status.name)

    fun observeNextUpcoming(userId: Long, fromMillis: Long): Flow<Booking?> =
        bookingDao.observeNextUpcoming(userId, BookingStatus.CONFIRMED.name, fromMillis)

    fun observeBookingCount(userId: Long): Flow<Int> = bookingDao.observeCount(userId)

    fun observeTotalSpent(userId: Long): Flow<Long> = bookingDao.observeTotalSpent(userId)

    suspend fun cancelBooking(booking: Booking) =
        bookingDao.update(booking.copy(status = BookingStatus.CANCELLED.name))

    suspend fun updateBookingStatus(id: Long, status: String) =
        bookingDao.updateStatus(id, status)

    fun observeBookingsForCourseDate(courseId: Long, dateMillis: Long): Flow<List<Booking>> =
        bookingDao.observeByCourseAndDate(courseId, dateMillis)

    fun observeAllTotalSpent(): Flow<Long> =
        bookingDao.observeAllTotalSpent()

    fun observeAllBookings(): Flow<List<Booking>> =
        bookingDao.observeAllBookings()
}
