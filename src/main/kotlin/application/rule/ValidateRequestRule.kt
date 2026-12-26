package application.rule

import application.DenyReason
import domain.model.ResourcePath

internal object ValidateRequestRule : AccessRule {
    override fun check(context: AccessContext): DenyReason? {
        val request = context.request
        val path = ResourcePath.parse(request.resource) ?: return DenyReason.BAD_FORMAT
        if (request.volume < 0) return DenyReason.BAD_FORMAT
        context.path = path
        return null
    }
}
