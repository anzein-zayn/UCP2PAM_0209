package com.ucp2.ternakku.ui.katalog

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Pilihan jenis hewan pada dropdown form katalog. */
val JENIS_HEWAN_OPTIONS = listOf(
    "Sapi",
    "Kambing",
    "Domba",
    "Ayam",
    "Bebek",
    "Kerbau",
    "Kelinci"
)

const val JENIS_LAINNYA = "Lainnya"

/**
 * Helpers tanggal.
 * - Di database/API memakai format ISO: yyyy-MM-dd
 * - Di tampilan aplikasi memakai format Indonesia: dd/MM/yyyy
 * DatePicker Material3 memakai epoch millis dalam UTC.
 */
private const val FORMAT_ISO = "yyyy-MM-dd"
private const val FORMAT_TAMPILAN = "dd/MM/yyyy"

private fun formatter(pattern: String) = SimpleDateFormat(pattern, Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
    isLenient = false
}

fun isoToDisplay(iso: String): String {
    if (iso.isBlank()) return ""
    return try {
        val date = formatter(FORMAT_ISO).parse(iso) ?: return iso
        formatter(FORMAT_TAMPILAN).format(date)
    } catch (_: Exception) {
        iso
    }
}

fun isoToMillis(iso: String): Long? {
    if (iso.isBlank()) return null
    return try {
        formatter(FORMAT_ISO).parse(iso)?.time
    } catch (_: Exception) {
        null
    }
}

fun millisToIso(millis: Long): String {
    return formatter(FORMAT_ISO).format(Date(millis))
}
