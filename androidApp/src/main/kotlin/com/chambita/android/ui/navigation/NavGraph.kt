package com.chambita.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.chambita.android.ui.auth.LoginScreen
import com.chambita.android.ui.auth.RegisterScreen
import com.chambita.android.ui.detalle.DetalleChambaScreen
import com.chambita.android.ui.home.HomeScreen
import com.chambita.android.ui.publicar.PublicarChambaScreen
import com.chambita.shared.data.model.Rol
import com.chambita.shared.presentation.AuthViewModel
import org.koin.androidx.compose.koinViewModel

object Rutas {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val PUBLICAR = "publicar"
    const val DETALLE = "detalle/{chambaId}"
    fun detalle(chambaId: String) = "detalle/$chambaId"
}

@Composable
fun ChambitaNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = koinViewModel()
    val authState by authViewModel.state.collectAsState()

    val startDestination = if (authState.usuario != null) Rutas.HOME else Rutas.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Rutas.LOGIN) {
            LoginScreen(
                onLoginSuccess = { navController.navigate(Rutas.HOME) { popUpTo(0) } },
                onGoToRegister = { navController.navigate(Rutas.REGISTER) }
            )
        }

        composable(Rutas.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { navController.navigate(Rutas.HOME) { popUpTo(0) } },
                onGoToLogin = { navController.popBackStack() }
            )
        }

        composable(Rutas.HOME) {
            val usuario = authState.usuario
            HomeScreen(
                usuario = usuario,
                onChambaClick = { chambaId -> navController.navigate(Rutas.detalle(chambaId)) },
                onPublicarClick = { navController.navigate(Rutas.PUBLICAR) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Rutas.LOGIN) { popUpTo(0) }
                }
            )
        }

        composable(Rutas.PUBLICAR) {
            val usuario = authState.usuario
            if (usuario?.rol == Rol.EMPLEADOR) {
                PublicarChambaScreen(
                    usuario = usuario,
                    onPublicado = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Rutas.DETALLE) { backStack ->
            val chambaId = backStack.arguments?.getString("chambaId") ?: return@composable
            val usuario = authState.usuario
            DetalleChambaScreen(
                chambaId = chambaId,
                usuario = usuario,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
