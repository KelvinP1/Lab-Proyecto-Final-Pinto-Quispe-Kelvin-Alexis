package com.example.minedustmonitor.data.network

import com.example.minedustmonitor.data.model.MedicionDto
import com.example.minedustmonitor.data.model.MedicionPostDto // ✅ IMPORTAR

class MedicionRemoteRepository(private val api: ApiService) {

    suspend fun getAll(): List<MedicionDto> = api.getAll()

    // ✅ CAMBIO: Acepta el PostDto
    suspend fun create(dto: MedicionPostDto): MedicionDto = api.create(dto)

    // ✅ CAMBIO: Acepta el PostDto
    suspend fun update(id: Int, dto: MedicionPostDto): MedicionDto = api.update(id, dto)

    suspend fun delete(id: Int) = api.delete(id)
}