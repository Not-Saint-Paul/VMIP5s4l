package application.port

import domain.model.User

fun interface UserRepository {
    /** Ищет пользователя по точному совпадению логина. */
    fun findByLogin(login: String): User?
}
