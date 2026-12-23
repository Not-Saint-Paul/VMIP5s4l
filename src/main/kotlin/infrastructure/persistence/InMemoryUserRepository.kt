package infrastructure.persistence

import application.port.UserRepository
import domain.model.User

class InMemoryUserRepository(users: List<User>) : UserRepository {
    private val byLogin = users.associateBy(User::login)

    override fun findByLogin(login: String): User? = byLogin[login]
}
