package com.example.minedustmonitor.data.model

/**
 * DTO para ENVIAR datos (POST/PUT) al backend.
 * La fecha se envía como un String en formato ISO 8601.
 */
data class MedicionPostDto(
    val id: Int? = null,
    val nivel_polvo: Double,
    val area_trabajo: String,
    val equipo_sensor: String,
    val fecha_medicion: String, // ✅ CAMBIO: Formato String
    val turno: String,
    val estado_alerta: String
)