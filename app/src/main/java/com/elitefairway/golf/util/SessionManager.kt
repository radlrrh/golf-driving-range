package com.elitefairway.golf.util

import android.content.Context
import androidx.core.content.edit

class SessionManager(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var userId: Long
        get() = prefs.getLong(KEY_USER_ID, NO_USER)
        private set(value) = prefs.edit { putLong(KEY_USER_ID, value) }

    var role: String
        get() = prefs.getString(KEY_ROLE, ROLE_CUSTOMER) ?: ROLE_CUSTOMER
        private set(value) = prefs.edit { putString(KEY_ROLE, value) }

    val isLoggedIn: Boolean
        get() = userId != NO_USER

    val isAdmin: Boolean
        get() = role == ROLE_ADMIN

    fun createSession(userId: Long, role: String) {
        this.userId = userId
        this.role = role
    }

    fun clear() {
        prefs.edit { clear() }
    }

    private companion object {
        const val PREFS = "golf_session"
        const val KEY_USER_ID = "user_id"
        const val KEY_ROLE = "user_role"
        const val ROLE_CUSTOMER = "CUSTOMER"
        const val ROLE_ADMIN = "ADMIN"
        const val NO_USER = -1L
    }
}
