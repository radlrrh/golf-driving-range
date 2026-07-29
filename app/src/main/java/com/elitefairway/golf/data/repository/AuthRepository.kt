package com.elitefairway.golf.data.repository

import com.elitefairway.golf.data.local.dao.UserDao
import com.elitefairway.golf.data.local.entity.User
import com.elitefairway.golf.util.PasswordHasher
import com.elitefairway.golf.util.Resource
import com.elitefairway.golf.util.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {

    suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): Resource<User> = withContext(Dispatchers.IO) {
        val normalizedEmail = email.trim().lowercase()
        if (userDao.countByEmail(normalizedEmail) > 0) {
            return@withContext Resource.Error(ERROR_EMAIL_TAKEN)
        }
        val role = if (normalizedEmail == "admin@elitefairway.com") "ADMIN" else "CUSTOMER"
        val user = User(
            fullName = fullName.trim(),
            email = normalizedEmail,
            passwordHash = PasswordHasher.hash(password),
            role = role
        )
        val id = userDao.insert(user)
        sessionManager.createSession(id, role)
        Resource.Success(user.copy(id = id))
    }

    suspend fun login(email: String, password: String): Resource<User> =
        withContext(Dispatchers.IO) {
            val user = userDao.findByEmail(email.trim().lowercase())
                ?: return@withContext Resource.Error(ERROR_INVALID_CREDENTIALS)
            if (!PasswordHasher.verify(password, user.passwordHash)) {
                return@withContext Resource.Error(ERROR_INVALID_CREDENTIALS)
            }
            sessionManager.createSession(user.id, user.role)
            Resource.Success(user)
        }

    suspend fun currentUser(): User? = withContext(Dispatchers.IO) {
        if (!sessionManager.isLoggedIn) null else userDao.findById(sessionManager.userId)
    }

    suspend fun updateUser(user: User): Resource<User> = withContext(Dispatchers.IO) {
        val normalizedEmail = user.email.trim().lowercase()
        val existing = userDao.findByEmail(normalizedEmail)
        if (existing != null && existing.id != user.id) {
            return@withContext Resource.Error(ERROR_EMAIL_TAKEN)
        }
        val normalized = user.copy(fullName = user.fullName.trim(), email = normalizedEmail)
        userDao.update(normalized)
        Resource.Success(normalized)
    }

    fun logout() = sessionManager.clear()

    val isLoggedIn: Boolean get() = sessionManager.isLoggedIn

    private companion object {
        const val ERROR_EMAIL_TAKEN = "EMAIL_TAKEN"
        const val ERROR_INVALID_CREDENTIALS = "INVALID_CREDENTIALS"
    }
}
