package com.nyinyihtunlwin.qrtoolkit

import android.app.Application
import com.nyinyihtunlwin.qrtoolkit.data.QrDatabase
import com.nyinyihtunlwin.qrtoolkit.data.QrRepository

class QrioApp : Application() {
    lateinit var repo: QrRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val db = QrDatabase.create(this)
        repo = QrRepository(db.dao())
    }
}