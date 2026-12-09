package com.ucp2.ternakku.ui.katalog

import androidx.annotation.StringRes
import com.ucp2.ternakku.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Pilihan jenis hewan pada dropdown form katalog (label dari resources, value untuk API). */
data class JenisHewanOption(
    @param:StringRes val labelRes: Int,
    val value: String
)

val JENIS_HEWAN_OPTIONS = listOf(
    JenisHewanOption(R.string.jenis_sapi, "Sapi"),
    JenisHewanOption(R.string.jenis_kambing, "Kambing"),
    JenisHewanOption(R.string.jenis_domba, "Domba"),
    JenisHewanOption(R.string.jenis_ayam, "Ayam"),
    JenisHewanOption(R.string.jenis_bebek, "Bebek"),
    JenisHewanOption(R.string.jenis_kerbau, "Kerbau"),
    JenisHewanOption(R.string.jenis_kelinci, "Kelinci")
)

/** Nilai internal untuk opsi "Lainnya" (label tampil diambil dari resources). */
const val JENIS_LAINNYA = "__LAINNYA__"

/** Nilai status yang dipakai API/database. */
const val STATUS_TERSEDIA = "tersedia"
const val STATUS_TERJUAL = "terjual"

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
