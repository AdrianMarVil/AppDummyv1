# AppDummy — Reto final (R-APPDUMMY)

Adrián Martínez Villalba · NIA 10699924

## Reto elegido

Reto E · Estadísticas de lectura con Canvas. Parto del DPG3 de AppDummy (Room + Retrofit offline-first, base de datos en versión 2).

## Qué se ha añadido

Una pestaña nueva, Estadísticas, en la barra inferior, que resume la biblioteca con un gráfico de barras dibujado a mano con `Canvas`. Los recuentos se calculan en SQL con `COUNT` y `GROUP BY` y llegan como `Flow`, así que el gráfico se actualiza solo al marcar un favorito o añadir un libro. Dos `FilterChip` alternan entre libros por década de publicación y por estado (leídos, pendientes, favoritos), y las barras crecen animadas al entrar y al cambiar de agrupación. Si no hay datos se muestra un mensaje, y el eje Y se ajusta al valor máximo. La base de datos no cambia: sigue en la versión 2, sin migración, y los libros se conservan.

## Arquitectura

- `RecuentoPorGrupo` (data/model, nueva): proyección `etiqueta` + `total` que rellena Room; no es una `@Entity`.
- `LibrosDao` (datasource/local, modificada): `recuentoPorDecada()` y `recuentoPorEstado()`, devueltas como `Flow`.
- `LocalDataSource` (datasource/local, modificada): expone las dos consultas del DAO.
- `LibrosRepository` (repository, modificada): `observarRecuentoPorDecada()` y `observarRecuentoPorEstado()` para la UI.
- `EscalaEjeY` (screens/estadisticas, nueva): función pura `calcularEscala()` con el paso y el tope del eje Y.
- `EstadisticasUiState` (screens/estadisticas, nueva): enum `Agrupacion` y estado de la pantalla con `vacio`.
- `EstadisticasViewModel` (screens/estadisticas, nueva): agrupación elegida y `flatMapLatest` hacia la consulta; sin `Context`.
- `PantallaEstadisticas` / `ContenidoEstadisticas` (screens/estadisticas, nueva): chips, carga, estado vacío y gráfico.
- `GraficoBarras` (screens/estadisticas, nueva): `Canvas` con `drawRect`, `drawLine`, `drawText` de `TextMeasurer` y `Animatable`.
- `Rutas`, `ItemsNavegacion` y `AppNavigation` (navegacion, modificadas): ruta `@Serializable Estadisticas` y tercera pestaña.
- `FakeLocalDataSource` (test, modificada), `EscalaEjeYTest` y `EstadisticasViewModelTest` (test, nuevas): 10 tests más, 49 en total.

## Dependencias y permisos añadidos

| Elemento | Para qué |
| --- | --- |
| Ninguno | `Canvas`, `TextMeasurer` y `Animatable` ya vienen con Compose, y el icono `BarChart` con `material-icons-extended`, que ya estaba. No hace falta ningún permiso. |

## Decisiones propias

1. **Agregación en SQL con una data class de proyección.** SQLite cuenta sobre la tabla y devuelve unas pocas filas, sin traer todos los libros a memoria, y como es un `Flow` de Room la consulta se repite sola cuando cambia la tabla.
2. **Estado con `UNION ALL` de tres `COUNT`.** Un libro puede estar leído y ser favorito a la vez, así que las categorías no son excluyentes y un solo `GROUP BY` no sirve. Leídos + pendientes suman el total de libros, y los favoritos van aparte.
3. **Un único `Animatable` de progreso (0 → 1) relanzado con `LaunchedEffect(datos)`.** Sirve para la entrada y para el cambio de agrupación aunque cambie el número de barras. Su valor se lee dentro del `Canvas`, así que en cada fotograma solo se redibuja, sin recomponer.

## Alternativa descartada

Usar una librería de gráficos (Vico, MPAndroidChart): requería menos código, pero el reto pide dibujar con `Canvas` y añadía una dependencia. También descarté contar en Kotlin con `groupBy` sobre la lista de libros, porque obliga a cargar toda la tabla y el enunciado lo excluye. En los tests sí se cuenta en Kotlin, dentro de `FakeLocalDataSource`, porque ahí no hay Room.

## Limitaciones conocidas

- Con muchas décadas (8 o más) las etiquetas del eje X pueden solaparse.
- Los libros sin año de publicación no aparecen en la agrupación por década.
- El gráfico no es accesible con TalkBack, porque `Canvas` no expone semántica. Con más tiempo añadiría una `contentDescription` con el resumen.
- Las consultas de agregación no tienen tests de instrumentación contra Room real: los tests JVM usan el fake.
