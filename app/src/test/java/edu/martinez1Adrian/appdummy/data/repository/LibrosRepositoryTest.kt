package edu.martinez1Adrian.appdummy.data.repository

import edu.martinez1Adrian.appdummy.data.FakeLocalDataSource
import edu.martinez1Adrian.appdummy.data.FakeRemoteDataSource
import edu.martinez1Adrian.appdummy.data.model.Libro
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LibrosRepositoryTest {

    // Libro guardado por el usuario: favorito y leído, nunca sincronizado
    private val local = Libro(
        id = "/local/1",
        titulo = "Titulo mal escrito",
        autor = "Autor",
        year = null,
        isbn = "9780451524935",
        esFavorito = true,
        leido = true
    )

    // Lo que devuelve Open Library para ese ISBN (con otro id, el de la API)
    private val remoto = Libro(
        id = "/works/OL1168083W",
        titulo = "1984",
        autor = "George Orwell",
        year = 1949,
        isbn = "9780451524935",
        cover = "https://covers.openlibrary.org/b/id/1-L.jpg?default=false"
    )

    @Test
    fun `sincronizar actualiza los datos de la red y conserva favorito, leido e id local`() = runTest {
        val localDs = FakeLocalDataSource(iniciales = listOf(local))
        val repository = LibrosRepository(localDs, FakeRemoteDataSource(librosRemotos = listOf(remoto)))

        val resultado = repository.sincronizarBiblioteca()

        assertEquals(ResultadoSincronizacion(actualizados = 1), resultado)
        val guardado = repository.observarPorId("/local/1").first()
        assertNotNull(guardado)
        guardado!!
        assertEquals("1984", guardado.titulo)
        assertEquals(1949, guardado.year)
        assertTrue(guardado.esFavorito)
        assertTrue(guardado.leido)
        assertTrue(guardado.actualizadoEn > 0L)
    }

    @Test
    fun `un ISBN que la API no conoce cuenta como sin cambios y se marca comprobado`() = runTest {
        val repository = LibrosRepository(FakeLocalDataSource(iniciales = listOf(local)), FakeRemoteDataSource())

        val resultado = repository.sincronizarBiblioteca()

        assertEquals(1, resultado.sinCambios)
        assertEquals("Titulo mal escrito", repository.observarPorId("/local/1").first()!!.titulo)
        assertTrue(repository.observarPorId("/local/1").first()!!.actualizadoEn > 0L)
    }

    @Test
    fun `los libros recien comprobados no se vuelven a pedir salvo si se fuerza`() = runTest {
        val remotoDs = FakeRemoteDataSource(librosRemotos = listOf(remoto))
        val repository = LibrosRepository(FakeLocalDataSource(iniciales = listOf(local)), remotoDs)

        repository.sincronizarBiblioteca()
        val segunda = repository.sincronizarBiblioteca(forzar = false)
        assertEquals(0, segunda.comprobados)
        assertEquals(1, remotoDs.busquedasPorIsbn)

        // forzar usa "ahora" como límite: se deja pasar algún milisegundo real
        Thread.sleep(5)
        repository.sincronizarBiblioteca(forzar = true)
        assertEquals(2, remotoDs.busquedasPorIsbn)
    }

    @Test
    fun `sin ISBN el libro no se sincroniza`() = runTest {
        val remotoDs = FakeRemoteDataSource(librosRemotos = listOf(remoto))
        val repository = LibrosRepository(
            FakeLocalDataSource(iniciales = listOf(local.copy(isbn = ""))),
            remotoDs
        )

        assertEquals(ResultadoSincronizacion(), repository.sincronizarBiblioteca(forzar = true))
        assertEquals(0, remotoDs.busquedasPorIsbn)
    }

    @Test
    fun `al fallar la red se detiene, informa del error y no toca Room`() = runTest {
        val libros = listOf(local, local.copy(id = "/local/2"))
        val remotoDs = FakeRemoteDataSource(debeFallar = true)
        val repository = LibrosRepository(FakeLocalDataSource(iniciales = libros), remotoDs)

        val resultado = repository.sincronizarBiblioteca()

        assertTrue(resultado.haFallado)
        assertEquals("Sin conexión a internet. Comprueba la red.", resultado.error)
        assertEquals(1, remotoDs.busquedasPorIsbn) // no insiste con el segundo libro
        assertFalse(repository.observarLibros().first().any { it.actualizadoEn > 0L })
    }
}
