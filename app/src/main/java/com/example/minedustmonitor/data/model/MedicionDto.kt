package com.example.minedustmonitor.data.model

data class MedicionDto(
    val id: Int? = null,
    val nivel_polvo: Double,
    val area_trabajo: String,
    val equipo_sensor: String,
    val fecha_medicion: Long, // timestamp en milisegundos (ms)
    val turno: String,
    val estado_alerta: String
)
