package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "creations")
data class CreationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val type: String, // IMAGE, VIDEO, SCRIPT
    val prompt: String,
    val style: String,
    val aspectRatio: String,
    val avatarId: String,
    val localUri: String? = null,
    val metadataJson: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
