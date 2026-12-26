package application.rule

import application.DenyReason
import application.port.PasswordVerifier
import application.port.UserRepository

internal class AuthenticateRule(
    private val users: UserRepository,
    private val passwords: PasswordVerifier
) : AccessRule {
    override fun check(context: AccessContext): DenyReason? {
        val request = context.request
        val user = users.findByLogin(request.login) ?: return DenyReason.BAD_LOGIN
        return if (passwords.verify(request.password, user)) null else DenyReason.BAD_PASSWORD
    }
}
