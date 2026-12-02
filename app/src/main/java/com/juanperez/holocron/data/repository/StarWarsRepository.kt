package com.juanperez.holocron.data.repository

import android.util.Log
import com.juanperez.holocron.data.mapper.idDesdeUrl
import com.juanperez.holocron.data.mapper.toDetalle
import com.juanperez.holocron.data.mapper.toPaginaPersonajes
import com.juanperez.holocron.data.mapper.toPelicula
import com.juanperez.holocron.data.mapper.toPersonaje
import com.juanperez.holocron.data.model.DetallePersonaje
import com.juanperez.holocron.data.model.PaginaPersonajes
import com.juanperez.holocron.data.model.Pelicula
import com.juanperez.holocron.data.model.Personaje
import com.juanperez.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class StarWarsRepository(private val api: StarWarsApiService) {

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Holocron", "Fallo de red: ${e::class.simpleName}", e)
            Result.failure(e)
        }

    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d("Holocron", "GET people/?page=$pagina")
        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = safeCall {
        Log.d("Holocron", "GET people/?search=$texto")
        api.buscarPersonajes(texto).results.map { it.toPersonaje() }
    }

    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        Log.d("Holocron", "GET films/")
        api.getPeliculas().results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }

    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        Log.d("Holocron", "GET people/$id/")
        val personajeDto = api.getPersonaje(id)
        coroutineScope {
            val planetaDeferred = async {
                val planetaId = personajeDto.homeworld.idDesdeUrl()
                api.getPlaneta(planetaId).name
            }
            val peliculasDeferred = personajeDto.films.map { filmUrl ->
                async {
                    val peliculaId = filmUrl.idDesdeUrl()
                    api.getPelicula(peliculaId).title
                }
            }
            val planeta = planetaDeferred.await()
            val peliculas = peliculasDeferred.awaitAll()
            personajeDto.toDetalle(planeta, peliculas)
        }
    }
}