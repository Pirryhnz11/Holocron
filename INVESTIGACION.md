# Investigación Dirigida — Arquitectura Android y Concurrencia
**Proyecto:** Holocrón Galáctico · Programación para Dispositivos Móviles (Universidad de Caldas)

---

## Tema 1 — Arquitectura recomendada por Google

1. **Capas recomendadas:** Google recomienda dividir una app moderna en dos capas obligatorias y una opcional:
    - **Capa de UI (Interfaz de usuario):** muestra los datos en pantalla y reacciona a las interacciones del usuario (Composables y ViewModels).
    - **Capa de Datos:** contiene la lógica de negocio de la aplicación y gestiona el acceso a las fuentes de datos (Repositories, DTOs, servicios Retrofit).
    - **Capa de Dominio (opcional):** encapsula lógica compleja reutilizable por varios ViewModels.
2. **Fuente única de verdad (SSOT):** significa que cada dato tiene un único propietario autorizado para modificarlo y exponerlo al resto de la app. Esto evita estados inconsistentes o copias desincronizadas. En el Holocrón, `StarWarsRepository` es la única puerta de acceso a los datos remotos de SWAPI, y cada `ViewModel` es el único dueño del `UiState` de su pantalla.
3. **Ubicación de las clases del Holocrón:**
```text
[ Capa de UI ]      MainActivity, HolocronNavHost, HomeScreen, PersonajesScreen,
                    DetalleScreen, PeliculasScreen, EstadosComunes,
                    PersonajesViewModel, DetalleViewModel, PeliculasViewModel,
                    PersonajesUiState, DetalleUiState, PeliculasUiState
        │ (observa StateFlow / envía eventos)
        ▼
[ Capa de Datos ]   StarWarsRepository, Personaje, DetallePersonaje, Pelicula,
                    StarWarsMappers, StarWarsApiService, RetrofitClient,
                    PageDto, PersonajeDto, PlanetaDto, PeliculaDto

Fuentes:

https://developer.android.com/topic/architecture

Tema 2 — MVVM y Flujo de Datos Unidireccional
MVVM en Jetpack Compose:

Model: representa los datos limpios de la aplicación (Personaje, Pelicula, DetallePersonaje) y la lógica para obtenerlos (StarWarsRepository).

View: son las funciones @Composable (PersonajesScreen, DetalleScreen, etc.), encargadas únicamente de dibujar la interfaz según el estado recibido y reportar clics o búsquedas mediante lambdas.

ViewModel: actúa como intermediario (PersonajesViewModel); transforma los datos del Model en un estado listo para pintar (UiState) y procesa los eventos que envía la View.

StateFlow vs MutableStateFlow: el ViewModel mantiene _uiState como MutableStateFlow privado y lo expone como StateFlow de solo lectura mediante .asStateFlow(). Si la View tuviera acceso a MutableStateFlow, cualquier Composable podría modificar el estado directamente sin pasar por las validaciones del ViewModel, rompiendo el flujo unidireccional y provocando inconsistencias difíciles de rastrear.

Supervivencia a la rotación: rotar la pantalla destruye y recrea la Activity (junto con sus Composables y el estado guardado solo en remember). Sin embargo, Android almacena los ViewModel en un ViewModelStore asociado al ciclo de vida del destino de navegación, el cual sobrevive a los cambios de configuración y entrega exactamente la misma instancia del ViewModel con su StateFlow intacto.

Fuentes:

https://developer.android.com/topic/architecture/ui-layer

Tema 3 — Patrón Repository, DTO y Mapper
Problema que resuelve el Repository: desacopla el origen real de los datos (red, caché o base de datos) del resto de la aplicación. Si mañana reemplazamos SWAPI por otra API con distinta estructura JSON, solo modificaríamos los DTOs, los Mappers y StarWarsRepository; los ViewModels (PersonajesViewModel, DetalleViewModel, PeliculasViewModel) y todas las pantallas Compose permanecerían intactos porque siguen recibiendo los mismos modelos de dominio y objetos Result<T>.

DTO vs Modelo de Dominio: un DTO (Data Transfer Object) refleja fielmente el contrato JSON del servidor, incluso con tipos "sucios". Por ejemplo, en PersonajeDto, el campo mass llega como String porque SWAPI envía "77", "unknown" (Tarkin) o "1,358" (Jabba). En cambio, el modelo de dominio DetallePersonaje define masaKg: Double?, un tipo limpio, seguro y listo para operar o formatear en la aplicación sin depender de Retrofit ni Gson.

Dónde ocurre la limpieza: la limpieza ocurre en la capa de datos mediante funciones mapper (StarWarsMappers.kt con aDoubleONull(), aIntONull() y limpiarTexto()). No debe hacerse en el Composable porque los Composables se recomponen decenas de veces por segundo; repetir transformaciones de texto o parseos numéricos dentro de la UI degradaría el rendimiento y mezclaría reglas de negocio con código visual.

Fuentes:

https://developer.android.com/topic/architecture/data-layer

Tema 4 — Modelado de estados de UI
sealed interface vs múltiples Boolean: usar banderas independientes (isLoading, hasError, isEmpty) permite combinaciones absurdas o contradictorias (por ejemplo, isLoading = true y hasError = true al mismo tiempo), obligando a llenar la UI de condicionales if/else frágiles. Una sealed interface restringe la jerarquía a un conjunto cerrado de estados mutuamente excluyentes, permitiendo que el compilador verifique con when que todos los casos estén cubiertos.

Estados de PersonajesUiState:

Loading: carga inicial o al ejecutar una nueva búsqueda.

Success(personajes, hayMas, cargandoMas, errorPaginacion): lista visible con soporte para mostrar el botón "Cargar más", el indicador inferior de paginación o un error puntual al paginar sin borrar los personajes ya cargados.

Empty(consulta): la búsqueda en el servidor retornó cero resultados.

Error(mensaje): fallo de red o del servidor en la carga principal, con opción de reintentar.

Estado imposible: es una situación incoherente en la pantalla, como mostrar simultáneamente el CircularProgressIndicator central y el mensaje de error. La sealed interface lo elimina por diseño porque una instancia de PersonajesUiState solo puede pertenecer a uno de los cuatro tipos definidos en cada instante.

Fuentes:

https://developer.android.com/topic/architecture/ui-layer/state-production

Tema 5 — Coroutines: concurrencia estructurada y peticiones en paralelo
Concurrencia estructurada: garantiza que toda coroutine tenga un alcance (CoroutineScope) definido que controla su ciclo de vida: el padre espera a que todas sus coroutines hijas terminen y, si una falla o el alcance se cancela, cancela automáticamente a las demás evitando fugas de memoria. viewModelScope cancela todas las peticiones en curso si el usuario abandona la pantalla y el ViewModel se destruye; coroutineScope { } agrupa las sub-peticiones del detalle para que funcionen como una unidad atómica.

launch vs async: launch dispara una coroutine que ejecuta una tarea sin devolver un valor (Job), ideal en los ViewModels para iniciar cargas y actualizar el StateFlow. async inicia una tarea concurrente que devuelve un Deferred<T>, cuyo resultado se obtiene llamando a .await(), ideal cuando necesitamos ejecutar varias peticiones a la vez y combinar sus respuestas.

Estimación secuencial vs paralelo (Luke Skywalker):

En secuencia: 1 petición personaje (300 ms) + 1 planeta (300 ms) + 4 películas (4 × 300 ms = 1200 ms) = ~1800 ms.

En paralelo: primero se obtiene el personaje para conocer las URLs (300 ms); luego el planeta y las 4 películas se lanzan simultáneamente con async, tardando lo que demore la más lenta (~300 ms). Total estimado: ~600 ms (tres veces más rápido).

Relanzar CancellationException: las coroutines usan CancellationException internamente para indicar una cancelación normal (por ejemplo, al navegar hacia atrás). Si un catch (e: Exception) la atrapa y la convierte en Result.failure, se rompe la cancelación estructurada y se mostraría un falso mensaje de error al usuario.

Fuentes:

https://developer.android.com/kotlin/coroutines

https://developer.android.com/kotlin/coroutines/coroutines-best-practices

https://kotlinlang.org/docs/composing-suspending-functions.html

Tema 6 — Manejo de errores en red
IOException vs HttpException: IOException (como UnknownHostException o SocketTimeoutException) ocurre cuando falla la comunicación de red antes de recibir una respuesta válida del servidor (sin internet, DNS caído o tiempo de espera agotado). HttpException ocurre cuando el servidor sí responde, pero con un código HTTP de error (4xx o 5xx). Al pedir people/17/ se produce una HttpException (código 404 Not Found), mientras que sin conexión a internet se produce una IOException (UnknownHostException).

Ventaja de Result<T>: convierte las excepciones en valores tipados explícitos (Result.success o Result.failure). Así el ViewModel no necesita bloques try/catch dispersos, se garantiza que ninguna excepción de red no controlada cierre la aplicación (crash) y se obliga a manejar tanto el camino exitoso como el fallo mediante .fold().

Mensajes para el usuario:

Sin internet (IOException): "Sin conexión. Revisa tu internet e inténtalo de nuevo."

Recurso no encontrado (HttpException 404): "No encontramos ese registro en el Holocrón."

Error del servidor (HttpException 5xx): "El servidor tuvo un problema. Intenta de nuevo más tarde."

Fuentes:

https://square.github.io/retrofit/

https://developer.android.com/topic/architecture/data-layer#expose-errors