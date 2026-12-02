package com.juanperez.holocron.ui.detalle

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

class DetalleViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    private var idCargado: Int? = null
    private var cargandoId: Int? = null

    fun cargar(id: Int) {
        if (idCargado == id || cargandoId == id) return
        ejecutarCarga(id)
    }

    fun reintentar() {
        val id = idCargado ?: cargandoId ?: return
        ejecutarCarga(id)
    }

    private fun ejecutarCarga(id: Int) {
        cargandoId = id
        viewModelScope.launch {
            _uiState.value = DetalleUiState.Loading
            repository.obtenerDetalle(id).fold(
                onSuccess = { detalle ->
                    idCargado = id
                    cargandoId = null
                    _uiState.value = DetalleUiState.Success(detalle)
                },
                onFailure = { error ->
                    idCargado = id
                    cargandoId = null
                    _uiState.value = DetalleUiState.Error(error.aMensajeUsuario())
                }
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                DetalleViewModel(app.container.repository)
            }
        }
    }
}