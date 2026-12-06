package com.ucp2.ternakku.ui.katalog

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Int): String {
    val locale = Locale("in", "ID")
    val formatter = NumberFormat.getNumberInstance(locale)
    return "Rp ${formatter.format(value)}"
}
