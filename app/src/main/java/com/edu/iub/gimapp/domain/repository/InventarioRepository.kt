package com.edu.iub.gimapp.domain.repository

import com.edu.iub.gimapp.domain.model.DetalleProducto
import com.edu.iub.gimapp.domain.model.CatalogosProducto
import com.edu.iub.gimapp.domain.model.DatosProducto
import com.edu.iub.gimapp.domain.model.Panel
import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.domain.model.Usuario
import kotlinx.coroutines.flow.StateFlow

interface SesionRepository {
    val usuario: StateFlow<Usuario?>
    suspend fun entrar(correo: String, clave: String)
    fun salir()
}

interface InventarioRepository {
    suspend fun panel(): Panel
    suspend fun productos(
        buscar: String,
        activo: Boolean?,
        bajoMinimo: Boolean,
        desplazamiento: Int
    ): List<Producto>

    suspend fun producto(id: Int): DetalleProducto
    suspend fun catalogosProducto(): CatalogosProducto
    suspend fun guardarProducto(id: Int?, datos: DatosProducto)

    companion object {
        const val TAMANO_PAGINA = 25
    }
}

class ErrorGim(message: String) : Exception(message)
