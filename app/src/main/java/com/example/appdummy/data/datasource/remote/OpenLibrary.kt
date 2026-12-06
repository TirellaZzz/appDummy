package com.example.appdummy.data.datasource.remote

object OpenLibrary {

    const val BASE_URL = "https://openlibrary.org/"
    const val COVERS_URL = "https://covers.openlibrary.org/b/"

    // Campos que solicitaremos al servidor
    const val CAMPOS = "key,title,author_name,first_publish_year,isbn,cover_i"

    // Identifica la aplicación ante Open Library
    const val USER_AGENT = "AppDummy/1.0 (brianmeridatwitch@gmail.com)"

    // Carátula mediante el identificador de portada
    fun urlCaratulaPorId(coverId: Int?, tamanyo: String = "L"): String? =
        coverId?.let { "${COVERS_URL}id/$it-$tamanyo.jpg?default=false" }

    // Carátula mediante el ISBN
    fun urlCaratulaPorIsbn(isbn: String?, tamanyo: String = "L"): String? =
        isbn?.takeIf { it.isNotBlank() }
            ?.let { "${COVERS_URL}isbn/$it-$tamanyo.jpg?default=false" }
}