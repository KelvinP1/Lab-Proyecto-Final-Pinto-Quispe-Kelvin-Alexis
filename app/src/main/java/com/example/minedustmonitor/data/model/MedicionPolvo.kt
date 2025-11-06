package com.example.minedustmonitor.data.model

import androidx.compose.ui.graphics.Color
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mediciones_polvo")
data class MedicionPolvo(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "nivel_polvo")
    val nivelPolvo: Double,

    @ColumnInfo(name = "area_trabajo")
    val areaTrabajo: String,

    @ColumnInfo(name = "equipo_sensor")
    val equipoSensor: String,

    @ColumnInfo(name = "fecha_medicion")
    val fechaMedicion: Long,

    @ColumnInfo(name = "turno")
    val turno: String,

    @ColumnInfo(name = "estado_alerta")
    val estadoAlerta: String
) {
    fun getNivelRiesgo(): String {
        return when {
            nivelPolvo < 25 -> "Normal"
            nivelPolvo < 50 -> "Precaución"
            else -> "Peligro"
        }
    }

    fun getColorAlerta(): Color {
        return when (getNivelRiesgo()) {
            "Normal" -> Color(0xFF4CAF50)
            "Precaución" -> Color(0xFFFF9800)
            else -> Color(0xFFF44336)
        }
    }
}