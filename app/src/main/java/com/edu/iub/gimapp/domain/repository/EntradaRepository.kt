package com.edu.iub.gimapp.domain.repository

import com.edu.iub.gimapp.domain.model.DatosEntrada
import com.edu.iub.gimapp.domain.model.DetalleEntrada
import com.edu.iub.gimapp.domain.model.Entrada
import com.edu.iub.gimapp.domain.model.FiltrosEntrada
import com.edu.iub.gimapp.domain.model.ReferenciasEntrada

interface EntradaRepository {
    suspend fun listar(filtros: FiltrosEntrada, desplazamiento: Int): List<Entrada>
    suspend fun detalle(id: Int): DetalleEntrada
    suspend fun referencias(): ReferenciasEntrada
    suspend fun crear(datos: DatosEntrada): DetalleEntrada
    suspend fun confirmar(id: Int): DetalleEntrada
    suspend fun anular(id: Int, motivo: String): DetalleEntrada

    companion object {
        const val TAMANO_PAGINA = 25
    }
}
