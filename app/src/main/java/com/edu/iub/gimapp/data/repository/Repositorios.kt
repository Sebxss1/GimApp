package com.edu.iub.gimapp.data.repository

import com.edu.iub.gimapp.data.remote.CatalogoApi
import com.edu.iub.gimapp.data.remote.PanelApi
import com.edu.iub.gimapp.data.remote.ProductoApi
import com.edu.iub.gimapp.data.remote.SesionApi
import com.edu.iub.gimapp.data.remote.dtos.ErrorDto
import com.edu.iub.gimapp.data.remote.request.LoginRequest
import com.edu.iub.gimapp.data.remote.request.ProductoRequest
import com.edu.iub.gimapp.domain.model.CatalogosProducto
import com.edu.iub.gimapp.domain.model.DatosProducto
import com.edu.iub.gimapp.domain.model.DetalleProducto
import com.edu.iub.gimapp.domain.model.DatosCatalogo
import com.edu.iub.gimapp.domain.model.OpcionCatalogo
import com.edu.iub.gimapp.domain.model.RegistroCatalogo
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.ErrorGim
import com.edu.iub.gimapp.domain.repository.InventarioRepository
import com.edu.iub.gimapp.domain.repository.SesionRepository
import com.google.gson.Gson
import com.google.gson.JsonParseException
import java.io.IOException
import javax.inject.Inject
import retrofit2.HttpException

class SesionRepositoryImpl @Inject constructor(
    private val api: SesionApi,
    private val sesion: SesionActual,
    private val solicitudes: Solicitudes,
) : SesionRepository {
    override val usuario = sesion.usuario

    override suspend fun entrar(correo: String, clave: String) {
        val respuesta = solicitudes.ejecutar { api.entrar(LoginRequest(correo, clave)) }
        sesion.iniciar(respuesta.accessToken, respuesta.usuario.modelo())
    }

    override fun salir() = sesion.cerrar()
}

class InventarioRepositoryImpl @Inject constructor(
    private val panelApi: PanelApi,
    private val productoApi: ProductoApi,
    private val catalogos: CatalogoRepository,
    private val solicitudes: Solicitudes,
) : InventarioRepository {
    override suspend fun panel() = solicitudes.ejecutar {
        panelApi.panel().modelo(panelApi.alertas(limite = 5))
    }

    override suspend fun productos(
        buscar: String,
        activo: Boolean?,
        bajoMinimo: Boolean,
        desplazamiento: Int
    ) =
        solicitudes.ejecutar {
            productoApi.productos(
                buscar.ifBlank { null }, activo, bajoMinimo,
                InventarioRepository.TAMANO_PAGINA, desplazamiento,
            ).map { it.modelo() }
        }

    override suspend fun producto(id: Int) = solicitudes.ejecutar {
        val detalle = productoApi.producto(id)
        DetalleProducto(detalle.modelo(), detalle.existencias.orEmpty().map { it.modelo() })
    }

    override suspend fun catalogosProducto() = CatalogosProducto(
        catalogos.listar(TipoCatalogo.CATEGORIA)
            .map { OpcionCatalogo(it.id, it.nombre, it.activo) },
        catalogos.listar(TipoCatalogo.UNIDAD).map { OpcionCatalogo(it.id, it.nombre, it.activo) },
    )

    override suspend fun guardarProducto(id: Int?, datos: DatosProducto) {
        solicitudes.ejecutar {
            val solicitud = ProductoRequest(datos)
            val respuesta =
                if (id == null) productoApi.crear(solicitud) else productoApi.actualizar(
                    id,
                    solicitud
                )
            if (!respuesta.isSuccessful) throw HttpException(respuesta)
        }
    }

}

class CatalogoRepositoryImpl @Inject constructor(
    private val api: CatalogoApi,
    private val solicitudes: Solicitudes,
) : CatalogoRepository {
    override suspend fun listar(tipo: TipoCatalogo) = solicitudes.ejecutar {
        val opciones = mutableListOf<RegistroCatalogo>()
        do {
            val pagina = api.listar(tipo.ruta, 100, opciones.size)
            opciones.addAll(pagina.map { it.modelo() })
        } while (pagina.size == 100)
        opciones.toList()
    }

    override suspend fun guardar(tipo: TipoCatalogo, id: Int?, datos: DatosCatalogo) {
        solicitudes.ejecutar {
            val respuesta = if (id == null) api.crear(tipo.ruta, datos) else api.actualizar(
                tipo.ruta,
                id,
                datos
            )
            if (!respuesta.isSuccessful) throw HttpException(respuesta)
        }
    }

    override suspend fun existencias(bodegaId: Int) = solicitudes.ejecutar {
        api.existencias(bodegaId)
    }
}

class Solicitudes @Inject constructor(private val gson: Gson) {
    suspend fun <T> ejecutar(bloque: suspend () -> T): T = try {
        bloque()
    } catch (error: HttpException) {
        val mensaje = runCatching {
            error.response()?.errorBody()
                ?.use { gson.fromJson(it.charStream(), ErrorDto::class.java).mensaje }
        }.getOrNull()
        throw ErrorGim(mensaje ?: "El servidor no pudo completar la solicitud.")
    } catch (error: IOException) {
        throw ErrorGim("No se pudo conectar con el servidor de GIM.")
    } catch (error: JsonParseException) {
        throw ErrorGim("El servidor devolvió una respuesta que GIM no pudo leer.")
    }
}
