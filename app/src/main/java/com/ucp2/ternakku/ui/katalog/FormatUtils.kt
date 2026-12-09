package com.ucp2.ternakku.ui.katalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ucp2.ternakku.R
import java.text.NumberFormat
import java.util.Locale

@Composable
fun formatRupiah(value: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("in-ID"))
    return stringResource(R.string.format_rupiah, formatter.format(value))
}
