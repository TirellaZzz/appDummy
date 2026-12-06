package com.example.appdummy.data.repository

import com.example.appdummy.data.datasource.local.LocalDataSource
import com.example.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

class LibrosRepository(
    private val localDataSource: LocalDataSource
) {

    private val librosIniciales = listOf(
        Libro(
            id = "1",
            titulo = "Proyecto Hail Mary",
            autor = "Andy Weir",
            year = 2021,
            isbn = "9788418037016",
            cover = "https://covers.openlibrary.org/b/isbn/9788418037016-L.jpg",
            esFavorito = true
        ),
        Libro(
            id = "2",
            titulo = "Juego de tronos",
            autor = "George R.R. Martin",
            year = 1996,
            isbn = "9780307951182",
            cover = "https://covers.openlibrary.org/b/isbn/9780307951182-L.jpg",
            esFavorito = true,
            leido = true
        ),
        Libro(
            id = "3",
            titulo = "Festín de cuervos",
            autor = "George R.R. Martin",
            year = 2005,
            isbn = "9780307951212",
            cover = "https://covers.openlibrary.org/b/isbn/9780307951212-L.jpg"
        ),
        Libro(
            id = "4",
            titulo = "Cementerio de animales",
            autor = "Stephen King",
            year = 1983,
            isbn = "9788401499845",
            cover = "https://covers.openlibrary.org/b/isbn/9788401499845-L.jpg",
            leido = true
        ),
        Libro(
            id = "5",
            titulo = "El juego de Ender",
            autor = "Orson Scott Card",
            year = 1985,
            isbn = "9788498720068",
            cover = "https://covers.openlibrary.org/b/isbn/9788498720068-L.jpg",
            leido = true
        )
    )

    fun getLibros(): List<Libro> {
        return librosIniciales
    }

    fun observarLibros(): Flow<List<Libro>> =
        localDataSource.observarTodos()

    fun observarFavoritos(): Flow<List<Libro>> =
        localDataSource.observarFavoritos()

    fun observarPorId(id: String): Flow<Libro?> =
        localDataSource.observarPorId(id)

    suspend fun toggleFavorito(id: String) =
        localDataSource.toggleFavorito(id)

    suspend fun toggleLeido(id: String) =
        localDataSource.toggleLeido(id)

    suspend fun insertarIgnorando(libros: List<Libro>) =
        localDataSource.insertarIgnorando(libros)

    suspend fun obtenerAutores(): List<String>? =
        localDataSource.obtenerAutores()

    suspend fun obtenerPorId(id: String): Libro? =
        localDataSource.obtenerPorId(id)
}