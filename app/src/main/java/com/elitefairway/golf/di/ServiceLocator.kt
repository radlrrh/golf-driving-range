package com.elitefairway.golf.di

import android.content.Context
import com.elitefairway.golf.data.local.AppDatabase
import com.elitefairway.golf.data.repository.AuthRepository
import com.elitefairway.golf.data.repository.BookingRepository
import com.elitefairway.golf.data.repository.GolfCourseRepository
import com.elitefairway.golf.util.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob


class ServiceLocator(context: Context) {

    private val appContext = context.applicationContext

    val applicationScope = CoroutineScope(SupervisorJob())

    private val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext, applicationScope)
    }

    val sessionManager: SessionManager by lazy { SessionManager(appContext) }

    val authRepository: AuthRepository by lazy {
        AuthRepository(database.userDao(), sessionManager)
    }

    val courseRepository: GolfCourseRepository by lazy {
        GolfCourseRepository(database.courseDao())
    }

    val bookingRepository: BookingRepository by lazy {
        BookingRepository(database.bookingDao())
    }
}
