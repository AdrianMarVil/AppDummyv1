# AppDummy v3 — G-APPDUMMY-V3

Adrián Martínez Villalba · NIA 10699924

## Qué hace

Biblioteca personal offline-first. Los libros se guardan en Room y se ven aunque no haya conexión. Desde «Añadir libro» se busca en Open Library por título (con debounce de 500 ms) o por ISBN-13 validado. Al abrir la app, y al deslizar la lista hacia abajo, se refrescan los metadatos de los libros guardados sin perder las marcas de favorito y leído. Si no hay red, aparece un aviso y la lista sigue visible.

## Arquitectura

```
UI (Pantalla* / Contenido*) ⇄ ViewModel (StateFlow) → LibrosRepository ─┬→ LocalDataSource → LibrosDao → Room
                                     ↑ AppContainer (DI manual)         └→ RemoteDataSource → Retrofit → Open Library
```

- `Libro` + `LibrosDao` + `AppDatabase`: entidad, consultas (lecturas con `Flow`, escrituras `suspend`) y base de datos única.
- `LocalDataSource` / `RemoteDataSource`: únicas clases que conocen el DAO y la API; los DTO se convierten con `toLibro()`.
- `LibrosRepository`: Room como única fuente de verdad, red envuelta en `Result<T>` y `sincronizarBiblioteca()`, que devuelve un `ResultadoSincronizacion`.
- `AppContainer` / `DefaultAppContainer`: crea las piezas con `by lazy`, incluido el `OkHttpClient` que comparten Retrofit y Coil.
- `ObservadorConectividad`: convierte los callbacks de `ConnectivityManager` en un `Flow<Boolean>` con `callbackFlow`.
- `LibrosViewModel`: búsqueda en SQL (`debounce` 300 ms + `flatMapLatest`), sincronización y eventos del Snackbar.
- `NuevoLibroViewModel`, `DetalleViewModel`, `FavoritosViewModel`: formulario, ficha y favoritos sobre los `Flow` de Room.

## Dependencias añadidas

| Librería | Para qué |
|---|---|
| Room (`runtime`, `ktx`, `compiler`) + plugin KSP | Base de datos local; KSP genera el código del DAO |
| Retrofit + `converter-gson` + Gson | Peticiones a Open Library y JSON → DTO |
| OkHttp + `logging-interceptor` | Cliente HTTP compartido, cabecera User-Agent y log de las peticiones en debug |

## Permisos declarados

| Permiso | Por qué es necesario |
|---|---|
| `INTERNET` | Consultar Open Library y descargar las carátulas |
| `ACCESS_NETWORK_STATE` | Saber si hay red para mostrar el banner sin conexión |
| `CAMERA` | Pantalla de gestión de permisos heredada de la v2 (`required="false"`) |

## Base de datos

Tabla `libros`: `id` (PK), `titulo`, `autor`, `year`, `isbn`, `cover`, `es_favorito`, `leido` y `actualizado_en`, con índices en `titulo` y en `(autor, isbn)`. Va por la **versión 2**: la v1 no tenía ni `actualizado_en` ni los índices. Se usa `fallbackToDestructiveMigration(dropAllTables = true)`, así que al cambiar de versión Room borra las tablas y las vuelve a crear. Se pierde la biblioteca guardada y se vuelve a cargar con el icono de ejemplos o añadiendo libros. Los esquemas se exportan a `app/schemas/`.

## Decisiones propias

1. **Libros de ejemplo con un icono en la barra superior.** El FAB pasó a abrir «Añadir libro», y los cinco libros de la v2 se insertan con `insertarIgnorando` sin duplicarlos.
2. **`puedeGuardar` también exige un ISBN-13 válido (o vacío).** Así no se guarda un ISBN con el que después no se podría sincronizar.
3. **`LibrosViewModel` recibe el `Flow<Boolean>` de conectividad, no el observador.** De esta forma los tests de JVM pasan un `MutableStateFlow` sin necesitar un `Context`. Todos los fakes heredan de las clases `open`.

## Limitaciones conocidas

- Los commits de la v3 están en 2 días y no en 3: el trabajo se concentró antes de la fecha de entrega.
- La migración es destructiva; con más tiempo escribiría una `Migration(1, 2)` con `ALTER TABLE` para no perder datos.
- La sincronización del arranque puede empezar antes de que se conozca el estado de la red; sin conexión falla y avisa con un Snackbar.
- Sin tests de instrumentación del DAO ni de las pantallas: sólo tests de JVM con fakes.
