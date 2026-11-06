\# AppDummy v1 — G-APPDUMMY-V1

Adrián Martínez Villalba · NIA: 10699924



\## Qué hace

AppDummy v1 es la primera versión de una aplicación de biblioteca personal desarrollada con Jetpack Compose. Permite gestionar una pantalla de bienvenida con validación de nombre y persistencia tras la rotación de pantalla, explorar un catálogo de libros con buscador dinámico por título y filtro interactivo por autor en tiempo real, compartir citas o detalles de libros mediante intents implícitos del sistema, y gestionar reactivamente el ciclo de vida de los permisos de cámara con enlaces directos a los ajustes del sistema.



\## Estructura

\- `MainActivity.kt`: Punto de entrada de la aplicación que inicializa el tema Material 3 y carga la pantalla activa.

\- `PantallaBienvenida.kt`: Pantalla de bienvenida con validación reactiva de usuario, soporte para giros y estructura Scaffold.

\- `LibroUI.kt`: Clase de datos inmutable que modela cada libro y contiene la lista de 5 elementos de prueba.

\- `ItemLibro.kt`: Tarjeta individual de libro con carga asíncrona de portadas (Coil 3), marcadores y acción de compartir.

\- `PantallaListado.kt`: Rejilla LazyVerticalGrid de dos columnas con búsqueda reactiva, FilterChips y estado vacío.

\- `PantallaGestionPermisos.kt`: Gestión completa del permiso de cámara con máquina de estados sealed class y selector de ajustes.



\## Dependencias añadidas

| Librería | Para qué |

| :--- | :--- |

| `androidx.compose.material:material-icons-extended` | Proporciona iconos vectoriales de Material Design (Book, Favorite, Bookmark, Settings, Clear). |

| `io.coil-kt.coil3:coil-compose` | Permite la carga reactiva y eficiente de portadas remotas mediante el composable AsyncImage. |

| `io.coil-kt.coil3:coil-network-okhttp` | Motor de cliente HTTP necesario en Coil 3 para realizar las descargas de imágenes desde internet. |



\## Permisos declarados

| Permiso | Por qué es necesario |

| :--- | :--- |

| `android.permission.CAMERA` | Requerido para capturar portadas y escanear códigos de barras e ISBN de libros físicos en futuras versiones. |



\## Decisiones propias

1\. \*\*Persistencia mediante `rememberSaveable`\*\*: En la pantalla de bienvenida se utilizó `rememberSaveable` en lugar de un `remember` estándar para garantizar que el texto introducido sobreviva a la recreación de la Activity al rotar la pantalla.

2\. \*\*Generación dinámica y memoizada de filtros\*\*: Los autores se extraen dinámicamente de la lista con `remember(librosIniciales) { libros.map { it.autor }.distinct() }`, permitiendo que los chips de filtrado se adapten a cualquier catálogo sin código duplicado.

3\. \*\*Declaración no restrictiva de hardware\*\*: En el `AndroidManifest.xml` se configuró `android.hardware.camera` con `required="false"` para evitar que la aplicación quede oculta en la tienda para dispositivos sin cámara física.



\## Limitaciones conocidas

Al ser la versión v1 centrada en los fundamentos de Compose, la aplicación carece de una arquitectura formal MVVM/MVI y de Jetpack Navigation; el estado de favoritos y lecturas se mantiene únicamente en memoria y se reinicia al cerrar la aplicación por completo.

