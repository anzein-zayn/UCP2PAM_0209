package com.ucp2.ternakku.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.ucp2.ternakku.R
import com.ucp2.ternakku.data.model.Hewan
import com.ucp2.ternakku.ui.katalog.formatRupiah
import com.ucp2.ternakku.ui.katalog.isoToDisplay
import com.ucp2.ternakku.ui.katalog.statusLabel

/** Kartu satu data hewan pada daftar katalog. Memakai komponen [TernakCard]. */
@Composable
fun HewanCard(
    hewan: Hewan,
    bolehUbah: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    TernakCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(
                        R.string.card_subtitle,
                        hewan.jenis,
                        statusLabel(hewan.status)
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = stringResource(R.string.card_price, formatRupiah(hewan.harga)),
                    style = MaterialTheme.typography.bodySmall
                )
                hewan.tanggalLahir?.takeIf { it.isNotBlank() }?.let { tanggal ->
                    Text(
                        text = stringResource(R.string.card_birth, isoToDisplay(tanggal)),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            if (bolehUbah) {
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = stringResource(R.string.cd_edit)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
