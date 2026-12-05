package com.example.appdummy.screens.listado

import androidx.lifecycle.ViewModel
import com.example.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.appdummy.data.model.Libro
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import com.example.appdummy.AppDummyApplication

class LibrosViewModel (private val repository: LibrosRepository) : ViewModel(){
    private val _uiState = MutableStateFlow<LibrosUiState>(
        LibrosUiState.Cargando
    )
    val uiState: StateFlow<LibrosUiState> = _uiState.asStateFlow()

    private val _autores = MutableStateFlow<List<String>>(
        emptyList()
    )
    val autores: StateFlow<List<String>> = _autores.asStateFlow()

    private val _autorSeleccionado = MutableStateFlow(
        "Todos"
    )
    val autorSeleccionado: StateFlow<String> =
        _autorSeleccionado.asStateFlow()

    private val _eventos = MutableSharedFlow<LibrosEvento>(
        replay = 0,
        extraBufferCapacity = 1
    )

    val eventos: SharedFlow<LibrosEvento> = _eventos.asSharedFlow()

    private val _busqueda = MutableStateFlow(
        ""
    )
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    init {
        cargarLibros()
        cargarAutores()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ) as AppDummyApplication

                LibrosViewModel(
                    repository = application.container.librosRepository
                )
            }
        }
    }

    val librosFiltrados: List<Libro>
        get() {
            val estado = _uiState.value

            if (estado !is LibrosUiState.Exito) {
                return emptyList()
            }

            return estado.libros.filter { libro ->
                val coincideBusqueda =
                    libro.titulo.contains(_busqueda.value, ignoreCase = true) ||
                            libro.autor.contains(_busqueda.value, ignoreCase = true)

                val coincideAutor =
                    _autorSeleccionado.value == "Todos" ||
                            libro.autor == _autorSeleccionado.value

                coincideBusqueda && coincideAutor
            }
        }

    private fun cargarLibros() {
        viewModelScope.launch {
            try {
                repository.observarLibros().collect { libros ->
                    _uiState.value = LibrosUiState.Exito(libros)
                }
            } catch (e: Exception) {
                _uiState.value = LibrosUiState.Error(
                    e.message ?: "Error al cargar los libros"
                )
            }
        }
    }

    private fun cargarAutores() {
        viewModelScope.launch {
            try {
                _autores.value = repository.obtenerAutores() ?: emptyList()
            } catch (e: Exception) {
                _autores.value = emptyList()
            }
        }
    }

    fun seleccionarAutor(autor: String) {
        _autorSeleccionado.value = autor
    }

    fun actualizarBusqueda(texto: String) {
        _busqueda.value = texto
    }

    fun toggleFavorito(libro: Libro) {
        val estado = _uiState.value

        if (estado is LibrosUiState.Exito) {

            val libroActual = estado.libros.find { it.id == libro.id }
                ?: return

            val nuevoEstado = !libroActual.esFavorito

            val librosActualizados = estado.libros.map { libroExistente ->
                if (libroExistente.id == libro.id) {
                    libroExistente.copy(esFavorito = nuevoEstado)
                } else {
                    libroExistente
                }
            }

            _uiState.value = LibrosUiState.Exito(librosActualizados)

            val mensaje = if (nuevoEstado) {
                "\"${libroActual.titulo}\" añadido a favoritos"
            } else {
                "\"${libroActual.titulo}\" eliminado de favoritos"
            }

            viewModelScope.launch {
                _eventos.emit(LibrosEvento.MostrarSnackbar(mensaje))
            }
        }
    }

    fun toggleLeido(libro: Libro) {
        val estado = _uiState.value

        if (estado is LibrosUiState.Exito) {

            val libroActual = estado.libros.find { it.id == libro.id }
                ?: return

            val nuevoEstado = !libroActual.leido

            val librosActualizados = estado.libros.map { libroExistente ->
                if (libroExistente.id == libro.id) {
                    libroExistente.copy(leido = nuevoEstado)
                } else {
                    libroExistente
                }
            }

            _uiState.value = LibrosUiState.Exito(librosActualizados)

            val mensaje = if (nuevoEstado) {
                "\"${libroActual.titulo}\" marcado como leído"
            } else {
                "\"${libroActual.titulo}\" marcado como no leído"
            }

            viewModelScope.launch {
                _eventos.emit(LibrosEvento.MostrarSnackbar(mensaje))
            }
        }
    }
}