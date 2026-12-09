package com.ucp2.ternakku.ui.common

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Pembungkus teks UI agar tidak ada teks yang di-hardcode di Composable.
 * - [Resource] : teks diambil dari res/values/strings.xml
 * - [Dynamic]  : teks dinamis dari server (bukan hardcode aplikasi)
 */
sealed interface UiText {
    data class Dynamic(val value: String) : UiText
    data class Resource(@param:StringRes val resId: Int) : UiText

    companion object {
        fun dynamic(value: String): UiText = Dynamic(value)
        fun res(@StringRes id: Int): UiText = Resource(id)
    }
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource -> stringResource(resId)
}
