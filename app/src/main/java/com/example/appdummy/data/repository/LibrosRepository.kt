package com.example.appdummy.data.repository

import com.example.appdummy.data.datasource.local.LocalDataSource
import com.example.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow
import com.example.appdummy.data.datasource.remote.RemoteDataSource
import retrofit2.HttpException
import java.io.IOException
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds

class LibrosRepository(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource
) {

    companion object {
        // Un libro caduca después de 7 días.
        private val PERIODO_VALIDEZ = 7.days

        // Máximo de libros por sincronización.
        private const val MAXIMO_POR_SINCRONIZACION = 20

        // Pausa entre peticiones para respetar el límite de Open Library.
        private val PAUSA_ENTRE_PETICIONES = 1_100.milliseconds
    }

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

    fun observarPorTitulo(texto: String): Flow<List<Libro>> =
        localDataSource.observarPorTitulo(texto)

    fun observarUltimaSincronizacion(): Flow<Long?> =
        localDataSource.observarUltimaSincronizacion()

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


    suspend fun sincronizarBiblioteca(
        forzar: Boolean = false
    ): ResultadoSincronizacion {

        val ahora = System.currentTimeMillis()

        val limite = if (forzar) {
            ahora
        } else {
            ahora - PERIODO_VALIDEZ.inWholeMilliseconds
        }

        val pendientes = localDataSource.obtenerCaducados(
            limite,
            MAXIMO_POR_SINCRONIZACION
        )

        if (pendientes.isEmpty()) {
            return ResultadoSincronizacion()
        }

        var actualizados = 0
        var sinCambios = 0

        for ((indice, libro) in pendientes.withIndex()) {

            if (indice > 0) {
                delay(PAUSA_ENTRE_PETICIONES)
            }

            val remoto = ejecutarPeticion {
                remoteDataSource.buscarPorIsbn(libro.isbn)
            }.getOrElse { error ->
                return ResultadoSincronizacion(
                    actualizados,
                    sinCambios,
                    error.message
                )
            }

            val instante = System.currentTimeMillis()

            if (remoto == null) {
                localDataSource.marcarComprobado(
                    libro.id,
                    instante
                )
                sinCambios++
            } else {
                localDataSource.refrescarDesdeRed(
                    id = libro.id,
                    datos = remoto.copy(
                        isbn = remoto.isbn.ifBlank { libro.isbn }
                    ),
                    instante = instante
                )
                actualizados++
            }
        }

        return ResultadoSincronizacion(actualizados, sinCambios)
    }

    suspend fun guardarLibro(libro: Libro) =
        localDataSource.guardar(libro)
}