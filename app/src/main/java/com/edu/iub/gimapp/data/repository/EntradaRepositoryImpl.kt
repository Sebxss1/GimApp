package com.edu.iub.gimapp.data.repository

import com.edu.iub.gimapp.data.remote.EntradaApi
import com.edu.iub.gimapp.data.remote.request.EntradaRequest
import com.edu.iub.gimapp.data.remote.request.MotivoRequest
import com.edu.iub.gimapp.domain.model.DatosEntrada
import com.edu.iub.gimapp.domain.model.FiltrosEntrada
import com.edu.iub.gimapp.domain.model.Proveedor
import com.edu.iub.gimapp.domain.model.ReferenciasEntrada
import com.edu.iub.gimapp.domain.model.TipoCatalogo
import com.edu.iub.gimapp.domain.repository.CatalogoRepository
import com.edu.iub.gimapp.domain.repository.EntradaRepository
import com.edu.iub.gimapp.domain.repository.ProveedorRepository
import javax.inject.Inject

class EntradaRepositoryImpl @Inject constructor(
    private val api: EntradaApi,
    private val proveedores: ProveedorRepository,
    private val catalogos: CatalogoRepository,
    private val solicitudes: Solicitudes,
) : EntradaRepository {
    override suspend fun listar(filtros: FiltrosEntrada, desplazamiento: Int) =
        solicitudes.ejecutar {
            api.listar(
                filtros.desde.ifBlank { null }, filtros.hasta.ifBlank { null },
                filtros.proveedorId, filtros.bodegaId, filtros.estado,
                EntradaRepository.TAMANO_PAGINA, desplazamiento,
            ).map { it.modelo() }
        }

    override suspend fun detalle(id: Int) = solicitudes.ejecutar { api.detalle(id).detalle() }

    override suspend fun referencias(): ReferenciasEntrada {
        val lista = mutableListOf<Proveedor>()
        do {
            val pagina = proveedores.listar("", lista.size)
            lista.addAll(pagina)
        } while (pagina.size == ProveedorRepository.TAMANO_PAGINA)
        return ReferenciasEntrada(lista, catalogos.listar(TipoCatalogo.BODEGA))
    }

    override suspend fun crear(datos: DatosEntrada) = solicitudes.ejecutar {
        api.crear(EntradaRequest(datos)).detalle()
    }

    override suspend fun confirmar(id: Int) = solicitudes.ejecutar { api.confirmar(id).detalle() }

    override suspend fun anular(id: Int, motivo: String) = solicitudes.ejecutar {
        api.anular(id, MotivoRequest(motivo)).detalle()
    }
}
