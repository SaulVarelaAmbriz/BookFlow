package com.saul.bookflow.data.repository

import com.saul.bookflow.data.local.dao.UserDao
import com.saul.bookflow.data.local.entity.UserEntity
import com.saul.bookflow.data.local.session.SessionManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {

    suspend fun registerUser(
        username: String,
        email: String,
        password: String
    ): Result<String> {

        val existingUser = userDao.getUserByEmail(email)

        if (existingUser != null) {
            return Result.failure(
                Exception("El correo ya está registrado")
            )
        }

        val user = UserEntity(
            username = username,
            email = email,
            password = password
        )

        userDao.insertUser(user)

        return Result.success("Usuario registrado")
    }

    suspend fun login(
        email: String,
        password: String
    ): Result<UserEntity> {

        val user = userDao.login(email, password)

        return if (user != null) {

            sessionManager.saveUserSession(
                user.userId,
                user.username,
                user.email
            )

            Result.success(user)

        } else {

            Result.failure(
                Exception("Correo o contraseña incorrectos")
            )
        }
    }

    fun logout() {
        sessionManager.logout()
    }

    fun getCurrentUserId(): Int {
        return sessionManager.getUserId()
    }

    fun getCurrentUsername(): String {
        return sessionManager.getUsername()
    }

    fun isLoggedIn(): Boolean {
        return sessionManager.isLoggedIn()
    }
}