package application

import application.port.PasswordVerifier
import application.port.ResourceRepository
import application.port.UserRepository
import application.rule.AccessContext
import application.rule.AccessRule
import application.rule.AuthenticateRule
import application.rule.ParseActionRule
import application.rule.PermissionRule
import application.rule.ResourceExistsRule
import application.rule.ValidateRequestRule
import application.rule.VolumeLimitRule

class CheckAccessUseCase private constructor(private val rules: List<AccessRule>) {
    constructor(
        users: UserRepository,
        resources: ResourceRepository,
        passwords: PasswordVerifier
    ) : this(listOf(
        ValidateRequestRule,
        ParseActionRule,
        AuthenticateRule(users, passwords),
        ResourceExistsRule(resources),
        PermissionRule,
        VolumeLimitRule
    ))

    fun execute(request: AccessRequest): AccessResult {
        val context = AccessContext(request)
        for (rule in rules) {
            val reason = rule.check(context)
            if (reason != null) return AccessResult.Denied(reason)
        }
        return AccessResult.Granted
    }
}
