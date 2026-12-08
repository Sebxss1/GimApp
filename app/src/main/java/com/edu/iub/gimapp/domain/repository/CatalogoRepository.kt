package com.edu.iub.gimapp.domain.repository

import com.edu.iub.gimapp.domain.model.DatosCatalogo
import com.edu.iub.gimapp.domain.model.ExistenciaBodega
import com.edu.iub.gimapp.domain.model.RegistroCatalogo
import com.edu.iub.gimapp.domain.model.TipoCatalogo

interface CatalogoRepository {
    suspend fun listar(tipo: TipoCatalogo): List<RegistroCatalogo>
    suspend fun guardar(tipo: TipoCatalogo, id: Int?, datos: DatosCatalogo)
    suspend fun existencias(bodegaId: Int): List<ExistenciaBodega>
}
