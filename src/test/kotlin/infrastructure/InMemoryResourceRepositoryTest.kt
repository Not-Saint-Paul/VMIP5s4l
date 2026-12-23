package lab1.infrastructure

import lab1.domain.model.Resource
import lab1.domain.model.ResourcePath
import lab1.infrastructure.persistence.InMemoryResourceRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class InMemoryResourceRepositoryTest {
    @Test
    fun `a stored leaf is inaccessible if a parent is missing`() {
        val root = requireNotNull(ResourcePath.parse("A"))
        val leaf = requireNotNull(ResourcePath.parse("A.B.C"))
        val resource = Resource(100)
        val repository = InMemoryResourceRepository(mapOf(root to resource, leaf to Resource(10)))

        assertEquals(listOf(resource), repository.findChain(root))
        assertNull(repository.findChain(leaf))
    }
}
