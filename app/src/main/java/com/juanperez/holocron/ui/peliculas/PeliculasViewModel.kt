package com.juanperez.holocron.ui.peliculas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.juanperez.holocron.HolocronApp
import com.juanperez.holocron.data.repository.StarWarsRepository
import com.juanperez.holocron.ui.components.aMensajeUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeliculasViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PeliculasUiState>(PeliculasUiState.Loading)
    val uiState: StateFlow<PeliculasUiState> = _uiState.asStateFlow()

    init {
        cargarPeliculas()
    }

    fun reintentar() {
        cargarPeliculas()
    }

    private fun cargarPeliculas() {
        viewModelScope.launch {
            _uiState.value = PeliculasUiState.Loading
            _uiState.value = repository.obtenerPeliculas().fold(
                onSuccess = { PeliculasUiState.Success(it) },
                onFailure = { PeliculasUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PeliculasViewModel(app.container.repository)
            }
        }
    }
}