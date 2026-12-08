package com.ucp2.ternakku.ui.katalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ucp2.ternakku.data.model.Hewan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogListScreen(
    state: KatalogUiState,
    username: String,
    bolehUbah: Boolean,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Hewan) -> Unit,
    onDelete: (Int) -> Unit,
    onLogout: () -> Unit,
    onConsumeMessage: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmDeleteId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(state.message, state.error) {
        val msg = state.message ?: state.error
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onConsumeMessage()
        }
    }

    if (confirmDeleteId != null) {
        AlertDialog(
            onDismissRequest = { confirmDeleteId = null },
            title = { Text("Hapus data") },
            text = { Text("Yakin ingin menghapus data hewan ini?") },
            confirmButton = {
                TextButton(onClick = {
                    val id = confirmDeleteId
                    confirmDeleteId = null
                    if (id != null) onDelete(id)
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteId = null }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Column { Text("Katalog Ternak"); Text("Halo, $username", style = MaterialTheme.typography.bodySmall) } },
                actions = {
                    IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, contentDescription = "Refresh") }
                    IconButton(onClick = onLogout) { Icon(Icons.Default.ExitToApp, contentDescription = "Logout") }
                }
            )
        },
        floatingActionButton = {
            if (bolehUbah) {
                FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Tambah") }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Cari nama / jenis / status") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )
            if (!bolehUbah) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Anda masuk sebagai pengguna biasa (read-only). Menambah, mengubah, dan menghapus data hanya bisa dilakukan admin.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.error != null && state.items.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.error, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = onRefresh) { Text("Coba lagi") }
                        }
                    }
                }
                state.filteredItems.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Belum ada data katalog hewan.")
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 88.dp)
                    ) {
                        items(state.filteredItems, key = { it.id ?: it.hashCode() }) { hewan ->
                            HewanCard(
                                hewan = hewan,
                                bolehUbah = bolehUbah,
                                onEdit = { onEdit(hewan) },
                                onDelete = { hewan.id?.let { confirmDeleteId = it } }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HewanCard(hewan: Hewan, bolehUbah: Boolean, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(hewan.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("${hewan.jenis} • ${hewan.status}", style = MaterialTheme.typography.bodyMedium)
                    Text("Harga: ${formatRupiah(hewan.harga)}", style = MaterialTheme.typography.bodySmall)
                    if (!hewan.tanggalLahir.isNullOrBlank()) {
                        Text("Lahir: ${isoToDisplay(hewan.tanggalLahir)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (bolehUbah) {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

