package com.example.appdummy.data.datasource.local

import com.example.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

class LocalDataSource(private val dao: LibrosDao) {
    // Consultas reactivas
    fun observarTodos(): Flow<List<Libro>> =
        dao.observarTodos()

    fun observarFavoritos(): Flow<List<Libro>> =
        dao.observarFavoritos()

    fun observarPorTitulo(busqueda: String): Flow<List<Libro>> =
        dao.observarPorTitulo(busqueda)

    fun observarPorId(id: String): Flow<Libro?> =
        dao.observarPorId(id)

    // Operaciones de escritura
    suspend fun upsertConservandoFavorito(
        libros: List<Libro>,
        instante: Long
    ) = dao.upsertConservandoFavorito(libros, instante)

    suspend fun obtenerCaducados(
        anteriorA: Long,
        maximo: Int
    ): List<Libro> =
        dao.obtenerCaducados(anteriorA, maximo)

    fun observarUltimaSincronizacion(): Flow<Long?> =
        dao.observarUltimaSincronizacion()

    suspend fun marcarComprobado(id: String, instante: Long) =
        dao.marcarComprobado(id, instante)

    suspend fun refrescarDesdeRed(id: String, datos: Libro, instante: Long) {
        val libroOriginal = dao.obtenerPorId(id)

        dao.actualizarDesdeRed(
            id = id,
            titulo = libroOriginal?.titulo ?: datos.titulo,
            autor = datos.autor,
            year = datos.year,
            isbn = datos.isbn,
            cover = datos.cover,
            actualizadoEn = instante
        )
    }

    suspend fun toggleFavorito(id: String) =
        dao.toggleFavorito(id)

    suspend fun toggleLeido(id: String) =
        dao.toggleLeido(id)

    suspend fun insertarIgnorando(libros: List<Libro>) =
        dao.insertarIgnorando(libros)

    // Consultas puntuales
    suspend fun obtenerAutores(): List<String>? =
        dao.obtenerAutores()

    suspend fun obtenerPorId(id: String): Libro? =
        dao.obtenerPorId(id)

    suspend fun guardar(libro: Libro) = dao.upsert(libro)
}