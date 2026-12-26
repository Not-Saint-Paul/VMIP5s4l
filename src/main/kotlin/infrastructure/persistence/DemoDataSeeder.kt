package infrastructure.persistence

import application.port.PasswordHasher
import domain.model.Action.EXECUTE
import domain.model.Action.READ
import domain.model.Action.WRITE
import domain.model.Permission
import domain.model.Resource
import domain.model.ResourcePath
import domain.model.User

class DemoDataSeeder(private val passwords: PasswordHasher) {
    // Публичные учётные записи для локальной демонстрации CLI.
    fun users(): List<User> = listOf(
        passwords.createUser("alice", "qwerty"),
        passwords.createUser("bob", "12345"),
        passwords.createUser("carol", "secret")
    )

    fun resources(): Map<ResourcePath, Resource> = mapOf(
        path("A") to Resource(100, mapOf("alice" to Permission(READ, WRITE), "bob" to Permission(READ))),
        path("A.B") to Resource(50, mapOf("alice" to Permission(EXECUTE))),
        path("A.B.C") to Resource(10),
        path("D") to Resource(200, mapOf("carol" to Permission(READ, WRITE, EXECUTE))),
        path("D.E") to Resource(20)
    )

    private fun path(value: String): ResourcePath = requireNotNull(ResourcePath.parse(value))
}
