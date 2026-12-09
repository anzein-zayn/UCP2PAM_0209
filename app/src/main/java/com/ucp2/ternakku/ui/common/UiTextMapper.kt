package com.ucp2.ternakku.ui.common

import com.ucp2.ternakku.R
import com.ucp2.ternakku.data.remote.ApiException
import com.ucp2.ternakku.data.remote.EmptyDataException
import com.ucp2.ternakku.data.remote.NetworkException

/** Mengubah error teknis menjadi teks UI (resource atau pesan server). */
fun Throwable.toUiText(): UiText = when (this) {
    is ApiException -> serverMessage
        ?.takeIf { it.isNotBlank() }
        ?.let(UiText::dynamic)
        ?: UiText.res(R.string.error_server)

    is EmptyDataException -> UiText.res(R.string.error_data_not_found)
    is NetworkException -> UiText.res(R.string.error_network)
    else -> UiText.res(R.string.error_generic)
}
