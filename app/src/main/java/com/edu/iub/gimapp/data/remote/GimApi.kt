package com.edu.iub.gimapp.data.remote

import com.edu.iub.gimapp.data.remote.dtos.AlertaDto
import com.edu.iub.gimapp.data.remote.dtos.LoginDto
import com.edu.iub.gimapp.data.remote.dtos.RegistroCatalogoDto
import com.edu.iub.gimapp.domain.model.ExistenciaBodega
import com.edu.iub.gimapp.domain.model.DatosCatalogo
import com.edu.iub.gimapp.data.remote.dtos.PanelDto
import com.edu.iub.gimapp.data.remote.dtos.ProductoDto
import com.edu.iub.gimapp.data.remote.request.LoginRequest
import com.edu.iub.gimapp.data.remote.request.ProductoRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface SesionApi {
    @POST("auth/login")
    suspend fun entrar(@Body datos: LoginRequest): LoginDto
}

interface PanelApi {
    @GET("panel")
    suspend fun panel(): PanelDto

    @GET("alertas")
    suspend fun alertas(
        @Query("limite") limite: Int,
        @Query("desplazamiento") desplazamiento: Int = 0
    ): List<AlertaDto>
}

interface ProductoApi {
    @GET("productos")
    suspend fun productos(
        @Query("buscar") buscar: String?,
        @Query("activo") activo: Boolean?,
        @Query("bajoMinimo") bajoMinimo: Boolean,
        @Query("limite") limite: Int,
        @Query("desplazamiento") desplazamiento: Int,
    ): List<ProductoDto>

    @GET("productos/{id}")
    suspend fun producto(@Path("id") id: Int): ProductoDto

    @POST("productos")
    suspend fun crear(@Body datos: ProductoRequest): retrofit2.Response<Unit>

    @PUT("productos/{id}")
    suspend fun actualizar(
        @Path("id") id: Int,
        @Body datos: ProductoRequest
    ): retrofit2.Response<Unit>
}

interface CatalogoApi {
    @GET("{catalogo}")
    suspend fun listar(
        @Path("catalogo") catalogo: String,
        @Query("limite") limite: Int,
        @Query("desplazamiento") desplazamiento: Int,
    ): List<RegistroCatalogoDto>

    @POST("{catalogo}")
    suspend fun crear(
        @Path("catalogo") catalogo: String,
        @Body datos: DatosCatalogo
    ): retrofit2.Response<Unit>

    @PUT("{catalogo}/{id}")
    suspend fun actualizar(
        @Path("catalogo") catalogo: String, @Path("id") id: Int, @Body datos: DatosCatalogo,
    ): retrofit2.Response<Unit>

    @GET("bodegas/{id}/existencias")
    suspend fun existencias(@Path("id") id: Int): List<ExistenciaBodega>
}
