package com.nyinyihtunlwin.qrtoolkit.ui.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.nyinyihtunlwin.qrtoolkit.data.QrHistoryEntity
import com.nyinyihtunlwin.qrtoolkit.data.QrRepository
import com.nyinyihtunlwin.qrtoolkit.data.QrType
import com.nyinyihtunlwin.qrtoolkit.ui.components.glassCard
import com.nyinyihtunlwin.qrtoolkit.util.QrGenerator
import com.nyinyihtunlwin.qrtoolkit.util.shareBitmap
import com.nyinyihtunlwin.qrtoolkit.util.shareText
import com.nyinyihtunlwin.qrtoolkit.util.stableId

@Composable
fun CreateScreen(repo: QrRepository) {
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    var text by remember { mutableStateOf("") }
    val trimmed = text.trim()
    val bitmap = remember(trimmed) { if (trimmed.isBlank()) null else QrGenerator.generate(trimmed, 1024) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

        Surface(
            Modifier.fillMaxWidth().glassCard().padding(14.dp),
            color = androidx.compose.ui.graphics.Color.Transparent
        ) {
            Text("Create QR (QR လုပ်)", style = MaterialTheme.typography.titleMedium)
        }

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Text / URL (စာသား/လင့်)") },
            minLines = 2
        )

        if (bitmap == null) {
            Text(
                "Enter text to preview QR.\n(စာရိုက်ရင် QR preview ထွက်မယ်)",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return
        }

        // Auto-save generated history (dedupe by stableId)
        LaunchedEffect(trimmed) {
            if (trimmed.isBlank()) return@LaunchedEffect
            val id = stableId("GENERATED", trimmed)
            repo.upsert(
                QrHistoryEntity(
                    id = id,
                    type = QrType.GENERATED,
                    rawValue = trimmed,
                    format = "QR_CODE",
                    createdAt = System.currentTimeMillis(),
                    isFavorite = false
                )
            )
        }

        Surface(
            Modifier.fillMaxWidth().glassCard().padding(16.dp),
            color = androidx.compose.ui.graphics.Color.Transparent
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "QR",
                    modifier = Modifier.size(240.dp).align(androidx.compose.ui.Alignment.CenterHorizontally)
                )

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = { shareBitmap(context, bitmap) }
                    ) { Text("Share Image (ပုံမျှဝေ)") }

                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = { shareText(context, trimmed) }
                    ) { Text("Share Text (စာမျှဝေ)") }
                }
            }
        }
    }
}