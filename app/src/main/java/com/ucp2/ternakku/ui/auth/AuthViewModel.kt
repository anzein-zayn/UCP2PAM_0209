package com.ucp2.ternakku.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucp2.ternakku.data.local.TokenStore
import com.ucp2.ternakku.data.remote.ApiClient
import com.ucp2.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val username: String = "",
    val error: String? = null,
    val message: String? = null
)

class AuthViewModel(
    private val repository: TernakRepository,
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        // Pulihkan sesi jika token sudah tersimpan
        viewModelScope.launch {
            tokenStore.token.collect { token ->
                if (!token.isNullOrBlank()) {
                    ApiClient.setTokenProvider { token }
                    _uiState.update { it.copy(isLoggedIn = true) }
                }
            }
        }
        viewModelScope.launch {
            tokenStore.username.collect { name ->
                if (!name.isNullOrBlank()) _uiState.update { it.copy(username = name) }
            }
        }
    }

    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, error = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, error = null) }

    fun login() {
        val s = _uiState.value
        if (s.email.isBlank() || s.password.isBlank()) {
            _uiState.update { it.copy(error = "Email dan password wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, message = null) }
            val result = repository.login(s.email.trim(), s.password)
            result.onSuccess { body ->
                val token = body.token.orEmpty()
                val username = body.user?.username ?: s.email.substringBefore("@")
                tokenStore.saveSession(token, username)
                ApiClient.setTokenProvider { token }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        username = username,
                        password = "",
                        message = body.message ?: "Login berhasil"
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Login gagal") }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenStore.clear()
            ApiClient.setTokenProvider { null }
            _uiState.update { AuthUiState() }
        }
    }

    fun consumeMessage() = _uiState.update { it.copy(message = null, error = null) }
}
