package com.edu.iub.gimapp.data.remote

import com.edu.iub.gimapp.data.remote.dtos.SalidaDto
import com.edu.iub.gimapp.data.remote.request.MotivoRequest
import com.edu.iub.gimapp.data.remote.request.SalidaRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SalidaApi {
    @GET("salidas")
    suspend fun listar(
        @Query("desde") desde: String?, @Query("hasta") hasta: String?,
        @Query("bodegaId") bodegaId: Int?, @Query("motivo") motivo: String?,
        @Query("estado") estado: String?, @Query("limite") limite: Int,
        @Query("desplazamiento") desplazamiento: Int,
    ): List<SalidaDto>

    @GET("salidas/{id}")
    suspend fun detalle(@Path("id") id: Int): SalidaDto

    @POST("salidas")
    suspend fun crear(@Body datos: SalidaRequest): SalidaDto

    @PUT("salidas/{id}/anular")
    suspend fun anular(@Path("id") id: Int, @Body motivo: MotivoRequest): SalidaDto
}
