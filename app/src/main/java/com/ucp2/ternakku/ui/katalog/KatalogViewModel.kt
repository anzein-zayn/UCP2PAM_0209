package com.ucp2.ternakku.ui.katalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucp2.ternakku.R
import com.ucp2.ternakku.data.model.Hewan
import com.ucp2.ternakku.data.model.HewanRequest
import com.ucp2.ternakku.data.remote.ApiException
import com.ucp2.ternakku.data.repository.TernakRepository
import com.ucp2.ternakku.ui.common.UiText
import com.ucp2.ternakku.ui.common.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KatalogUiState(
    val items: List<Hewan> = emptyList(),
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val message: UiText? = null,
    val searchQuery: String = "",
    val unauthorized: Boolean = false,
    // form state
    val formId: Int? = null,
    val nama: String = "",
    val jenisPilihan: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = STATUS_TERSEDIA,
    val isSaving: Boolean = false
) {
    val filteredItems: List<Hewan>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return items
            return items.filter {
                it.nama.lowercase().contains(q) ||
                    it.jenis.lowercase().contains(q) ||
                    it.status.lowercase().contains(q)
            }
        }

    val isEditMode: Boolean get() = formId != null
}

class KatalogViewModel(
    private val repository: TernakRepository = TernakRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(KatalogUiState())
    val uiState: StateFlow<KatalogUiState> = _uiState.asStateFlow()

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = repository.getHewan()
            result.onSuccess { list ->
                _uiState.update {
                    it.copy(isLoading = false, items = list, error = null, unauthorized = false)
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.toUiText(),
                        unauthorized = e.isUnauthorized()
                    )
                }
            }
        }
    }

    fun onSearchChange(q: String) = _uiState.update { it.copy(searchQuery = q) }

    // ---------- Form ----------
    fun startCreate() = _uiState.update {
        it.copy(
            formId = null,
            nama = "",
            jenisPilihan = "",
            jenis = "",
            tanggalLahir = "",
            harga = "",
            status = STATUS_TERSEDIA,
            error = null
        )
    }

    fun startEdit(hewan: Hewan) = _uiState.update {
        it.copy(
            formId = hewan.id,
            nama = hewan.nama,
            jenisPilihan = if (hewan.jenis in JENIS_HEWAN_OPTIONS.map { o -> o.value }) hewan.jenis else JENIS_LAINNYA,
            jenis = hewan.jenis,
            tanggalLahir = hewan.tanggalLahir ?: "",
            harga = hewan.harga.toString(),
            status = hewan.status,
            error = null
        )
    }

    fun onNamaChange(v: String) = _uiState.update { it.copy(nama = v) }

    fun onJenisPilihanChange(v: String) = _uiState.update {
        if (v == JENIS_LAINNYA) {
            it.copy(jenisPilihan = v, jenis = "")
        } else {
            it.copy(jenisPilihan = v, jenis = v)
        }
    }

    fun onJenisChange(v: String) = _uiState.update { it.copy(jenis = v) }
    fun onTanggalLahirChange(v: String) = _uiState.update { it.copy(tanggalLahir = v) }
    fun onHargaChange(v: String) = _uiState.update { it.copy(harga = v.filter { c -> c.isDigit() }) }
    fun onStatusChange(v: String) = _uiState.update { it.copy(status = v) }

    fun save(onSuccess: () -> Unit) {
        val s = _uiState.value
        val hargaInt = s.harga.toIntOrNull()
        val pesanError = when {
            s.nama.isBlank() -> UiText.res(R.string.error_name_required)
            s.jenisPilihan.isBlank() -> UiText.res(R.string.error_jenis_required)
            s.jenis.isBlank() -> UiText.res(R.string.error_jenis_manual_required)
            s.tanggalLahir.isBlank() -> UiText.res(R.string.error_tanggal_required)
            hargaInt == null -> UiText.res(R.string.error_harga_required)
            else -> null
        }
        if (pesanError != null) {
            _uiState.update { it.copy(error = pesanError) }
            return
        }
        val req = HewanRequest(
            nama = s.nama.trim(),
            jenis = s.jenis.trim(),
            tanggalLahir = s.tanggalLahir,
            harga = hargaInt!!,
            status = s.status
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            val result = if (s.formId == null) repository.createHewan(req)
            else repository.updateHewan(s.formId, req)

            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        message = if (s.formId == null) UiText.res(R.string.success_add)
                        else UiText.res(R.string.success_update)
                    )
                }
                loadHewan()
                onSuccess()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        error = e.toUiText(),
                        unauthorized = e.isUnauthorized()
                    )
                }
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = repository.deleteHewan(id)
            result.onSuccess { msg ->
                _uiState.update {
                    it.copy(
                        message = msg?.takeIf { text -> text.isNotBlank() }?.let(UiText::dynamic)
                            ?: UiText.res(R.string.success_delete)
                    )
                }
                loadHewan() // sinkronisasi data setelah hapus
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.toUiText(),
                        unauthorized = e.isUnauthorized()
                    )
                }
            }
        }
    }

    fun consumeMessage() = _uiState.update { it.copy(message = null, error = null) }

    private fun Throwable.isUnauthorized(): Boolean =
        this is ApiException && (code == 401 || code == 403)
}
