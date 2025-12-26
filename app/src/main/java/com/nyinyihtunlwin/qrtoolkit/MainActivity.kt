package com.nyinyihtunlwin.qrtoolkit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.nyinyihtunlwin.qrtoolkit.ui.AppScaffold
import com.nyinyihtunlwin.qrtoolkit.ui.theme.QrioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repo = (application as QrioApp).repo

        setContent {
            QrioTheme {
                AppScaffold(repo)
            }
        }
    }
}