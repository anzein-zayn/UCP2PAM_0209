package com.ucp2.ternakku.data.remote

/** Error dari API dengan kode HTTP dan pesan dari server (jika ada). */
class ApiException(
    val code: Int,
    val serverMessage: String? = null
) : Exception(serverMessage)

/** Respons sukses tetapi data yang dibutuhkan tidak ada. */
class EmptyDataException : Exception()

/** Gagal terhubung ke server (jaringan/timeout). */
class NetworkException(cause: Throwable? = null) : Exception(cause)
