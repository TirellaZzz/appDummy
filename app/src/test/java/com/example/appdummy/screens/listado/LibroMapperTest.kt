
package com.example.appdummy

import com.example.appdummy.data.datasource.remote.dto.LibroDto
import com.example.appdummy.data.datasource.remote.dto.toLibro
import com.example.appdummy.data.datasource.remote.dto.toLibros
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LibroMapperTest {

    @Test
    fun `descarta libros que no tienen identificador`() {
        val dto = LibroDto(
            key = null,
            title = "Libro sin identificador"
        )

        assertNull(dto.toLibro())
    }

    @Test
    fun `elige el ISBN de trece digitos`() {
        val dto = LibroDto(
            key = "/works/OL1W",
            title = "Project Hail Mary",
            isbn = listOf("0593135202", "9780593135204")
        )

        assertEquals("9780593135204", dto.toLibro()?.isbn)
    }

    @Test
    fun `combina los nombres de varios autores`() {
        val dto = LibroDto(
            key = "/works/OL2W",
            title = "Buenos presagios",
            authorName = listOf("Terry Pratchett", "Neil Gaiman")
        )

        assertEquals(
            "Terry Pratchett, Neil Gaiman",
            dto.toLibro()?.autor
        )
    }

    @Test
    fun `asigna autor desconocido cuando no hay autores`() {
        val dto = LibroDto(
            key = "/works/OL3W",
            title = "Anónimo"
        )

        assertEquals("Autor desconocido", dto.toLibro()?.autor)
    }

    @Test
    fun `genera la portada utilizando el ISBN si no hay coverId`() {
        val dto = LibroDto(
            key = "/works/OL4W",
            title = "Libro sin portada indexada",
            isbn = listOf("9788418037016"),
            coverId = null
        )

        assertTrue(
            dto.toLibro()?.cover?.contains("isbn/9788418037016") == true
        )
    }

    @Test
    fun `mantiene los campos locales con sus valores iniciales`() {
        val libro = LibroDto(
            key = "/works/OL5W",
            title = "Libro de prueba"
        ).toLibro()

        assertEquals(false, libro?.esFavorito)
        assertEquals(false, libro?.leido)
    }

    @Test
    fun `descarta los documentos incompletos de una lista`() {
        val documentos = listOf(
            LibroDto(key = "/works/OL6W", title = "Libro válido"),
            LibroDto(key = null, title = "Sin identificador"),
            LibroDto(key = "/works/OL7W", title = null)
        )

        assertEquals(1, documentos.toLibros().size)
    }
}
