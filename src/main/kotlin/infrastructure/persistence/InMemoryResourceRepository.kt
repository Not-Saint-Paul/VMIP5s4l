package infrastructure.persistence

import application.port.ResourceRepository
import domain.model.Resource
import domain.model.ResourcePath

class InMemoryResourceRepository(resources: Map<ResourcePath, Resource>) : ResourceRepository {
    private val byPath = resources.toMap()

    override fun findChain(path: ResourcePath): List<Resource>? =
        path.prefixes().map { prefix -> byPath[prefix] ?: return null }
}
