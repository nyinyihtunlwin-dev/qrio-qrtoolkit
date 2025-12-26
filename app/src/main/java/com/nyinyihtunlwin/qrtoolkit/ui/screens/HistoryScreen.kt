package com.nyinyihtunlwin.qrtoolkit.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nyinyihtunlwin.qrtoolkit.data.QrHistoryEntity
import com.nyinyihtunlwin.qrtoolkit.data.QrRepository
import com.nyinyihtunlwin.qrtoolkit.data.QrType
import com.nyinyihtunlwin.qrtoolkit.ui.components.ResultSheet
import com.nyinyihtunlwin.qrtoolkit.ui.components.glassCard
import kotlinx.coroutines.launch

private enum class Filter { ALL, SCANNED, GENERATED, FAV }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(repo: QrRepository) {
    val scope = rememberCoroutineScope()
    val all by repo.observeAll().collectAsState(initial = emptyList())

    var filter by remember { mutableStateOf(Filter.ALL) }
    val list = remember(all, filter) {
        when (filter) {
            Filter.ALL -> all
            Filter.SCANNED -> all.filter { it.type == QrType.SCANNED }
            Filter.GENERATED -> all.filter { it.type == QrType.GENERATED }
            Filter.FAV -> all.filter { it.isFavorite }
        }
    }

    var sheetItem by remember { mutableStateOf<QrHistoryEntity?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    if (sheetItem != null) {
        ModalBottomSheet(
            onDismissRequest = { sheetItem = null },
            sheetState = sheetState
        ) {
            val item = sheetItem!!
            ResultSheet(
                value = item.rawValue,
                isFavorite = item.isFavorite,
                onToggleFavorite = { scope.launch { repo.setFavorite(item.id, !item.isFavorite) } },
                onClose = { sheetItem = null }
            )
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

        Surface(
            Modifier.fillMaxWidth().glassCard().padding(14.dp),
            color = androidx.compose.ui.graphics.Color.Transparent
        ) {
            Text("History (မှတ်တမ်း)", style = MaterialTheme.typography.titleMedium)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            FilterChip(selected = filter == Filter.ALL, onClick = { filter = Filter.ALL }, label = { Text("All") })
            FilterChip(selected = filter == Filter.SCANNED, onClick = { filter = Filter.SCANNED }, label = { Text("Scanned") })
            FilterChip(selected = filter == Filter.GENERATED, onClick = { filter = Filter.GENERATED }, label = { Text("Generated") })
            FilterChip(selected = filter == Filter.FAV, onClick = { filter = Filter.FAV }, label = { Text("★") })
        }

        if (list.isEmpty()) {
            Text("No items yet.\n(မရှိသေးပါ)", color = MaterialTheme.colorScheme.onSurfaceVariant)
            return
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list, key = { it.id }) { item ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value == SwipeToDismissBoxValue.EndToStart || value == SwipeToDismissBoxValue.StartToEnd) {
                            scope.launch { repo.delete(item.id) }
                            true
                        } else false
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = {
                        Box(Modifier.fillMaxSize().padding(12.dp), contentAlignment = androidx.compose.ui.Alignment.CenterEnd) {
                            Text("Delete (ဖျက်)", color = MaterialTheme.colorScheme.error)
                        }
                    }
                ) {
                    HistoryCard(
                        item = item,
                        onClick = { sheetItem = item },
                        onToggleFav = { scope.launch { repo.setFavorite(item.id, !item.isFavorite) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryCard(
    item: QrHistoryEntity,
    onClick: () -> Unit,
    onToggleFav: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().glassCard(),
        color = androidx.compose.ui.graphics.Color.Transparent,
        onClick = onClick
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    if (item.type == QrType.SCANNED) "Scanned (စကန်)" else "Generated (လုပ်)",
                    style = MaterialTheme.typography.labelLarge
                )
                TextButton(onClick = onToggleFav) { Text(if (item.isFavorite) "★" else "☆") }
            }
            Text(item.rawValue, maxLines = 2, style = MaterialTheme.typography.bodyMedium)
            Text(
                "Format: ${item.format}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}