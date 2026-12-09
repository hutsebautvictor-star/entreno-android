package com.example.entreno.data

import android.content.SharedPreferences
import java.security.MessageDigest

class UserRepository(
    private val userDao: UserDao,
    private val session: SharedPreferences,
) {

    /** Devuelve el usuario creado, o null si el email ya existe. */
    suspend fun register(name: String, email: String, password: String): User? {
        val cleanEmail = email.trim().lowercase()
        if (userDao.findByEmail(cleanEmail) != null) return null
        val user = User(name = name.trim(), email = cleanEmail, passwordHash = hash(password))
        val id = userDao.insert(user).toInt()
        saveSession(id)
        return user.copy(id = id)
    }

    /** Devuelve el usuario si email y contraseña son correctos, o null si no. */
    suspend fun login(email: String, password: String): User? {
        val user = userDao.findByEmail(email.trim().lowercase()) ?: return null
        if (user.passwordHash != hash(password)) return null
        saveSession(user.id)
        return user
    }

    /** Devuelve el usuario con la sesión abierta, o null si no hay nadie logueado. */
    suspend fun loggedUser(): User? {
        val id = session.getInt(KEY_USER_ID, NO_USER)
        return if (id == NO_USER) null else userDao.findById(id)
    }

    suspend fun updateName(id: Int, name: String) {
        userDao.updateName(id, name.trim())
    }

    fun logout() {
        session.edit().remove(KEY_USER_ID).apply()
    }

    private fun saveSession(id: Int) {
        session.edit().putInt(KEY_USER_ID, id).apply()
    }

    private fun hash(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray())
            .joinToString("") { "%02x".format(it) }

    private companion object {
        const val KEY_USER_ID = "user_id"
        const val NO_USER = -1
    }
}