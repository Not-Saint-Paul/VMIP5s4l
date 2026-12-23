package application.rule

import application.AccessRequest
import domain.model.Action
import domain.model.Resource
import domain.model.ResourcePath

internal class AccessContext(val request: AccessRequest) {
    lateinit var path: ResourcePath
    lateinit var action: Action
    lateinit var resources: List<Resource>
}
