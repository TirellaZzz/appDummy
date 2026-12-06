package com.example.appdummy.data.datasource.local

import androidx.room.Dao
import com.example.appdummy.data.model.Libro
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Upsert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Transaction

@Dao
interface LibrosDao {

    @Query("SELECT * FROM libros ORDER BY year DESC")
    fun observarTodos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE esFavorito = 1 ORDER BY titulo ASC")
    fun observarFavoritos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE titulo LIKE '%' || :busqueda || '%' ORDER BY year DESC")
    fun observarPorTitulo(busqueda: String): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE id = :id")
    fun observarPorId(id: String): Flow<Libro?>

    @Query("SELECT * FROM libros WHERE id = :id")
    suspend fun obtenerPorId(id: String): Libro?

    @Query("SELECT DISTINCT autor FROM libros ORDER BY autor ASC")
    suspend fun obtenerAutores(): List<String>?

    @Query("""
        SELECT * FROM libros
        WHERE isbn != '' AND actualizado_en < :anteriorA
        ORDER BY actualizado_en ASC
        LIMIT :maximo
    """)
    suspend fun obtenerCaducados(
        anteriorA: Long,
        maximo: Int
    ): List<Libro>

    @Query("""
        SELECT MAX(actualizado_en) FROM libros
    """)
    fun observarUltimaSincronizacion(): Flow<Long?>

    @Query("UPDATE libros SET actualizado_en = :instante WHERE id = :id")
    suspend fun marcarComprobado(id: String, instante: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarIgnorando(libros: List<Libro>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarReemplazando(libro: Libro)

    @Upsert
    suspend fun upsert(libro: Libro)

    @Update
    suspend fun actualizar(libro: Libro)

    @Delete
    suspend fun eliminar(libro: Libro)

    @Query("""
        UPDATE libros SET
            titulo = :titulo,
            autor = :autor,
            year = :year,
            isbn = :isbn,
            cover = :cover,
            actualizado_en = :actualizadoEn
        WHERE id = :id
    """)
    suspend fun actualizarDesdeRed(
        id: String,
        titulo: String,
        autor: String,
        year: Int?,
        isbn: String,
        cover: String,
        actualizadoEn: Long
    )

    @Query("UPDATE libros SET esFavorito = NOT esFavorito WHERE id = :id")
    suspend fun toggleFavorito(id: String)

    @Query("UPDATE libros SET leido = NOT leido WHERE id = :id")
    suspend fun toggleLeido(id: String)

    @Transaction
    suspend fun upsertConservandoFavorito(
        libros: List<Libro>,
        instante: Long
    ) {
        val resultados = insertarIgnorando(libros)

        libros.forEachIndexed { index, libro ->
            if (resultados[index] == -1L) {
                actualizarDesdeRed(
                    id = libro.id,
                    titulo = libro.titulo,
                    autor = libro.autor,
                    year = libro.year,
                    isbn = libro.isbn,
                    cover = libro.cover,
                    actualizadoEn = instante
                )
            }
        }
    }
}