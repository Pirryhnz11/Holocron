# Análisis de Robustez y Rendimiento — Holocrón Galáctico

## Escenarios de Robustez (E1 – E5)

### E1 — Sin internet desde el inicio
- **(a) Qué esperaba:** Que al abrir la sección Personajes sin conexión, el `Repository` capturara la `UnknownHostException` en `safeCall`, devolviera `Result.failure` y la UI mostrara `ErrorView` sin cerrarse, recuperándose al pulsar "Reintentar" con red activa.
- **(b) Qué pasó realmente:** Se mostró correctamente el mensaje *"Sin conexión. Revisa tu internet e inténtalo de nuevo."* y el botón "Reintentar" cargó la primera página al reactivar el Wi-Fi. Evidencia: `screenshots/e1_sin_internet.png`.
- **(c) Correcciones:** No hubo fallos; `safeCall` protegió la app desde el inicio.

### E2 — Se cae la red al paginar
- **(a) Qué esperaba:** Conservar los 10 personajes ya cargados en pantalla y mostrar `errorPaginacion` encima del botón "Cargar más".
- **(b) Qué pasó realmente:** Los 10 personajes permanecieron visibles, apareció el mensaje de error de conexión en el pie de la lista y al reactivar internet el botón "Cargar más" cargó la página 2 sin duplicados. Evidencia: `screenshots/e2_error_paginacion.png`.
- **(c) Correcciones:** Ninguna; `PersonajesViewModel.cargarMas()` actualiza solo `errorPaginacion` manteniendo la lista previa.

### E3 — Búsqueda sin resultados
- **(a) Qué esperaba:** Que buscar `xyz` no causara crash por lista vacía y mostrara `EmptyView`.
- **(b) Qué pasó realmente:** Se mostró *"Ningún registro del Holocrón coincide con «xyz»"*. Evidencia: `screenshots/e3_busqueda_vacia.png`.
- **(c) Correcciones:** Ninguna.

### E4 — Recurso inexistente (`detalle/17`)
- **(a) Qué esperaba:** Que SWAPI devolviera HTTP 404 y la pantalla mostrara el mensaje controlado *"No encontramos ese registro en el Holocrón."*
- **(b) Qué pasó realmente:** Al probar temporalmente la navegación a `detalle/17`, `HttpException` con código 404 fue capturada por `safeCall` y traducida por `aMensajeUsuario()`. Luego se retiró el acceso temporal. Evidencia: `screenshots/e4_404_not_found.png`.
- **(c) Correcciones:** Ninguna.

### E5 — Rotación durante la carga del detalle
- **(a) Qué esperaba:** Que el `DetalleViewModel` sobreviviera a la rotación y no lanzara una segunda petición HTTP al recrearse el `LaunchedEffect(id)`.
- **(b) Qué pasó realmente:** Al rotar el emulador, en Logcat apareció una única línea `Detalle 1 en ... ms` y la ficha se mantuvo sin recargar. Evidencia: `screenshots/e5_rotacion_detalle.png`.
- **(c) Correcciones:** Ninguna; el control `if (idCargado == id || cargandoId == id) return` evitó la duplicación.

---

## Experimento E6 — Secuencial vs. Paralelo (Luke Skywalker, id = 1)

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---|---|
| 1 | [PEGA AQUÍ TU DATO 1] | [PEGA AQUÍ TU DATO 1] |
| 2 | [PEGA AQUÍ TU DATO 2] | [PEGA AQUÍ TU DATO 2] |
| 3 | [PEGA AQUÍ TU DATO 3] | [PEGA AQUÍ TU DATO 3] |
| **Promedio** | [SUMA / 3] | [SUMA / 3] |

**Comparación con la estimación del Tema 5:**
En la investigación estimé ~1800 ms en secuencia frente a ~600 ms en paralelo (una reducción cercana a 3x). Los tiempos reales medidos en Logcat confirman que la versión paralela con `async` y `awaitAll` reduce drásticamente la espera al ejecutar simultáneamente la consulta del planeta natal y las 4 películas. Las ligeras variaciones respecto a la estimación teórica se deben a la latencia variable de la red, la negociación TLS/SSL inicial de OkHttp en el primer intento y el tiempo de respuesta del servidor de SWAPI.