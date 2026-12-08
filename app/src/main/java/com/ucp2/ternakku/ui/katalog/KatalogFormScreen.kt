package com.ucp2.ternakku.ui.katalog

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KatalogFormScreen(
    state: KatalogUiState,
    onNamaChange: (String) -> Unit,
    onJenisPilihanChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onTanggalLahirChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    val statusOptions = listOf("tersedia", "terjual")
    var jenisExpanded by remember { mutableStateOf(false) }
    var tampilkanDatePicker by remember { mutableStateOf(false) }

    val tanggalTampilan = if (state.tanggalLahir.isBlank()) "" else isoToDisplay(state.tanggalLahir)

    if (tampilkanDatePicker) {
        // Batas maksimal tanggal: hari ini (DatePicker memakai epoch millis UTC),
        // jadi batasnya disusun dalam zona UTC berdasarkan tanggal lokal perangkat.
        val sekarang = Calendar.getInstance()
        val batasHariIni = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                sekarang.get(Calendar.YEAR),
                sekarang.get(Calendar.MONTH),
                sekarang.get(Calendar.DAY_OF_MONTH),
                23, 59, 59
            )
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoToMillis(state.tanggalLahir),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= batasHariIni
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { tampilkanDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onTanggalLahirChange(millisToIso(millis))
                        }
                        tampilkanDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null
                ) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditMode) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Kembali") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = state.nama,
                onValueChange = onNamaChange,
                label = { Text("Nama hewan *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Dropdown jenis hewan (daftar tetap + opsi Lainnya)
            ExposedDropdownMenuBox(
                expanded = jenisExpanded,
                onExpandedChange = { jenisExpanded = !jenisExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = state.jenisPilihan,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Jenis hewan *") },
                    placeholder = { Text("Pilih jenis") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jenisExpanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = jenisExpanded,
                    onDismissRequest = { jenisExpanded = false }
                ) {
                    (JENIS_HEWAN_OPTIONS + JENIS_LAINNYA).forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onJenisPilihanChange(option)
                                jenisExpanded = false
                            }
                        )
                    }
                }
            }

            // Isian manual kalau memilih "Lainnya"
            if (state.jenisPilihan == JENIS_LAINNYA) {
                OutlinedTextField(
                    value = state.jenis,
                    onValueChange = onJenisChange,
                    label = { Text("Tulis jenis hewan *") },
                    placeholder = { Text("Contoh: Kuda") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // Tanggal lahir memakai date picker, maksimal hari ini
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = tanggalTampilan,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal lahir *") },
                    placeholder = { Text("dd/mm/yyyy") },
                    trailingIcon = {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                // Lapisan transparan agar seluruh area field bisa diklik
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { tampilkanDatePicker = true }
                )
            }

            OutlinedTextField(
                value = state.harga,
                onValueChange = onHargaChange,
                label = { Text("Harga (Rp) *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Text("Status", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                statusOptions.forEach { option ->
                    FilterChip(
                        selected = state.status == option,
                        onClick = { onStatusChange(option) },
                        label = { Text(option) }
                    )
                }
            }

            if (state.error != null) {
                Text(state.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onSave,
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (state.isEditMode) "Simpan Perubahan" else "Tambah Data")
                }
            }
        }
    }
}
