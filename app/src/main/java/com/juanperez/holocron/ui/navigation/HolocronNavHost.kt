package com.juanperez.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.juanperez.holocron.ui.detalle.DetalleScreen
import com.juanperez.holocron.ui.home.HomeScreen
import com.juanperez.holocron.ui.peliculas.PeliculasScreen
import com.juanperez.holocron.ui.personajes.PersonajesScreen

@Composable
fun HolocronNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onIrAPersonajes = {
                    navController.navigate("personajes") {
                        launchSingleTop = true
                    }
                },
                onIrAPeliculas = {
                    navController.navigate("peliculas") {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable("personajes") {
            PersonajesScreen(
                onPersonajeClick = { id ->
                    navController.navigate("detalle/$id") {
                        launchSingleTop = true
                    }
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "detalle/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 1
            DetalleScreen(
                id = id,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable("peliculas") {
            PeliculasScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}