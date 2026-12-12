
package com.jarvis.assistant.memory

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memories")
data class MemoryEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val content: String,

    val category: String,

    val createdAt: Long,

    val updatedAt: Long
)
