package com.edu.iub.gimapp.data.remote

import com.edu.iub.gimapp.data.remote.dtos.CuentaUsuarioDto
import com.edu.iub.gimapp.data.remote.request.ClaveRequest
import com.edu.iub.gimapp.data.remote.request.UsuarioActualizarRequest
import com.edu.iub.gimapp.data.remote.request.UsuarioCrearRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface UsuarioApi {
    @GET("usuarios")
    suspend fun listar(
        @Query("limite") limite: Int, @Query("desplazamiento") desplazamiento: Int,
    ): List<CuentaUsuarioDto>

    @POST("usuarios")
    suspend fun crear(@Body datos: UsuarioCrearRequest): CuentaUsuarioDto

    @PUT("usuarios/{id}")
    suspend fun actualizar(
        @Path("id") id: Int,
        @Body datos: UsuarioActualizarRequest
    ): CuentaUsuarioDto

    @PUT("usuarios/{id}/clave")
    suspend fun cambiarClave(@Path("id") id: Int, @Body datos: ClaveRequest): Response<Unit>
}
