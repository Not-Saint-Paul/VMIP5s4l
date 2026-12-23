package application.port

import domain.model.User

fun interface PasswordHasher {
    fun createUser(login: String, password: String): User
}
