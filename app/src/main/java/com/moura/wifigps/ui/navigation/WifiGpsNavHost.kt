package com.moura.wifigps.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.moura.wifigps.ui.form.FormScreen
import com.moura.wifigps.ui.list.ListScreen

@Composable
fun WifiGpsNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = WifiGpsRoutes.LIST
    ) {
        composable(WifiGpsRoutes.LIST) {
            ListScreen(
                onAddClick = {
                    navController.navigate(WifiGpsRoutes.cadastroRoute(id = null))
                },
                onEditClick = { networkId ->
                    navController.navigate(WifiGpsRoutes.cadastroRoute(networkId))
                }
            )
        }
        composable(WifiGpsRoutes.REGISTRATION) {
            FormScreen(
                networkId = null,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = WifiGpsRoutes.EDIT_REGISTRATION,
            arguments = listOf(
                navArgument(WifiGpsRoutes.NETWORK_ID_ARGUMENT) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val networkId = requireNotNull(backStackEntry.arguments) {
                "O argumento networkId é obrigatório para editar uma rede."
            }.getLong(WifiGpsRoutes.NETWORK_ID_ARGUMENT)
            FormScreen(
                networkId = networkId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
