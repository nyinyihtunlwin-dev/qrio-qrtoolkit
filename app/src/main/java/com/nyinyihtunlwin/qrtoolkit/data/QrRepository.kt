package com.nyinyihtunlwin.qrtoolkit.data

import kotlinx.coroutines.flow.Flow

class QrRepository(private val dao: QrHistoryDao) {
    fun observeAll(): Flow<List<QrHistoryEntity>> = dao.observeAll()
    suspend fun upsert(item: QrHistoryEntity) = dao.upsert(item)
    suspend fun delete(id: String) = dao.deleteById(id)
    suspend fun setFavorite(id: String, fav: Boolean) = dao.setFavorite(id, fav)
}