package com.example.appdummy.data.repository

import com.example.appdummy.data.datasource.local.LocalDataSource
import com.example.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow
import com.example.appdummy.data.datasource.remote.RemoteDataSource
import retrofit2.HttpException
import java.io.IOException

class LibrosRepository(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource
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

    private suspend fun <T> ejecutarPeticion(
        bloque: suspend () -> T
    ): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: IOException) {
            Result.failure(Exception("Sin conexión a internet. Comprueba la red."))
        } catch (e: HttpException) {
            Result.failure(Exception(mensajeDeError(e.code())))
        }

    private fun mensajeDeError(codigo: Int): String = when (codigo) {
        403 -> "Acceso denegado: se ha superado el límite de peticiones."
        404 -> "Recurso no encontrado en Open Library."
        429 -> "Demasiadas peticiones. Inténtalo dentro de unos segundos."
        in 500..599 -> "Error del servidor de Open Library ($codigo)."
        else -> "Error HTTP $codigo"
    }

    suspend fun buscarEnApiPorTitulo(titulo: String): Result<List<Libro>> =
        ejecutarPeticion {
            remoteDataSource.buscarPorTitulo(titulo)
        }

    suspend fun buscarEnApiPorIsbn(isbn: String): Result<Libro?> =
        ejecutarPeticion {
            remoteDataSource.buscarPorIsbn(isbn)
        }

    suspend fun guardarLibro(libro: Libro) =
        localDataSource.guardar(libro)
}