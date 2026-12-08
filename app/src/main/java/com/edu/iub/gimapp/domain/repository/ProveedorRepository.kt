package com.edu.iub.gimapp.domain.repository

import com.edu.iub.gimapp.domain.model.CompraProveedor
import com.edu.iub.gimapp.domain.model.DatosProveedor
import com.edu.iub.gimapp.domain.model.DetalleProveedor
import com.edu.iub.gimapp.domain.model.Proveedor
import java.math.BigDecimal

interface ProveedorRepository {
    suspend fun listar(buscar: String, desplazamiento: Int): List<Proveedor>
    suspend fun detalle(id: Int): DetalleProveedor
    suspend fun compras(id: Int, desplazamiento: Int): List<CompraProveedor>
    suspend fun guardar(id: Int?, datos: DatosProveedor)
    suspend fun asociar(id: Int, productoId: Int, costo: BigDecimal)

    companion object {
        const val TAMANO_PAGINA = 25
    }
}
