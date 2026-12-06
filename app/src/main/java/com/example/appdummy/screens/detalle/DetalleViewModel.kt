package com.example.appdummy.screens.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.appdummy.data.repository.LibrosRepository
import com.example.appdummy.navegacion.Detalle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.appdummy.AppDummyApplication

class DetalleViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: LibrosRepository
) : ViewModel() {
    private val libroId: String = savedStateHandle.toRoute<Detalle>().id

    private val _uiState = MutableStateFlow<DetalleUiState>(
        DetalleUiState.Cargando
    )

    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    init {
        cargarDetalle()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(
                    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                ) as AppDummyApplication

                DetalleViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = application.container.librosRepository
                )
            }
        }
    }

    private fun cargarDetalle() {
        viewModelScope.launch {
            repository.observarPorId(libroId).collect { libro ->
                _uiState.value = if (libro != null) {
                    DetalleUiState.Exito(libro)
                } else {
                    DetalleUiState.NoEncontrado
                }
            }
        }
    }
}