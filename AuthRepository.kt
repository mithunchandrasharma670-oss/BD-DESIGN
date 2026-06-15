package com.example.data.repository

import com.example.data.database.SessionEntity
import com.example.data.database.UserDao
import com.example.data.database.UserEntity
import com.example.data.database.SessionDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

class AuthRepository(
    private val userDao: UserDao,
    private val sessionDao: SessionDao
) {
    // Current logged-in user email flow
    val activeSessionFlow: Flow<SessionEntity?> = sessionDao.getActiveSessionFlow()

    suspend fun getActiveUser(): UserEntity? {
        val session = sessionDao.getActiveSession() ?: return null
        return userDao.getUserByEmail(session.userEmail)
    }

    // Helper to search profile details directly
    suspend fun getUserProfile(email: String): UserEntity? {
        return userDao.getUserByEmail(email)
    }

    suspend fun registerUser(
        email: String,
        passwordRaw: String,
        fullName: String,
        isGoogleUser: Boolean = false
    ): Result<UserEntity> {
        val cleanedEmail = email.trim().lowercase()
        if (cleanedEmail.isEmpty()) {
            return Result.failure(Exception("Email cannot be empty."))
        }
        if (!isGoogleUser && passwordRaw.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters."))
        }
        if (fullName.trim().isEmpty()) {
            return Result.failure(Exception("Name cannot be empty."))
        }

        val existing = userDao.getUserByEmail(cleanedEmail)
        if (existing != null) {
            return Result.failure(Exception("An account with this email already exists."))
        }

        val passwordHash = if (isGoogleUser) "" else hashPassword(passwordRaw)
        val user = UserEntity(
            email = cleanedEmail,
            fullName = fullName.trim(),
            passwordHash = passwordHash,
            isGoogleUser = isGoogleUser,
            avatarUrl = if (isGoogleUser) "https://lh3.googleusercontent.com/a/default-user" else ""
        )

        userDao.insertUser(user)
        return Result.success(user)
    }

    suspend fun loginWithEmail(email: String, passwordRaw: String): Result<UserEntity> {
        val cleanedEmail = email.trim().lowercase()
        val user = userDao.getUserByEmail(cleanedEmail)
            ?: return Result.failure(Exception("Email not found. Create an account first."))

        if (user.isGoogleUser) {
            return Result.failure(Exception("This email was registered using Google Sign-In. Please use Google Login instead."))
        }

        val passwordHash = hashPassword(passwordRaw)
        if (user.passwordHash != passwordHash) {
            return Result.failure(Exception("Incorrect password. Please try again."))
        }

        // Establish session
        sessionDao.createSession(SessionEntity(userEmail = user.email))
        
        // Update last login
        userDao.updateUser(user.copy(lastLoginAt = System.currentTimeMillis()))

        return Result.success(user)
    }

    suspend fun loginWithGoogle(email: String, name: String): Result<UserEntity> {
        val cleanedEmail = email.trim().lowercase()
        var user = userDao.getUserByEmail(cleanedEmail)
        
        if (user == null) {
            // Register as google user instantly
            val result = registerUser(
                email = cleanedEmail,
                passwordRaw = "",
                fullName = name,
                isGoogleUser = true
            )
            if (result.isFailure) {
                return result
            }
            user = result.getOrNull()
        } else if (!user.isGoogleUser) {
            return Result.failure(Exception("This email was registered with an email & password. Please log in using your password."))
        }

        if (user != null) {
            // Establish session
            sessionDao.createSession(SessionEntity(userEmail = user.email))
            // Update last login
            userDao.updateUser(user.copy(lastLoginAt = System.currentTimeMillis()))
            return Result.success(user)
        }
        
        return Result.failure(Exception("Failed to complete Google Sign-In."))
    }

    suspend fun resetPassword(email: String, newPasswordRaw: String): Result<Boolean> {
        val cleanedEmail = email.trim().lowercase()
        val user = userDao.getUserByEmail(cleanedEmail)
            ?: return Result.failure(Exception("Email not found. Create an account first."))

        if (user.isGoogleUser) {
            return Result.failure(Exception("This email uses Google Sign-In. Password reset is not permitted."))
        }

        if (newPasswordRaw.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters."))
        }

        val updatedUser = user.copy(passwordHash = hashPassword(newPasswordRaw))
        userDao.updateUser(updatedUser)
        return Result.success(true)
    }

    suspend fun logout() {
        sessionDao.deleteSession()
    }

    suspend fun updateUserProfile(user: UserEntity) {
        userDao.updateUser(user)
    }

    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}
