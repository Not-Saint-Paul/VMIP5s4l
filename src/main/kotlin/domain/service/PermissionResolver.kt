package domain.service

import domain.model.Permission
import domain.model.Resource

object PermissionResolver {
    fun resolve(login: String, resources: List<Resource>): Permission =
        resources.fold(Permission()) { inherited, resource ->
            inherited.mergeWith(resource.permissionFor(login))
        }
}
