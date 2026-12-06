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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import com.example.appdummy.data.repository.ResultadoSincronizacion
import com.example.appdummy.utils.ObservadorConectividad


class LibrosViewModel(
    private val repository: LibrosRepository,
    private val observadorConectividad: ObservadorConectividad
) : ViewModel() {
    val uiState: StateFlow<LibrosUiState> =
        repository.observarLibros()
            .map<List<Libro>, LibrosUiState> {
                LibrosUiState.Exito(it)
            }
            .catch { error ->
                emit(
                    LibrosUiState.Error(
                        error.message ?: "Error"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = LibrosUiState.Cargando
            )

    val librosFavoritos: StateFlow<List<Libro>> =
        repository.observarFavoritos()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val librosLeidos: StateFlow<List<Libro>> =
        repository.observarLibros()
            .map { libros ->
                libros.filter { it.leido }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    private val _sincronizando = MutableStateFlow(false)

    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    val hayConexion: StateFlow<Boolean> =
        observadorConectividad.hayConexion
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = true
            )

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
        cargarLibrosIniciales()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ) as AppDummyApplication

                LibrosViewModel(
                    repository = application.container.librosRepository,
                    observadorConectividad = application.container.observadorConectividad
                )
            }
        }
    }

    val librosFiltrados: List<Libro>
        get() {
            val estado = uiState.value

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

    fun cargarLibrosIniciales() {
        viewModelScope.launch {
            try {
                val libros = repository.getLibros()
                repository.insertarIgnorando(libros)
                cargarAutores()
                sincronizar()
            } catch (e: Exception) {
                _eventos.tryEmit(
                    LibrosEvento.MostrarSnackbar(
                        e.message ?: "Error al cargar los libros"
                    )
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

    fun sincronizar(forzar: Boolean = false) {
        if (_sincronizando.value) return

        viewModelScope.launch {
            _sincronizando.value = true

            try {
                val resultado = repository.sincronizarBiblioteca(forzar)

                if (forzar || resultado.comprobados > 0 || resultado.haFallado) {
                    _eventos.emit(
                        LibrosEvento.MostrarSnackbar(mensajeDe(resultado))
                    )
                }
            } catch (e: Exception) {
                _eventos.emit(
                    LibrosEvento.MostrarSnackbar(
                        e.message ?: "Error al sincronizar la biblioteca"
                    )
                )
            } finally {
                _sincronizando.value = false
            }
        }
    }

    private fun mensajeDe(resultado: ResultadoSincronizacion): String = when {
        resultado.haFallado ->
            resultado.error ?: "No se ha podido sincronizar."

        resultado.comprobados == 0 ->
            "La biblioteca ya está actualizada."

        resultado.actualizados == 0 ->
            "Comprobados ${resultado.comprobados} libros, sin cambios."

        else ->
            "Actualizados ${resultado.actualizados} de ${resultado.comprobados} libros."
    }

    fun seleccionarAutor(autor: String) {
        _autorSeleccionado.value = autor
    }

    fun actualizarBusqueda(texto: String) {
        _busqueda.value = texto
    }

    fun toggleFavorito(libro: Libro) {
        viewModelScope.launch {
            try {
                repository.toggleFavorito(libro.id)

                val mensaje = if (!libro.esFavorito) {
                    "\"${libro.titulo}\" añadido a favoritos"
                } else {
                    "\"${libro.titulo}\" eliminado de favoritos"
                }

                _eventos.emit(LibrosEvento.MostrarSnackbar(mensaje))

            } catch (e: Exception) {
                _eventos.emit(
                    LibrosEvento.MostrarSnackbar(
                        "No se pudo actualizar el favorito"
                    )
                )
            }
        }
    }

    fun toggleLeido(libro: Libro) {
        viewModelScope.launch {
            try {
                repository.toggleLeido(libro.id)

                val mensaje = if (!libro.leido) {
                    "\"${libro.titulo}\" marcado como leído"
                } else {
                    "\"${libro.titulo}\" marcado como no leído"
                }

                _eventos.emit(LibrosEvento.MostrarSnackbar(mensaje))

            } catch (e: Exception) {
                _eventos.emit(
                    LibrosEvento.MostrarSnackbar(
                        "No se pudo actualizar el estado de lectura"
                    )
                )
            }
        }
    }
}