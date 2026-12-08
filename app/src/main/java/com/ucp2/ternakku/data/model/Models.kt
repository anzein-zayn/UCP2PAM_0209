package com.ucp2.ternakku.data.model

import com.google.gson.annotations.SerializedName

// ===== Auth =====
data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserDto(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null,
    val role: String? = null
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

data class BasicResponse(
    val message: String? = null,
    val data: UserDto? = null
)

// ===== Katalog Hewan =====
data class Hewan(
    val id: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanListResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<Hewan> = emptyList()
)

data class HewanDetailResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: Hewan? = null
)

data class DeleteResponse(
    val success: Boolean = false,
    val message: String? = null
)
