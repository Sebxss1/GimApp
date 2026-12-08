package com.edu.iub.gimapp.data.remote

import com.edu.iub.gimapp.domain.model.ReporteExistencias
import com.edu.iub.gimapp.domain.model.ReporteMovimientos
import com.edu.iub.gimapp.domain.model.ReporteRotacion
import retrofit2.http.GET
import retrofit2.http.Query

interface ReporteApi {
    @GET("reportes/existencias")
    suspend fun existencias(@Query("agruparPor") agruparPor: String): ReporteExistencias

    @GET("reportes/movimientos")
    suspend fun movimientos(
        @Query("desde") desde: String?,
        @Query("hasta") hasta: String?
    ): ReporteMovimientos

    @GET("reportes/rotacion")
    suspend fun rotacion(
        @Query("desde") desde: String?,
        @Query("hasta") hasta: String?,
        @Query("limite") limite: Int,
    ): ReporteRotacion
}
