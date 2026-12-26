package application.port

import domain.model.Resource
import domain.model.ResourcePath

fun interface ResourceRepository {
    /** Возвращает непустую цепочку от корня до ресурса или null, если отсутствует любое звено. */
    fun findChain(path: ResourcePath): List<Resource>?
}
