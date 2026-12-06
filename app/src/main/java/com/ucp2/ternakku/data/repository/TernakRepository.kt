package com.ucp2.ternakku.data.repository

import com.google.gson.Gson
import com.ucp2.ternakku.data.model.*
import com.ucp2.ternakku.data.remote.ApiClient
import retrofit2.Response

/**
 * Repository sebagai sumber data tunggal (layer data pada MVVM).
 * Menangani pemanggilan API dan mapping error secara konsisten.
 */
class TernakRepository {
    private val api = ApiClient.api
    private val gson = Gson()

    // ---------- Auth ----------
    suspend fun login(email: String, password: String): Result<LoginResponse> = safeCall {
        api.login(LoginRequest(email, password))
    }.mapCatching { body ->
        val token = body.token ?: throw Exception(body.message ?: "Token tidak diterima")
        body
    }

    suspend fun register(username: String, email: String, password: String): Result<BasicResponse> =
        safeCall { api.register(RegisterRequest(username, email, password)) }

    // ---------- CRUDS Hewan ----------
    suspend fun getHewan(): Result<List<Hewan>> = safeCall { api.getHewan() }.map { it.data }

    suspend fun getHewanById(id: Int): Result<Hewan> = safeCall { api.getHewanById(id) }.mapCatching {
        it.data ?: throw Exception("Data hewan tidak ditemukan")
    }

    suspend fun createHewan(req: HewanRequest): Result<Hewan> =
        safeCall { api.createHewan(req) }.mapCatching { it.data ?: throw Exception(it.message ?: "Gagal menambah data") }

    suspend fun updateHewan(id: Int, req: HewanRequest): Result<Hewan> =
        safeCall { api.updateHewan(id, req) }.mapCatching { it.data ?: throw Exception(it.message ?: "Gagal memperbarui data") }

    suspend fun deleteHewan(id: Int): Result<String> =
        safeCall { api.deleteHewan(id) }.map { it.message ?: "Data berhasil dihapus" }

    // ---------- Helper ----------
    private inline fun <T> safeCall(call: () -> Response<T>): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) Result.success(body)
                else Result.failure(Exception("Respons kosong dari server"))
            } else {
                val msg = parseError(response.errorBody()?.string())
                Result.failure(Exception(msg ?: "Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Gagal terhubung ke server"))
        }
    }

    private fun parseError(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return try {
            val obj = gson.fromJson(raw, Map::class.java)
            obj["message"]?.toString()
        } catch (_: Exception) {
            raw
        }
    }
}
