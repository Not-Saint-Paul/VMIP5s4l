package application.rule

import application.DenyReason
import application.port.ResourceRepository

internal class ResourceExistsRule(private val resources: ResourceRepository) : AccessRule {
    override fun check(context: AccessContext): DenyReason? {
        context.resources = resources.findChain(context.path) ?: return DenyReason.NO_RESOURCE
        return null
    }
}
