package com.example.appdummy.utils

object Isbn {

    // Elimina guiones y espacios
    fun normalizar(texto: String): String =
        texto.filter { it.isDigit() }

    fun esValido13(texto: String): Boolean {
        val digitos = normalizar(texto)

        if (digitos.length != 13) return false

        // Pesos alternos 1, 3, 1, 3...
        val suma = digitos.mapIndexed { indice, caracter ->
            (caracter - '0') * if (indice % 2 == 0) 1 else 3
        }.sum()

        return suma % 10 == 0
    }
}