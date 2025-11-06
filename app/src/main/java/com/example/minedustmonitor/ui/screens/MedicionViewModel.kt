package com.example.minedustmonitor.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minedustmonitor.data.model.MedicionPolvo
import com.example.minedustmonitor.data.repository.MedicionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Esta clase representará el "estado" de tu pantalla
data class MedicionesUiState(
    val mediciones: List<MedicionPolvo> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class MedicionViewModel(private val repository: MedicionRepository) : ViewModel() {

    // _uiState es privado y mutable (solo el ViewModel lo cambia)
    private val _uiState = MutableStateFlow(MedicionesUiState())
    // uiState es público e inmutable (la UI solo lo lee)
    val uiState: StateFlow<MedicionesUiState> = _uiState.asStateFlow()

    init {
        // 1. Empezar a observar la base de datos local
        viewModelScope.launch {
            repository.getMedicionesFlow()
                .catch { e ->
                    Log.e("MedicionViewModel", "Error collecting data: ${e.message}", e)
                    _uiState.update { it.copy(error = "Error al leer base de datos: ${e.message}", isLoading = false) }
                }
                .collectLatest { lista ->
                    // Cada vez que Room tenga datos nuevos, actualiza el estado
                    _uiState.update { it.copy(mediciones = lista, isLoading = false) }
                }
        }

        // 2. Sincronizar con el servidor (en segundo plano)
        syncData()
    }

    fun syncData() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Sincroniza datos sin molestar al usuario
                repository.syncFromServer()
            } catch (e: Exception) {
                Log.e("MedicionViewModel", "Error syncing: ${e.message}", e)
                _uiState.update { it.copy(error = "Error de sincronización: ${e.message}") }
            }
        }
    }

    fun guardarMedicion(
        nivelPolvoStr: String,
        areaTrabajo: String,
        equipoSensor: String,
        turno: String,
        editingId: Int?
    ) {
        if (nivelPolvoStr.isNotEmpty() && areaTrabajo.isNotEmpty() && equipoSensor.isNotEmpty()) {
            val nivel = nivelPolvoStr.toDoubleOrNull() ?: return // Validación simple

            val medicion = MedicionPolvo(
                id = editingId ?: 0,
                nivelPolvo = nivel,
                areaTrabajo = areaTrabajo,
                equipoSensor = equipoSensor,
                fechaMedicion = System.currentTimeMillis(),
                turno = turno,
                estadoAlerta = when {
                    nivel < 25 -> "Normal"
                    nivel < 50 -> "Precaución"
                    else -> "Peligro"
                }
            )

            viewModelScope.launch {
                if (editingId != null) {
                    repository.updateMedicion(medicion)
                } else {
                    repository.addMedicion(medicion)
                }
            }
        }
    }

    fun eliminarMedicion(id: Int) {
        viewModelScope.launch {
            repository.deleteMedicion(id)
        }
    }
}