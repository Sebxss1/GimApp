package com.edu.iub.gimapp.data.repository

import com.edu.iub.gimapp.data.remote.ProveedorApi
import com.edu.iub.gimapp.data.remote.request.AsociarProductoRequest
import com.edu.iub.gimapp.data.remote.request.ProveedorRequest
import com.edu.iub.gimapp.domain.model.DatosProveedor
import com.edu.iub.gimapp.domain.repository.ProveedorRepository
import java.math.BigDecimal
import javax.inject.Inject
import retrofit2.HttpException

class ProveedorRepositoryImpl @Inject constructor(
    private val api: ProveedorApi,
    private val solicitudes: Solicitudes,
) : ProveedorRepository {
    override suspend fun listar(buscar: String, desplazamiento: Int) = solicitudes.ejecutar {
        api.listar(buscar.ifBlank { null }, ProveedorRepository.TAMANO_PAGINA, desplazamiento)
            .map { it.modelo() }
    }

    override suspend fun detalle(id: Int) = solicitudes.ejecutar { api.detalle(id).detalle() }

    override suspend fun compras(id: Int, desplazamiento: Int) = solicitudes.ejecutar {
        api.compras(id, ProveedorRepository.TAMANO_PAGINA, desplazamiento).map { it.modelo() }
    }

    override suspend fun guardar(id: Int?, datos: DatosProveedor) {
        solicitudes.ejecutar {
            val cuerpo = ProveedorRequest(datos)
            val respuesta = if (id == null) api.crear(cuerpo) else api.actualizar(id, cuerpo)
            if (!respuesta.isSuccessful) throw HttpException(respuesta)
        }
    }

    override suspend fun asociar(id: Int, productoId: Int, costo: BigDecimal) {
        solicitudes.ejecutar {
            val respuesta = api.asociar(id, AsociarProductoRequest(productoId, costo))
            if (!respuesta.isSuccessful) throw HttpException(respuesta)
        }
    }
}
