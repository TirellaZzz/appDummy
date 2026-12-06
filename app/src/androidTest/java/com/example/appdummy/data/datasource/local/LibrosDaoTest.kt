package com.example.appdummy.data.datasource.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import com.example.appdummy.data.model.Libro
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

@RunWith(AndroidJUnit4::class)
class LibrosDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: LibrosDao

    @Before
    fun crearBaseDeDatos() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        dao = database.libroDao()
    }

    @After
    fun cerrarBaseDeDatos() {
        database.close()
    }

    @Test
    fun insertarYRecuperarLibro() = runTest {
        val libro = Libro(
            id = 550,
            titulo = "Proyecto Hail Mary",
            autor = "Andy Weir",
            year = 2021,
            isbn = "9788418037016",
            cover = "https://covers.openlibrary.org/b/isbn/9788418037016-L.jpg"
        )

        dao.upsert(libro)

        val resultado = dao.obtenerPorId(550)

        assertEquals("Proyecto Hail Mary", resultado?.titulo)
        assertFalse(resultado!!.esFavorito)
    }

    @Test
    fun pruebaInstrumentacion() {
        assertEquals(2, 1 + 1)
    }

}