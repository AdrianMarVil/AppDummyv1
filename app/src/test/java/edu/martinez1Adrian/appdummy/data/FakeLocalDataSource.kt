package edu.martinez1Adrian.appdummy.data

import edu.martinez1Adrian.appdummy.data.datasource.local.LibrosDao
import edu.martinez1Adrian.appdummy.data.datasource.local.LocalDataSource
import edu.martinez1Adrian.appdummy.data.model.Libro
import edu.martinez1Adrian.appdummy.data.model.RecuentoPorGrupo
import edu.martinez1Adrian.appdummy.data.model.librosIniciales
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * LocalDataSource en memoria para los tests de JVM (sin Room ni Android).
 * Guarda los libros en una lista y publica cada cambio en un MutableStateFlow,
 * que vuelve a emitir igual que haría Room al cambiar la tabla.
 */
class FakeLocalDataSource(
    iniciales: List<Libro> = librosIniciales
) : LocalDataSource(
    // El DAO no se usa: todas las funciones que llaman los tests están sobrescritas abajo
    dao = object : LibrosDao {
        override fun observarTodos(): Flow<List<Libro>> = flowOf(emptyList())
        override fun observarFavoritos(): Flow<List<Libro>> = flowOf(emptyList())
        override fun observarPorTitulo(busqueda: String): Flow<List<Libro>> = flowOf(emptyList())
        override fun observarPorId(id: String): Flow<Libro?> = flowOf(null)
        override fun recuentoPorDecada(): Flow<List<RecuentoPorGrupo>> = flowOf(emptyList())
        override fun recuentoPorEstado(): Flow<List<RecuentoPorGrupo>> = flowOf(emptyList())
        override suspend fun obtenerPorId(id: String): Libro? = null
        override suspend fun obtenerAutores(): List<String>? = null
        override suspend fun insertarIgnorando(libros: List<Libro>): List<Long> = emptyList()
        override suspend fun upsert(libro: Libro) {}
        override suspend fun actualizarDesdeRed(
            id: String, titulo: String, autor: String, year: Int?, isbn: String, cover: String?,
            actualizadoEn: Long
        ) {}
        override suspend fun obtenerCaducados(anteriorA: Long, maximo: Int): List<Libro> = emptyList()
        override fun observarUltimaSincronizacion(): Flow<Long?> = flowOf(null)
        override suspend fun marcarComprobado(id: String, instante: Long) {}
        override suspend fun toggleFavorito(id: String) {}
        override suspend fun toggleLeido(id: String) {}
    }
) {
    private val librosEnMemoria = iniciales.toMutableList()
    private val _flow = MutableStateFlow(librosEnMemoria.toList())

    private fun publicar() {
        _flow.value = librosEnMemoria.toList()
    }

    // Mismo orden que las consultas del DAO
    override fun observarTodos(): Flow<List<Libro>> =
        _flow.asStateFlow().map { libros -> libros.sortedByDescending { it.year } }

    override fun observarFavoritos(): Flow<List<Libro>> =
        _flow.asStateFlow().map { libros -> libros.filter { it.esFavorito }.sortedBy { it.titulo } }

    // Cuántas consultas por título se han abierto: sirve para comprobar el debounce del listado
    var consultasPorTitulo = 0
        private set

    override fun observarPorTitulo(busqueda: String): Flow<List<Libro>> =
        observarTodos().also { consultasPorTitulo++ }.map { libros -> libros.filter { it.titulo.contains(busqueda, ignoreCase = true) } }

    override fun observarPorId(id: String): Flow<Libro?> =
        _flow.asStateFlow().map { libros -> libros.find { it.id == id } }

    override suspend fun obtenerPorId(id: String): Libro? = librosEnMemoria.find { it.id == id }

    override suspend fun obtenerAutores(): List<String> = librosEnMemoria.map { it.autor }.distinct().sorted()

    override suspend fun insertarIgnorando(libros: List<Libro>) {
        val nuevos = libros.filter { nuevo -> librosEnMemoria.none { it.id == nuevo.id } }
        librosEnMemoria.addAll(nuevos)
        publicar()
    }

    override suspend fun guardar(libro: Libro) {
        librosEnMemoria.removeAll { it.id == libro.id }
        librosEnMemoria.add(libro)
        publicar()
    }

    override suspend fun toggleFavorito(id: String) {
        val indice = librosEnMemoria.indexOfFirst { it.id == id }
        if (indice == -1) return
        librosEnMemoria[indice] = librosEnMemoria[indice].let { it.copy(esFavorito = !it.esFavorito) }
        publicar()
    }

    override suspend fun toggleLeido(id: String) {
        val indice = librosEnMemoria.indexOfFirst { it.id == id }
        if (indice == -1) return
        librosEnMemoria[indice] = librosEnMemoria[indice].let { it.copy(leido = !it.leido) }
        publicar()
    }

    // --- Estadísticas: mismas reglas que las consultas del DAO ---

    // Sin año o año <= 0 no cuenta; agrupa por década y ordena de más antigua a más reciente
    override fun recuentoPorDecada(): Flow<List<RecuentoPorGrupo>> =
        _flow.asStateFlow().map { libros ->
            libros
                .mapNotNull { it.year }
                .filter { it > 0 }
                .groupBy { it / 10 }
                .toSortedMap()
                .map { (decada, años) -> RecuentoPorGrupo("${decada * 10}s", años.size) }
        }

    // Siempre tres barras, en el mismo orden que el UNION ALL (aunque alguna valga 0)
    override fun recuentoPorEstado(): Flow<List<RecuentoPorGrupo>> =
        _flow.asStateFlow().map { libros ->
            listOf(
                RecuentoPorGrupo("Leídos", libros.count { it.leido }),
                RecuentoPorGrupo("Pendientes", libros.count { !it.leido }),
                RecuentoPorGrupo("Favoritos", libros.count { it.esFavorito })
            )
        }

    // --- Sincronización: mismas reglas que las consultas del DAO ---

    override suspend fun obtenerCaducados(anteriorA: Long, maximo: Int): List<Libro> =
        librosEnMemoria
            .filter { it.isbn.isNotEmpty() && it.actualizadoEn < anteriorA }
            .sortedBy { it.actualizadoEn }
            .take(maximo)

    override fun observarUltimaSincronizacion(): Flow<Long?> =
        _flow.asStateFlow().map { libros -> libros.maxOfOrNull { it.actualizadoEn } }

    override suspend fun marcarComprobado(id: String, instante: Long) {
        val indice = librosEnMemoria.indexOfFirst { it.id == id }
        if (indice == -1) return
        librosEnMemoria[indice] = librosEnMemoria[indice].copy(actualizadoEn = instante)
        publicar()
    }

    // Como el UPDATE del DAO: cambia sólo los datos de la red y conserva favorito y leído
    override suspend fun refrescarDesdeRed(id: String, datos: Libro, instante: Long) {
        val indice = librosEnMemoria.indexOfFirst { it.id == id }
        if (indice == -1) return
        librosEnMemoria[indice] = librosEnMemoria[indice].copy(
            titulo = datos.titulo,
            autor = datos.autor,
            year = datos.year,
            isbn = datos.isbn,
            cover = datos.cover,
            actualizadoEn = instante
        )
        publicar()
    }
}
