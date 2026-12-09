package com.example.entreno.data

import java.security.MessageDigest

class UserRepository(private val userDao: UserDao) {

    /** Devuelve el usuario creado, o null si el email ya existe. */
    suspend fun register(name: String, email: String, password: String): User? {
        val cleanEmail = email.trim().lowercase()
        if (userDao.findByEmail(cleanEmail) != null) return null
        val user = User(name = name.trim(), email = cleanEmail, passwordHash = hash(password))
        val id = userDao.insert(user)
        return user.copy(id = id.toInt())
    }

    /** Devuelve el usuario si email y contraseña son correctos, o null si no. */
    suspend fun login(email: String, password: String): User? {
        val user = userDao.findByEmail(email.trim().lowercase()) ?: return null
        return if (user.passwordHash == hash(password)) user else null
    }

    suspend fun getUser(id: Int): User? = userDao.findById(id)

    private fun hash(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray())
            .joinToString("") { "%02x".format(it) }
}