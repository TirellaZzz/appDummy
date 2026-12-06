package com.example.appdummy.data.datasource.remote

import com.example.appdummy.data.datasource.remote.dto.BusquedaResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApiService {

    // Búsqueda por título
    @GET("search.json")
    suspend fun buscarPorTitulo(
        @Query("title") titulo: String,
        @Query("fields") campos: String = OpenLibrary.CAMPOS,
        @Query("limit") limite: Int = 10,
        @Query("page") pagina: Int = 1
    ): BusquedaResponseDto

    // Búsqueda genérica (por ejemplo, mediante ISBN)
    @GET("search.json")
    suspend fun buscar(
        @Query("q") consulta: String,
        @Query("fields") campos: String = OpenLibrary.CAMPOS,
        @Query("limit") limite: Int = 10,
        @Query("page") pagina: Int = 1
    ): BusquedaResponseDto
}