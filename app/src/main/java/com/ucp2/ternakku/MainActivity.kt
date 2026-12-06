package com.ucp2.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ucp2.ternakku.data.local.TokenStore
import com.ucp2.ternakku.data.repository.TernakRepository
import com.ucp2.ternakku.ui.auth.AuthViewModel
import com.ucp2.ternakku.ui.auth.AuthViewModelFactory
import com.ucp2.ternakku.ui.navigation.AppNavigation
import com.ucp2.ternakku.ui.theme.TernakKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenStore = TokenStore(applicationContext)
        val repository = TernakRepository()

        setContent {
            TernakKUTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModelFactory(repository, tokenStore)
                )
                AppNavigation(authViewModel = authViewModel)
            }
        }
    }
}
