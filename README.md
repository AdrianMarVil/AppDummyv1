# AppDummy v2 — G-APPDUMMY-V2

Adrián Martínez Villalba · NIA 10699924

## Qué hace

Biblioteca personal en Jetpack Compose. Tras una pantalla de bienvenida, muestra un catálogo de libros con búsqueda por título, filtro por autor y marcas de favorito y leído; cada libro abre su ficha de detalle. Una barra inferior alterna entre el catálogo y los favoritos, y desde la barra superior se gestiona el permiso de cámara. Al marcar un favorito aparece un Snackbar.

## Arquitectura

```
UI (Pantalla* + Contenido*)  →  eventos  →  ViewModel  →  LibrosRepository
UI  ←  StateFlow<UiState> / SharedFlow<Evento>  ←  ViewModel  ←  StateFlow<List<Libro>>
```

- `Libro` (data/model): modelo inmutable del libro.
- `LibrosRepository` (data/repository): única fuente de verdad; datos estáticos en un `StateFlow`, con un retardo simulado de 1 s.
- `AppDummyApplication`: crea una sola instancia del repositorio, que las Factory de los ViewModel obtienen con `APPLICATION_KEY`.
- `LibrosViewModel` + `LibrosUiState` (Cargando/Exito/Error) + `LibrosEvento`: búsqueda, filtro, favorito, leído y el Snackbar.
- `DetalleViewModel` + `DetalleUiState` (Cargando/Exito/NoEncontrado): lee el `id` de la ruta con `SavedStateHandle`.
- `FavoritosViewModel` + `FavoritosUiState` (Cargando/Vacio/ConFavoritos): filtra los favoritos del repositorio.

## Grafo de navegación

| Destino | Argumentos | Cómo se llega |
|---|---|---|
| `Inicio` (inicial) | — | Al abrir la app |
| `Listado` | — | Entrar (`popUpTo(Inicio) { inclusive = true }`) o pestaña |
| `Favoritos` | — | Pestaña de la barra inferior |
| `Detalle` | `id: Int` | Tocar un libro: `navigate(Detalle(id))`; se vuelve con `navigateUp()` |
| `Permisos` | — | Icono de cámara de la TopAppBar del listado |

Las pestañas navegan con `popUpTo(Listado) { saveState = true }`, `launchSingleTop` y `restoreState`, así que la pila nunca crece al cambiar de pestaña y el scroll se conserva. Como `Inicio` sale de la pila, Atrás desde el listado cierra la app.

## Dependencias añadidas

| Librería | Para qué |
|---|---|
| `lifecycle-viewmodel-compose` | `viewModel()` y `viewModelFactory` en Compose |
| `lifecycle-runtime-compose` | `collectAsStateWithLifecycle()` y `repeatOnLifecycle` |
| `navigation-compose` | `NavHost`, rutas tipadas y `SavedStateHandle.toRoute()` |
| Plugin `kotlin-serialization` + `kotlinx-serialization-json` | Rutas `@Serializable` |
| `kotlinx-coroutines-test` | `runTest` y `advanceUntilIdle()` en los tests |

## Decisiones propias

1. **Repositorio con `StateFlow` compartido.** Listado, detalle y favoritos observan el mismo flujo, así que un favorito marcado en una pantalla se ve al momento en las demás sin pasar datos entre ellas.
2. **`popUpTo(Listado)` en la barra inferior en vez del destino inicial del grafo.** `Inicio` ya no está en la pila, así que `findStartDestination()` no haría nada y las pantallas se acumularían.
3. **Pantallas divididas en `Pantalla*` (con ViewModel) y `Contenido*` (sin estado).** Las `@Preview` funcionan sin ViewModel ni navegación y la UI se prueba con datos fijos.

## Limitaciones conocidas

- No hay persistencia: favoritos y leídos se pierden al cerrar la app (con más tiempo usaría Room o DataStore).
- En horizontal, el buscador y los filtros dejan poco espacio a la cuadrícula.
- `DetalleViewModel` no tiene tests: `toRoute()` necesita Android y haría falta Robolectric.
- Las portadas dependen de URLs externas; si fallan, la tarjeta se queda sin imagen.
