package com.ucp2.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ucp2.ternakku.R
import com.ucp2.ternakku.ui.auth.AuthUiState
import com.ucp2.ternakku.ui.auth.AuthViewModel
import com.ucp2.ternakku.ui.auth.LoginScreen
import com.ucp2.ternakku.ui.auth.RegisterScreen
import com.ucp2.ternakku.ui.katalog.KatalogFormScreen
import com.ucp2.ternakku.ui.katalog.KatalogListScreen
import com.ucp2.ternakku.ui.katalog.KatalogViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LIST = "katalog_list"
    const val FORM = "katalog_form"
}

/**
 * Navigation Compose: mengatur alur layar dan proteksi akses.
 * User belum login tidak bisa masuk ke layar katalog.
 */
@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    katalogViewModel: KatalogViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val authState by authViewModel.uiState.collectAsState()
    val katalogState by katalogViewModel.uiState.collectAsState()

    // Arahkan otomatis berdasarkan status login (proteksi navigasi)
    LaunchedEffect(authState.isLoggedIn) {
        if (authState.isLoggedIn) {
            navController.navigate(Routes.LIST) {
                popUpTo(Routes.LOGIN) { inclusive = true }
                launchSingleTop = true
            }
            katalogViewModel.loadHewan()
        } else {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // Jika token tidak valid/kadaluarsa, paksa logout (proteksi sesi)
    LaunchedEffect(katalogState.unauthorized) {
        if (katalogState.unauthorized) {
            authViewModel.logout()
        }
    }

    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                state = authState,
                onEmailChange = authViewModel::onEmailChange,
                onPasswordChange = authViewModel::onPasswordChange,
                onLogin = authViewModel::login,
                onGoToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                state = authState,
                onUsernameChange = authViewModel::onRegisterUsernameChange,
                onEmailChange = authViewModel::onRegisterEmailChange,
                onPasswordChange = authViewModel::onRegisterPasswordChange,
                onConfirmChange = authViewModel::onRegisterConfirmChange,
                onRegister = {
                    authViewModel.register(onSuccess = { navController.popBackStack() })
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LIST) {
            KatalogListScreen(
                state = katalogState,
                username = authState.username.ifBlank { stringResource(R.string.default_username) },
                bolehUbah = authState.role == "admin",
                onSearchChange = katalogViewModel::onSearchChange,
                onRefresh = katalogViewModel::loadHewan,
                onAdd = {
                    katalogViewModel.startCreate()
                    navController.navigate(Routes.FORM)
                },
                onEdit = { hewan ->
                    katalogViewModel.startEdit(hewan)
                    navController.navigate(Routes.FORM)
                },
                onDelete = katalogViewModel::deleteHewan,
                onLogout = authViewModel::logout,
                onConsumeMessage = katalogViewModel::consumeMessage
            )
        }

        composable(Routes.FORM) {
            KatalogFormScreen(
                state = katalogState,
                onNamaChange = katalogViewModel::onNamaChange,
                onJenisPilihanChange = katalogViewModel::onJenisPilihanChange,
                onJenisChange = katalogViewModel::onJenisChange,
                onTanggalLahirChange = katalogViewModel::onTanggalLahirChange,
                onHargaChange = katalogViewModel::onHargaChange,
                onStatusChange = katalogViewModel::onStatusChange,
                onSave = { katalogViewModel.save(onSuccess = { navController.popBackStack() }) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
