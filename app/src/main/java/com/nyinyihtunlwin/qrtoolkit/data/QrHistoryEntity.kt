package com.nyinyihtunlwin.qrtoolkit.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class QrType { SCANNED, GENERATED }

@Entity(tableName = "qr_history")
data class QrHistoryEntity(
    @PrimaryKey val id: String,
    val type: QrType,
    val rawValue: String,
    val format: String = "QR_CODE",
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)