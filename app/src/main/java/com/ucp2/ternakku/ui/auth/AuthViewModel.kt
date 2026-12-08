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
    val role: String = "",
    val error: String? = null,
    val message: String? = null,
    // form register
    val registerUsername: String = "",
    val registerEmail: String = "",
    val registerPassword: String = "",
    val registerConfirm: String = ""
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
        viewModelScope.launch {
            tokenStore.role.collect { role ->
                if (!role.isNullOrBlank()) _uiState.update { it.copy(role = role) }
            }
        }
    }

    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, error = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, error = null) }

    // ---------- Register ----------
    fun onRegisterUsernameChange(v: String) = _uiState.update { it.copy(registerUsername = v, error = null) }
    fun onRegisterEmailChange(v: String) = _uiState.update { it.copy(registerEmail = v, error = null) }
    fun onRegisterPasswordChange(v: String) = _uiState.update { it.copy(registerPassword = v, error = null) }
    fun onRegisterConfirmChange(v: String) = _uiState.update { it.copy(registerConfirm = v, error = null) }

    fun register(onSuccess: () -> Unit) {
        val s = _uiState.value
        val username = s.registerUsername.trim()
        val email = s.registerEmail.trim()
        val password = s.registerPassword

        val pesanError = when {
            username.length < 3 -> "Username minimal 3 karakter"
            username.contains(' ') -> "Username tidak boleh mengandung spasi"
            email.isBlank() -> "Email wajib diisi"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email salah"
            password.length < 8 -> "Password minimal 8 karakter"
            password != s.registerConfirm -> "Konfirmasi password tidak sama"
            else -> null
        }
        if (pesanError != null) {
            _uiState.update { it.copy(error = pesanError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, message = null) }
            try {
                val result = repository.register(username, email, password)
                result.onSuccess { body ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            message = body.message ?: "Registrasi berhasil, silakan login",
                            password = "",
                            registerUsername = "",
                            registerEmail = "",
                            registerPassword = "",
                            registerConfirm = "",
                            error = null
                        )
                    }
                    onSuccess()
                }.onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Registrasi gagal") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Registrasi gagal") }
            }
        }
    }

    fun login() {
        val s = _uiState.value
        if (s.email.isBlank() || s.password.isBlank()) {
            _uiState.update { it.copy(error = "Email dan password wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, message = null) }
            try {
                val result = repository.login(s.email.trim(), s.password)
                result.onSuccess { body ->
                    val token = body.token.orEmpty()
                    val username = body.user?.username ?: s.email.substringBefore("@")
                    val role = body.user?.role ?: "user"
                    tokenStore.saveSession(token, username, role)
                    ApiClient.setTokenProvider { token }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            username = username,
                            role = role,
                            password = "",
                            message = body.message ?: "Login berhasil"
                        )
                    }
                }.onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, error = e.message ?: "Login gagal") }
                }
            } catch (e: Exception) {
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
