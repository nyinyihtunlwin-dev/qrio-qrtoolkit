package com.nyinyihtunlwin.qrtoolkit.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [QrHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class QrDatabase : RoomDatabase() {
    abstract fun dao(): QrHistoryDao

    companion object {
        fun create(context: Context): QrDatabase =
            Room.databaseBuilder(context, QrDatabase::class.java, "qrio.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}