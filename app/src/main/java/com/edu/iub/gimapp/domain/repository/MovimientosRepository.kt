package com.edu.iub.gimapp.domain.repository

import com.edu.iub.gimapp.domain.model.Conteo
import com.edu.iub.gimapp.domain.model.DatosConteo
import com.edu.iub.gimapp.domain.model.DatosTraslado
import com.edu.iub.gimapp.domain.model.FiltrosMovimientos
import com.edu.iub.gimapp.domain.model.Kardex
import com.edu.iub.gimapp.domain.model.RegistroAuditoria
import com.edu.iub.gimapp.domain.model.RegistroMovimiento
import com.edu.iub.gimapp.domain.model.Traslado

interface MovimientosRepository {
    suspend fun movimientos(filtros: FiltrosMovimientos, offset: Int): List<RegistroMovimiento>
    suspend fun kardex(productoId: Int, filtros: FiltrosMovimientos): Kardex
    suspend fun traslados(offset: Int): List<Traslado>
    suspend fun conteos(offset: Int): List<Conteo>
    suspend fun auditoria(offset: Int): List<RegistroAuditoria>
    suspend fun traslado(datos: DatosTraslado): Traslado
    suspend fun crearConteo(datos: DatosConteo): Conteo
    suspend fun conteo(id: Int): Conteo
    suspend fun aprobar(id: Int, motivo: String): Conteo
    suspend fun anular(id: Int, motivo: String): Conteo

    companion object {
        const val PAGINA = 25
    }
}
