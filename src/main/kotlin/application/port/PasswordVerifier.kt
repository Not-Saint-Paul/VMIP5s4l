package application.port

import domain.model.User

fun interface PasswordVerifier {
    fun verify(password: String, user: User): Boolean
}
