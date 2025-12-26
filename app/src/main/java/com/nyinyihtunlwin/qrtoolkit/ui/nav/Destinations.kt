package com.nyinyihtunlwin.qrtoolkit.ui.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Dest(val route: String, val label: String, val icon: ImageVector) {
    data object Scan : Dest("scan", "Scan\n(စကန်)", Icons.Filled.QrCodeScanner)
    data object Create : Dest("create", "Create\n(လုပ်)", Icons.Filled.QrCode2)
    data object History : Dest("history", "History\n(မှတ်တမ်း)", Icons.Filled.History)
}

val bottomTabs = listOf(Dest.Scan, Dest.Create, Dest.History)