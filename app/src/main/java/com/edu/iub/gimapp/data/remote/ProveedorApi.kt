package com.edu.iub.gimapp.data.remote

import com.edu.iub.gimapp.data.remote.dtos.CompraProveedorDto
import com.edu.iub.gimapp.data.remote.dtos.ProveedorDto
import com.edu.iub.gimapp.data.remote.request.AsociarProductoRequest
import com.edu.iub.gimapp.data.remote.request.ProveedorRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ProveedorApi {
    @GET("proveedores")
    suspend fun listar(
        @Query("buscar") buscar: String?,
        @Query("limite") limite: Int,
        @Query("desplazamiento") desplazamiento: Int,
    ): List<ProveedorDto>

    @GET("proveedores/{id}")
    suspend fun detalle(@Path("id") id: Int): ProveedorDto

    @GET("proveedores/{id}/compras")
    suspend fun compras(
        @Path("id") id: Int,
        @Query("limite") limite: Int,
        @Query("desplazamiento") desplazamiento: Int,
    ): List<CompraProveedorDto>

    @POST("proveedores")
    suspend fun crear(@Body datos: ProveedorRequest): Response<Unit>

    @PUT("proveedores/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body datos: ProveedorRequest): Response<Unit>

    @POST("proveedores/{id}/productos")
    suspend fun asociar(@Path("id") id: Int, @Body datos: AsociarProductoRequest): Response<Unit>
}
