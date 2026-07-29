package com.elitefairway.golf.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.elitefairway.golf.ui.auth.AuthViewModel
import com.elitefairway.golf.ui.booking.BookingViewModel
import com.elitefairway.golf.ui.dashboard.DashboardViewModel
import com.elitefairway.golf.ui.detail.DetailViewModel
import com.elitefairway.golf.ui.lapangan.LapanganViewModel
import com.elitefairway.golf.ui.profile.ProfileViewModel
import com.elitefairway.golf.ui.riwayat.RiwayatViewModel

class ViewModelFactory(private val locator: ServiceLocator) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) ->
            AuthViewModel(locator.authRepository) as T

        modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
            DashboardViewModel(
                locator.authRepository,
                locator.courseRepository,
                locator.bookingRepository,
                locator.sessionManager
            ) as T

        modelClass.isAssignableFrom(LapanganViewModel::class.java) ->
            LapanganViewModel(locator.courseRepository) as T

        modelClass.isAssignableFrom(DetailViewModel::class.java) ->
            DetailViewModel(locator.courseRepository) as T

        modelClass.isAssignableFrom(BookingViewModel::class.java) ->
            BookingViewModel(
                locator.courseRepository,
                locator.bookingRepository,
                locator.sessionManager
            ) as T

        modelClass.isAssignableFrom(RiwayatViewModel::class.java) ->
            RiwayatViewModel(locator.bookingRepository, locator.sessionManager) as T

        modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
            ProfileViewModel(locator.authRepository) as T

        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
