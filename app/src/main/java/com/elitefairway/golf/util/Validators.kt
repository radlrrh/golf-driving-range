package com.elitefairway.golf.util

import android.util.Patterns

/** Pure validation helpers shared across the auth flows. */
object Validators {

    fun isValidEmail(email: String): Boolean =
        email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()

    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD

    const val MIN_PASSWORD = 6
}
