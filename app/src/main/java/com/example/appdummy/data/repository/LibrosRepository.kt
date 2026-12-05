package com.example.appdummy.data.repository

import com.example.appdummy.data.datasource.local.LocalDataSource
import com.example.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

class LibrosRepository(
    private val localDataSource: LocalDataSource
) {

    fun observarLibros(): Flow<List<Libro>> =
        localDataSource.observarTodos()

    fun observarFavoritos(): Flow<List<Libro>> =
        localDataSource.observarFavoritos()

    fun observarPorId(id: Int): Flow<Libro?> =
        localDataSource.observarPorId(id)

    suspend fun toggleFavorito(id: Int) =
        localDataSource.toggleFavorito(id)

    suspend fun insertarIgnorando(libros: List<Libro>) =
        localDataSource.insertarIgnorando(libros)

    suspend fun obtenerAutores(): List<String>? =
        localDataSource.obtenerAutores()

    suspend fun obtenerPorId(id: Int): Libro? =
        localDataSource.obtenerPorId(id)
}