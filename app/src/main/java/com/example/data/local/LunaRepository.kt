package com.example.data.local

import kotlinx.coroutines.flow.Flow

class LunaRepository(private val creationDao: CreationDao) {
    val allCreations: Flow<List<CreationEntity>> = creationDao.getAllCreations()

    fun getCreationsByType(type: String): Flow<List<CreationEntity>> =
        creationDao.getCreationsByType(type)

    suspend fun saveCreation(creation: CreationEntity): Long =
        creationDao.insertCreation(creation)

    suspend fun deleteCreation(id: Long) =
        creationDao.deleteCreationById(id)

    suspend fun clearAll() =
        creationDao.clearAll()
}
