
package com.jarvis.assistant.memory

class MemoryManager(
    private val memoryDao: MemoryDao
) {

    // Salvar uma nova memória
    suspend fun save(
        content: String,
        category: String = "geral"
    ): Long {

        val now = System.currentTimeMillis()

        val memory = MemoryEntity(
            content = content.trim(),
            category = category.trim().ifBlank { "geral" },
            createdAt = now,
            updatedAt = now
        )

        require(content.isNotBlank()) {
            "A memória não pode estar vazia."
        }

        return memoryDao.insert(memory)
    }

    // Consultar todas as memórias
    suspend fun getAll(): List<MemoryEntity> {
        return memoryDao.getAll()
    }

    // Pesquisar memórias
    suspend fun search(query: String): List<MemoryEntity> {
        if (query.isBlank()) return emptyList()

        return memoryDao.search(query.trim())
    }

    // Atualizar uma memória
    suspend fun update(
        id: Int,
        content: String,
        category: String? = null
    ): Boolean {

        if (content.isBlank()) return false

        val existing = memoryDao.getById(id)
            ?: return false

        val updated = existing.copy(
            content = content.trim(),
            category = category?.trim()
                ?.ifBlank { existing.category }
                ?: existing.category,
            updatedAt = System.currentTimeMillis()
        )

        memoryDao.update(updated)

        return true
    }

    // Excluir uma memória
    suspend fun delete(id: Int): Boolean {

        val existing = memoryDao.getById(id)
            ?: return false

        memoryDao.deleteById(existing.id)

        return true
    }
}
