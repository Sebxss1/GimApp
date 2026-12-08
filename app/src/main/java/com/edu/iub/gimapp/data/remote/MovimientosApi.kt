package com.edu.iub.gimapp.data.remote

import com.edu.iub.gimapp.data.remote.request.MotivoRequest
import com.edu.iub.gimapp.domain.model.Conteo
import com.edu.iub.gimapp.domain.model.DatosConteo
import com.edu.iub.gimapp.domain.model.DatosTraslado
import com.edu.iub.gimapp.domain.model.Kardex
import com.edu.iub.gimapp.domain.model.RegistroAuditoria
import com.edu.iub.gimapp.domain.model.RegistroMovimiento
import com.edu.iub.gimapp.domain.model.Traslado
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MovimientosApi {
    @GET("movimientos")
    suspend fun movimientos(
        @Query("tipo") tipo: String?,
        @Query("productoId") productoId: Int?,
        @Query("bodegaId") bodegaId: Int?,
        @Query("desde") desde: String?,
        @Query("hasta") hasta: String?,
        @Query("limite") limite: Int,
        @Query("desplazamiento") offset: Int,
    ): List<RegistroMovimiento>

    @GET("productos/{id}/kardex")
    suspend fun kardex(
        @Path("id") id: Int, @Query("bodegaId") bodegaId: Int?,
        @Query("desde") desde: String?, @Query("hasta") hasta: String?,
    ): Kardex

    @GET("traslados")
    suspend fun traslados(
        @Query("limite") limite: Int,
        @Query("desplazamiento") offset: Int
    ): List<Traslado>

    @GET("conteos")
    suspend fun conteos(
        @Query("limite") limite: Int,
        @Query("desplazamiento") offset: Int
    ): List<Conteo>

    @GET("auditoria")
    suspend fun auditoria(
        @Query("limite") limite: Int,
        @Query("desplazamiento") offset: Int
    ): List<RegistroAuditoria>

    @POST("traslados")
    suspend fun traslado(@Body datos: DatosTraslado): Traslado

    @POST("conteos")
    suspend fun crearConteo(@Body datos: DatosConteo): Conteo

    @GET("conteos/{id}")
    suspend fun conteo(@Path("id") id: Int): Conteo

    @PUT("conteos/{id}/aprobar")
    suspend fun aprobar(@Path("id") id: Int, @Body motivo: MotivoRequest): Conteo

    @PUT("conteos/{id}/anular")
    suspend fun anular(@Path("id") id: Int, @Body motivo: MotivoRequest): Conteo
}
