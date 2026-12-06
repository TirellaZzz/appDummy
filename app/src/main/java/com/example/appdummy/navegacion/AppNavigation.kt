package com.example.appdummy.navegacion

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.appdummy.screens.bienvenida.PantallaBienvenida
import com.example.appdummy.screens.favoritos.PantallaFavoritos
import com.example.appdummy.screens.leidos.PantallaLeidos
import com.example.appdummy.screens.listado.LibrosViewModel
import com.example.appdummy.screens.listado.PantallaListado
import com.example.appdummy.screens.permisos.PantallaGestionPermisos
import com.example.appdummy.screens.detalle.PantallaDetalle
import com.example.appdummy.screens.nuevo.PantallaNuevoLibro

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    val librosViewModel: LibrosViewModel = viewModel(
        factory = LibrosViewModel.Factory
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val destinoActual = navBackStackEntry?.destination

    val mostrarBottomBar = itemsNavegacionPrincipal.any { item ->
        destinoActual?.hierarchy?.any {
            it.hasRoute(item.ruta::class)
        } == true
    }

    Scaffold(
        bottomBar = {
            if (mostrarBottomBar) {
                AppDummyBottomBar(
                    destinoActual = destinoActual,
                    onSeleccionarItem = { ruta ->
                        navController.navigate(ruta) {
                            popUpTo<Listado> {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Inicio,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable<Inicio> {
                PantallaBienvenida(
                    onEntrar = {
                        navController.navigate(Listado) {
                            popUpTo<Inicio> {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable<Listado> {
                PantallaListado(
                    viewModel = librosViewModel,
                    onNavegaADetalle = { id ->
                        navController.navigate(Detalle(id))
                    },
                    onNavegaAPermisos = {
                        navController.navigate(Permisos)
                    },
                    onNavegaANuevoLibro = {
                        navController.navigate(NuevoLibro)
                    }
                )
            }

            composable<Favoritos> {
                PantallaFavoritos(
                    viewModel = librosViewModel,
                    onNavegaADetalle = { id ->
                        navController.navigate(Detalle(id))
                    }
                )
            }

            composable<Leidos> {
                PantallaLeidos(
                    viewModel = librosViewModel,
                    onNavegaADetalle = { id ->
                        navController.navigate(Detalle(id))
                    }
                )
            }

            composable<Detalle> {
                PantallaDetalle(
                    onVolver = {
                        navController.navigateUp()
                    }
                )
            }

            composable<Permisos> {
                PantallaGestionPermisos(
                    onVolver = {
                        navController.navigateUp()
                    }
                )
            }

            composable<NuevoLibro> {
                PantallaNuevoLibro(
                    onGuardado = {
                        navController.navigateUp()
                    },
                    onCancelar = {
                        navController.navigateUp()
                    }
                )
            }
        }
    }
}

