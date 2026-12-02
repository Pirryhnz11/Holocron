package com.juanperez.holocron.ui.personajes

import com.juanperez.holocron.data.model.Personaje

sealed interface PersonajesUiState {
    data object Loading : PersonajesUiState
    data class Success(
        val personajes: List<Personaje>,
        val hayMas: Boolean,
        val cargandoMas: Boolean = false,
        val errorPaginacion: String? = null
    ) : PersonajesUiState
    data class Empty(val consulta: String) : PersonajesUiState
    data class Error(val mensaje: String) : PersonajesUiState
}