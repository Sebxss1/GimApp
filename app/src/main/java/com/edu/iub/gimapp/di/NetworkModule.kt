package com.edu.iub.gimapp.di

import com.edu.iub.gimapp.BuildConfig
import com.edu.iub.gimapp.data.remote.CatalogoApi
import com.edu.iub.gimapp.data.remote.EntradaApi
import com.edu.iub.gimapp.data.remote.MovimientosApi
import com.edu.iub.gimapp.data.remote.PanelApi
import com.edu.iub.gimapp.data.remote.ProductoApi
import com.edu.iub.gimapp.data.remote.ProveedorApi
import com.edu.iub.gimapp.data.remote.SesionApi
import com.edu.iub.gimapp.data.remote.SalidaApi
import com.edu.iub.gimapp.data.remote.ReporteApi
import com.edu.iub.gimapp.data.remote.UsuarioApi
import com.edu.iub.gimapp.data.remote.dtos.ErrorDto
import com.edu.iub.gimapp.data.repository.SesionActual
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun gson(): Gson = Gson()

    @Provides
    @Singleton
    fun retrofit(gson: Gson, sesion: SesionActual): Retrofit {
        val cliente = OkHttpClient.Builder().addInterceptor { cadena ->
            val solicitud = cadena.request()
            if (solicitud.url.encodedPath.endsWith("/auth/login")) {
                return@addInterceptor cadena.proceed(solicitud)
            }
            val token = sesion.token
            val autenticada = if (token == null) solicitud else solicitud.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
            cadena.proceed(autenticada).also { respuesta ->
                if (respuesta.code == 401 && token != null) {
                    val error = runCatching {
                        respuesta.peekBody(4096)
                            .use { gson.fromJson(it.charStream(), ErrorDto::class.java) }
                    }.getOrNull()
                    if (error?.codigo != "CREDENCIALES_INVALIDAS") sesion.cerrar(token)
                }
            }
        }.build()
        return Retrofit.Builder()
            .baseUrl(BuildConfig.GIM_API_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    fun sesionApi(retrofit: Retrofit): SesionApi = retrofit.create(SesionApi::class.java)

    @Provides
    fun panelApi(retrofit: Retrofit): PanelApi = retrofit.create(PanelApi::class.java)

    @Provides
    fun productoApi(retrofit: Retrofit): ProductoApi = retrofit.create(ProductoApi::class.java)

    @Provides
    fun catalogoApi(retrofit: Retrofit): CatalogoApi = retrofit.create(CatalogoApi::class.java)

    @Provides
    fun proveedorApi(retrofit: Retrofit): ProveedorApi = retrofit.create(ProveedorApi::class.java)

    @Provides
    fun entradaApi(retrofit: Retrofit): EntradaApi = retrofit.create(EntradaApi::class.java)

    @Provides
    fun salidaApi(retrofit: Retrofit): SalidaApi = retrofit.create(SalidaApi::class.java)

    @Provides
    fun movimientosApi(retrofit: Retrofit): MovimientosApi =
        retrofit.create(MovimientosApi::class.java)

    @Provides
    fun reporteApi(retrofit: Retrofit): ReporteApi = retrofit.create(ReporteApi::class.java)

    @Provides
    fun usuarioApi(retrofit: Retrofit): UsuarioApi = retrofit.create(UsuarioApi::class.java)
}
