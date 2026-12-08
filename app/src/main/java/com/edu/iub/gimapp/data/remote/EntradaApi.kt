package com.edu.iub.gimapp.data.remote

import com.edu.iub.gimapp.data.remote.dtos.EntradaDto
import com.edu.iub.gimapp.data.remote.request.EntradaRequest
import com.edu.iub.gimapp.data.remote.request.MotivoRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface EntradaApi {
    @GET("entradas")
    suspend fun listar(
        @Query("desde") desde: String?, @Query("hasta") hasta: String?,
        @Query("proveedorId") proveedorId: Int?, @Query("bodegaId") bodegaId: Int?,
        @Query("estado") estado: String?, @Query("limite") limite: Int,
        @Query("desplazamiento") desplazamiento: Int,
    ): List<EntradaDto>

    @GET("entradas/{id}")
    suspend fun detalle(@Path("id") id: Int): EntradaDto

    @POST("entradas")
    suspend fun crear(@Body datos: EntradaRequest): EntradaDto

    @PUT("entradas/{id}/confirmar")
    suspend fun confirmar(@Path("id") id: Int): EntradaDto

    @PUT("entradas/{id}/anular")
    suspend fun anular(@Path("id") id: Int, @Body motivo: MotivoRequest): EntradaDto
}
