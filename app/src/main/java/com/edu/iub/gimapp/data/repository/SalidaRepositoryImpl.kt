package com.edu.iub.gimapp.data.repository

import com.edu.iub.gimapp.data.remote.SalidaApi
import com.edu.iub.gimapp.data.remote.request.MotivoRequest
import com.edu.iub.gimapp.data.remote.request.SalidaRequest
import com.edu.iub.gimapp.domain.model.DatosSalida
import com.edu.iub.gimapp.domain.model.FiltrosSalida
import com.edu.iub.gimapp.domain.repository.SalidaRepository
import javax.inject.Inject

class SalidaRepositoryImpl @Inject constructor(
    private val api: SalidaApi, private val solicitudes: Solicitudes,
) : SalidaRepository {
    override suspend fun listar(filtros: FiltrosSalida, desplazamiento: Int) =
        solicitudes.ejecutar {
            api.listar(
                filtros.desde.ifBlank { null }, filtros.hasta.ifBlank { null },
                filtros.bodegaId, filtros.motivo?.codigo, filtros.estado,
                SalidaRepository.TAMANO_PAGINA, desplazamiento,
            ).map { it.modelo() }
        }

    override suspend fun detalle(id: Int) = solicitudes.ejecutar { api.detalle(id).detalle() }

    override suspend fun crear(datos: DatosSalida) =
        solicitudes.ejecutar { api.crear(SalidaRequest(datos)).detalle() }

    override suspend fun anular(id: Int, motivo: String) = solicitudes.ejecutar {
        api.anular(id, MotivoRequest(motivo)).detalle()
    }
}
