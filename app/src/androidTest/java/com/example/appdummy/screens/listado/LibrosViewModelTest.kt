package com.example.appdummy.screens.listado

import com.example.appdummy.data.datasource.local.AppDatabase
import com.example.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.runner.RunWith
import kotlinx.coroutines.runBlocking
import com.example.appdummy.data.model.Libro
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.appdummy.data.datasource.local.LocalDataSource
import com.example.appdummy.data.datasource.remote.RemoteDataSource
import com.example.appdummy.data.datasource.remote.OpenLibraryApiService
import com.example.appdummy.data.datasource.remote.dto.BusquedaResponseDto
import com.example.appdummy.utils.ObservadorConectividad

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalCoroutinesApi::class)
class LibrosViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var database: AppDatabase
    private lateinit var repository: LibrosRepository

    val fakeApiService = object : OpenLibraryApiService {

        override suspend fun buscarPorTitulo(
            titulo: String,
            campos: String,
            limite: Int,
            pagina: Int
        ): BusquedaResponseDto {
            return BusquedaResponseDto(docs = emptyList())
        }

        override suspend fun buscar(
            consulta: String,
            campos: String,
            limite: Int,
            pagina: Int
        ): BusquedaResponseDto {
            return BusquedaResponseDto(docs = emptyList())
        }
    }

    private lateinit var viewModel: LibrosViewModel

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        val dao = database.libroDao()
        val localDataSource = LocalDataSource(dao)
        val remoteDataSource = RemoteDataSource(fakeApiService)

        repository = LibrosRepository(localDataSource, remoteDataSource)

        runBlocking {
            dao.upsert(
                Libro(
                    id = "1",
                    titulo = "Proyecto Hail Mary",
                    autor = "Andy Weir",
                    year = 2021,
                    isbn = "9788418037016",
                    cover = "",
                    esFavorito = false,
                    leido = false
                )
            )
        }

        val context = ApplicationProvider.getApplicationContext<Context>()

        val observadorConectividad = ObservadorConectividad(context)

        viewModel = LibrosViewModel(
            repository = repository,
            observadorConectividad = observadorConectividad
        )
    }

    @After
    fun cerrarBaseDeDatos() {
        database.close()
    }

    @Test
    fun estadoPasaAExitoAlCargarLosLibros() = runTest {

        val estado = viewModel.uiState.first {
            it is LibrosUiState.Exito
        }

        assertTrue(
            "El estado debe ser Exito",
            estado is LibrosUiState.Exito
        )

        assertTrue(
            (estado as LibrosUiState.Exito).libros.isNotEmpty()
        )
    }

    @Test
    fun toggleFavoritoInvierteElFavoritoDelLibro() = runTest {
        val estadoInicial = viewModel.uiState.first {
            it is LibrosUiState.Exito
        } as LibrosUiState.Exito

        val libro = estadoInicial.libros.first()

        assertFalse(libro.esFavorito)

        viewModel.toggleFavorito(libro)

        val estadoActualizado = viewModel.uiState.value

        assertTrue(estadoActualizado is LibrosUiState.Exito)

        val libroModificado = (estadoActualizado as LibrosUiState.Exito)
            .libros.first { it.id == libro.id }

        assertTrue(libroModificado.esFavorito)
    }
}
