package com.elitefairway.golf.di

import android.content.Context
import androidx.fragment.app.Fragment
import com.elitefairway.golf.GolfApplication

val Context.locator: ServiceLocator
    get() = (applicationContext as GolfApplication).locator

fun Context.viewModelFactory(): ViewModelFactory = ViewModelFactory(locator)

fun Fragment.viewModelFactory(): ViewModelFactory = ViewModelFactory(requireContext().locator)
