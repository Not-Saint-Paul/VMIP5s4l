package infrastructure.security

import java.security.MessageDigest
import application.port.PasswordHasher
import application.port.PasswordVerifier
import domain.model.User

class Sha256PasswordHasher(private val salts: SaltGenerator) : PasswordHasher, PasswordVerifier {
    override fun createUser(login: String, password: String): User {
        val salt = salts.generate()
        return User(login, HexCodec.encode(salt), HexCodec.encode(hash(password, salt)))
    }

    override fun verify(password: String, user: User): Boolean {
        val actual = HexCodec.encode(hash(password, HexCodec.decode(user.saltHex)))
        return MessageDigest.isEqual(actual.toByteArray(), user.passwordHashHex.toByteArray())
    }

    private fun hash(password: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        return digest.digest(password.toByteArray(Charsets.UTF_8))
    }
}
