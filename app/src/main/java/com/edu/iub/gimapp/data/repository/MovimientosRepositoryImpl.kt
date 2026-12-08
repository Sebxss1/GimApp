package com.edu.iub.gimapp.data.repository

import com.edu.iub.gimapp.data.remote.MovimientosApi
import com.edu.iub.gimapp.data.remote.request.MotivoRequest
import com.edu.iub.gimapp.domain.model.DatosConteo
import com.edu.iub.gimapp.domain.model.DatosTraslado
import com.edu.iub.gimapp.domain.model.FiltrosMovimientos
import com.edu.iub.gimapp.domain.repository.MovimientosRepository
import com.edu.iub.gimapp.domain.repository.MovimientosRepository.Companion.PAGINA
import javax.inject.Inject

class MovimientosRepositoryImpl @Inject constructor(
    private val api: MovimientosApi, private val solicitudes: Solicitudes,
) : MovimientosRepository {
    override suspend fun movimientos(filtros: FiltrosMovimientos, offset: Int) =
        solicitudes.ejecutar {
            api.movimientos(
                filtros.tipo, filtros.productoId, filtros.bodegaId,
                filtros.desde.ifBlank { null }, filtros.hasta.ifBlank { null }, PAGINA, offset
            )
        }

    override suspend fun kardex(productoId: Int, filtros: FiltrosMovimientos) =
        solicitudes.ejecutar {
            api.kardex(
                productoId,
                filtros.bodegaId,
                filtros.desde.ifBlank { null },
                filtros.hasta.ifBlank { null })
        }

    override suspend fun traslados(offset: Int) =
        solicitudes.ejecutar { api.traslados(PAGINA, offset) }

    override suspend fun conteos(offset: Int) = solicitudes.ejecutar { api.conteos(PAGINA, offset) }
    override suspend fun auditoria(offset: Int) =
        solicitudes.ejecutar { api.auditoria(PAGINA, offset) }

    override suspend fun traslado(datos: DatosTraslado) =
        solicitudes.ejecutar { api.traslado(datos) }

    override suspend fun crearConteo(datos: DatosConteo) =
        solicitudes.ejecutar { api.crearConteo(datos) }

    override suspend fun conteo(id: Int) = solicitudes.ejecutar { api.conteo(id) }
    override suspend fun aprobar(id: Int, motivo: String) =
        solicitudes.ejecutar { api.aprobar(id, MotivoRequest(motivo)) }

    override suspend fun anular(id: Int, motivo: String) =
        solicitudes.ejecutar { api.anular(id, MotivoRequest(motivo)) }
}
