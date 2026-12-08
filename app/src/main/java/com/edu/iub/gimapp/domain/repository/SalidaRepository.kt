package com.edu.iub.gimapp.domain.repository

import com.edu.iub.gimapp.domain.model.DatosSalida
import com.edu.iub.gimapp.domain.model.DetalleSalida
import com.edu.iub.gimapp.domain.model.FiltrosSalida
import com.edu.iub.gimapp.domain.model.Salida

interface SalidaRepository {
    suspend fun listar(filtros: FiltrosSalida, desplazamiento: Int): List<Salida>
    suspend fun detalle(id: Int): DetalleSalida
    suspend fun crear(datos: DatosSalida): DetalleSalida
    suspend fun anular(id: Int, motivo: String): DetalleSalida

    companion object {
        const val TAMANO_PAGINA = 25
    }
}
