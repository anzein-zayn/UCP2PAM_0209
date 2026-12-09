package com.ucp2.ternakku.data.repository

import com.google.gson.Gson
import com.ucp2.ternakku.data.model.*
import com.ucp2.ternakku.data.remote.ApiClient
import com.ucp2.ternakku.data.remote.ApiException
import com.ucp2.ternakku.data.remote.EmptyDataException
import com.ucp2.ternakku.data.remote.NetworkException
import retrofit2.Response

/**
 * Repository sebagai sumber data tunggal (layer data pada MVVM).
 * Menangani pemanggilan API dan mapping error tanpa teks UI (teks diatur ViewModel).
 */
class TernakRepository {
    private val api = ApiClient.api
    private val gson = Gson()

    // ---------- Auth ----------
    suspend fun login(email: String, password: String): Result<LoginResponse> =
        safeCall { api.login(LoginRequest(email, password)) }.mapCatching { body ->
            if (body.token.isNullOrBlank()) throw ApiException(200, body.message)
            body
        }

    suspend fun register(username: String, email: String, password: String): Result<BasicResponse> =
        safeCall { api.register(RegisterRequest(username, email, password)) }

    // ---------- CRUDS Hewan ----------
    suspend fun getHewan(): Result<List<Hewan>> = safeCall { api.getHewan() }.map { it.data }

    suspend fun getHewanById(id: Int): Result<Hewan> = safeCall { api.getHewanById(id) }
        .mapCatching { it.data ?: throw EmptyDataException() }

    suspend fun createHewan(req: HewanRequest): Result<Hewan> =
        safeCall { api.createHewan(req) }
            .mapCatching { it.data ?: throw ApiException(200, it.message) }

    suspend fun updateHewan(id: Int, req: HewanRequest): Result<Hewan> =
        safeCall { api.updateHewan(id, req) }
            .mapCatching { it.data ?: throw ApiException(200, it.message) }

    suspend fun deleteHewan(id: Int): Result<String?> =
        safeCall { api.deleteHewan(id) }.map { it.message }

    // ---------- Helper ----------
    private inline fun <T> safeCall(call: () -> Response<T>): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) Result.success(body) else Result.failure(EmptyDataException())
            } else {
                Result.failure(ApiException(response.code(), parseError(response.errorBody()?.string())))
            }
        } catch (e: ApiException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(NetworkException(e))
        }
    }

    /** Ambil pesan error dari body JSON backend (message atau errors[0].msg). */
    private fun parseError(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return try {
            val obj = gson.fromJson(raw, Map::class.java)
            val message = obj["message"]?.toString()
            if (!message.isNullOrBlank()) return message

            val errors = obj["errors"] as? List<*>
            val first = errors?.firstOrNull() as? Map<*, *>
            first?.get("msg")?.toString() ?: raw
        } catch (_: Exception) {
            raw
        }
    }
}
