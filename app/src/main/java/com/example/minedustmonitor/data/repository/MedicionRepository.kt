package com.example.minedustmonitor.data.repository

import com.example.minedustmonitor.data.DateUtil // ✅ IMPORTAR
import com.example.minedustmonitor.data.local.MedicionPolvoDao
import com.example.minedustmonitor.data.model.MedicionDto
import com.example.minedustmonitor.data.model.MedicionPolvo
import com.example.minedustmonitor.data.model.MedicionPostDto // ✅ IMPORTAR
import com.example.minedustmonitor.data.network.MedicionRemoteRepository
import kotlinx.coroutines.flow.Flow

class MedicionRepository(
    private val localDao: MedicionPolvoDao,
    private val remoteRepo: MedicionRemoteRepository
) {

    fun getMedicionesFlow(): Flow<List<MedicionPolvo>> = localDao.getAll()

    suspend fun syncFromServer() {
        try {
            val remoteList = remoteRepo.getAll()
            // Esto asume que el GET sí devuelve un Long (timestamp)
            // Si el GET también falla, tendremos que modificar aquí
            val localEntities = remoteList.map { dto ->
                MedicionPolvo(
                    id = dto.id ?: 0,
                    nivelPolvo = dto.nivel_polvo,
                    areaTrabajo = dto.area_trabajo,
                    equipoSensor = dto.equipo_sensor,
                    fechaMedicion = dto.fecha_medicion, // Asigna Long de Dto a Long de Entidad
                    turno = dto.turno,
                    estadoAlerta = dto.estado_alerta
                )
            }
            localDao.insertAll(localEntities)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun addMedicion(m: MedicionPolvo) {
        // ✅ CAMBIO: Crear un MedicionPostDto
        val dto = MedicionPostDto(
            nivel_polvo = m.nivelPolvo,
            area_trabajo = m.areaTrabajo,
            equipo_sensor = m.equipoSensor,
            // ✅ CAMBIO: Convertir el Long a String ISO 8601
            fecha_medicion = DateUtil.toIsoString(m.fechaMedicion),
            turno = m.turno,
            estado_alerta = m.estadoAlerta
        )
        try {
            val result = remoteRepo.create(dto)
            localDao.insert(
                m.copy(id = result.id ?: 0)
            )
        } catch (e: Exception) {
            // Fallback local si falla el backend
            localDao.insert(m)
        }
    }

    suspend fun updateMedicion(m: MedicionPolvo) {
        // ✅ CAMBIO: Crear un MedicionPostDto
        val dto = MedicionPostDto(
            id = m.id,
            nivel_polvo = m.nivelPolvo,
            area_trabajo = m.areaTrabajo,
            equipo_sensor = m.equipoSensor,
            // ✅ CAMBIO: Convertir el Long a String ISO 8601
            fecha_medicion = DateUtil.toIsoString(m.fechaMedicion),
            turno = m.turno,
            estado_alerta = m.estadoAlerta
        )
        try {
            val result = remoteRepo.update(m.id, dto)
            localDao.update(
                m.copy(id = result.id ?: m.id)
            )
        } catch (e: Exception) {
            // Fallback local si falla el backend
            localDao.update(m)
        }
    }

    suspend fun deleteMedicion(id: Int) {
        try {
            remoteRepo.delete(id)
        } catch (e: Exception) {
            // opcional: marcar como pendiente de borrar
        } finally {
            localDao.deleteById(id)
        }
    }
}