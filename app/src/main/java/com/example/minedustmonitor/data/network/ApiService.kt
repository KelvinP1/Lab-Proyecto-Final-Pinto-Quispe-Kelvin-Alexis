package com.example.minedustmonitor.data.network

import com.example.minedustmonitor.data.model.MedicionDto
import com.example.minedustmonitor.data.model.MedicionPostDto // ✅ IMPORTAR
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("api/mediciones/")
    suspend fun getAll(): List<MedicionDto> // GET usa el DTO original (con Long)

    @GET("api/mediciones/{id}/")
    suspend fun getById(@Path("id") id: Int): MedicionDto

    @POST("api/mediciones/")
    // ✅ CAMBIO: Acepta el PostDto, pero la respuesta puede ser el Dto normal
    suspend fun create(@Body dto: MedicionPostDto): MedicionDto

    @PUT("api/mediciones/{id}/")
    // ✅ CAMBIO: Acepta el PostDto, pero la respuesta puede ser el Dto normal
    suspend fun update(@Path("id") id: Int, @Body dto: MedicionPostDto): MedicionDto

    @DELETE("api/mediciones/{id}/")
    suspend fun delete(@Path("id") id: Int): Response<Unit>
}