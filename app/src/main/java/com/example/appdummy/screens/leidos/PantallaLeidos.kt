package com.example.appdummy.screens.leidos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import com.example.appdummy.screens.listado.LibrosViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.material3.Scaffold
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appdummy.screens.listado.ItemLibro
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.example.appdummy.screens.listado.LibrosEvento
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLeidos(
    viewModel: LibrosViewModel,
    onNavegaADetalle: (String) -> Unit
) {
    val librosLeidos by viewModel.librosLeidos.collectAsStateWithLifecycle()


    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                is LibrosEvento.MostrarSnackbar -> {
                    snackbarHostState.showSnackbar(evento.mensaje)
                }
            }
        }
    }
    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Libros leídos")
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            if (librosLeidos.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Todavía no tienes libros leídos",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Marca libros como leídos para verlos aquí.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else
            Text("Tienes ${librosLeidos.size} libros leídos")
            LazyVerticalGrid(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp),
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(librosLeidos) { libro ->
                    ItemLibro(
                        libro = libro,
                        onToggleLeido = { _ ->
                            viewModel.toggleLeido(libro)
                        },
                        onToggleFavorito = { _ ->
                            viewModel.toggleFavorito(libro)
                        },
                        onClick = {
                            onNavegaADetalle(libro.id)
                        }
                    )
                }
            }
        }
    }
}