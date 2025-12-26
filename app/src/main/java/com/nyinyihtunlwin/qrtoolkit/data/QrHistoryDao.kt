package com.nyinyihtunlwin.qrtoolkit.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QrHistoryDao {

    @Query("SELECT * FROM qr_history ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<QrHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: QrHistoryEntity)

    @Query("DELETE FROM qr_history WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE qr_history SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: String, fav: Boolean)
}