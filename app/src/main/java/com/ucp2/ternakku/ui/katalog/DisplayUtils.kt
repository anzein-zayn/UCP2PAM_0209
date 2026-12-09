package com.ucp2.ternakku.ui.katalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ucp2.ternakku.R

/** Label status untuk ditampilkan (nilai API tetap "tersedia"/"terjual"). */
@Composable
fun statusLabel(status: String): String = when (status) {
    STATUS_TERSEDIA -> stringResource(R.string.status_tersedia)
    STATUS_TERJUAL -> stringResource(R.string.status_terjual)
    else -> status
}

/** Label tampilan untuk pilihan jenis hewan pada dropdown (nilai tetap untuk API). */
@Composable
fun jenisPilihanLabel(value: String): String = when {
    value.isBlank() -> ""
    value == JENIS_LAINNYA -> stringResource(R.string.jenis_lainnya)
    else -> JENIS_HEWAN_OPTIONS
        .firstOrNull { it.value == value }
        ?.let { stringResource(it.labelRes) }
        ?: value
}
