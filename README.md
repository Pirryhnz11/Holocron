```markdown
# Holocrón Galáctico — Star Wars Explorer

Aplicación Android nativa desarrollada en **Kotlin** con **Jetpack Compose**, arquitectura **MVVM**, **Navigation Compose**, **Retrofit** y **Coroutines** para la asignatura *Programación para Dispositivos Móviles* (Universidad de Caldas).

**API utilizada:** SWAPI — The Star Wars API (`https://swapi.dev/api/`).

---

## Pantallas de la aplicación

1. **Home (`HomeScreen`):** Pantalla de bienvenida con acceso a las secciones de Personajes y Películas.
2. **Lista de Personajes (`PersonajesScreen`):** Lista paginada (`people/?page={n}`) con búsqueda en servidor (`people/?search={texto}`), estado vacío y carga incremental ("Cargar más").
3. **Detalle de Personaje (`DetalleScreen`):** Ficha técnica con altura, peso, año de nacimiento, género, planeta natal y películas, obtenidas en paralelo mediante `async`/`awaitAll`.
4. **Lista de Películas (`PeliculasScreen`):** Catálogo de las 6 películas de la saga ordenadas cronológicamente por número de episodio (`episode_id`).

---

## Contrato de la API (Parte 2)

### 1. Tabla de campos y mapeo de tipos (`people/`)

| Campo en JSON | Ejemplo real en SWAPI | Tipo en DTO (`PersonajeDto`) | Tipo en Dominio (`DetallePersonaje`) | Transformación aplicada |
|---|---|---|---|---|
| `name` | `"Luke Skywalker"` | `String` | `String` | Directo |
| `height` | `"172"` / `"unknown"` | `String` | `Int?` | `aIntONull()` (en UI `null` → `"Desconocido"`) |
| `mass` | `"77"` / `"unknown"` / `"1,358"` | `String` | `Double?` | Quita comas + `aDoubleONull()` |
| `birth_year` | `"19BBY"` / `"unknown"` | `String` | `String` | `limpiarTexto()` (`"unknown"` → `"Desconocido"`) |
| `gender` | `"male"` / `"n/a"` | `String` | `String` | `limpiarTexto()` (`"n/a"` → `"Desconocido"`) |
| `homeworld` | `"https://swapi.dev/api/planets/1/"` | `String` | `String` (nombre) | Extrae id `1` y consulta `planets/1/` |
| `films` | `["https://swapi.dev/api/films/1/", ...]` | `List<String>` | `List<String>` (títulos) | Extrae ids y consulta `films/{id}/` en paralelo |
| `url` | `"https://swapi.dev/api/people/1/"` | `String` | `Int` (`id`) | `idDesdeUrl()` extrae `1` |

### 2. Paginación (`GET people/?page=9`)
Al consultar `https://swapi.dev/api/people/?page=9`, SWAPI devuelve los últimos 2 personajes (del total de 82) y el campo **`"next": null`**. Esto indica que no existen más páginas disponibles, por lo que en la interfaz se oculta automáticamente el botón **"Cargar más"** evitando pedir una página 10 que devolvería error 404.

### 3. Recurso inexistente e IDs (`GET people/17/`)
Al consultar `https://swapi.dev/api/people/17/`, el servidor responde con código HTTP **404 Not Found** (`{"detail":"Not found"}`). Esto demuestra que los identificadores en SWAPI **no son consecutivos** (saltan del 16 al 18), por lo que nunca debe usarse el índice de la lista (`index + 1`) como ID, sino extraerlo directamente desde el campo `url` de cada objeto.

### 4. Orden de las películas (`GET films/`)
El endpoint `https://swapi.dev/api/films/` devuelve las películas en orden de estreno en cines (Episodios 4, 5, 6, 1, 2 y 3). En `StarWarsRepository.obtenerPeliculas()` se ordenan mediante `.sortedBy { it.episodio }` para presentarlas en orden cronológico del **Episodio 1 al Episodio 6**.

### Evidencias del contrato
- Búsqueda sin resultados (`people/?search=xyz`): `screenshots/contrato_search_xyz.png`
- Recurso inexistente (`people/17/`): `screenshots/contrato_people_17_404.png`