package com.nyinyihtunlwin.qrtoolkit.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.nyinyihtunlwin.qrtoolkit.util.isProbablyUrl
import com.nyinyihtunlwin.qrtoolkit.util.normalizeUrl
import com.nyinyihtunlwin.qrtoolkit.util.shareText

@Composable
fun ResultSheet(
    value: String,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Result", style = MaterialTheme.typography.titleLarge)
        Text(value, style = MaterialTheme.typography.bodyMedium)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(modifier = Modifier.weight(1f), onClick = { copy(context, value) }) {
                Text("Copy")
            }
            OutlinedButton(modifier = Modifier.weight(1f), onClick = { shareText(context, value) }) {
                Text("Share")
            }
        }

        if (isProbablyUrl(value)) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { uriHandler.openUri(normalizeUrl(value)) }
            ) {
                Text("Open Link")
            }
        }

        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onToggleFavorite) {
            Text(if (isFavorite) "Unfavorite" else "Favorite")
        }

        TextButton(modifier = Modifier.fillMaxWidth(), onClick = onClose) {
            Text("Close")
        }
    }
}

private fun copy(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("qr", text))
}