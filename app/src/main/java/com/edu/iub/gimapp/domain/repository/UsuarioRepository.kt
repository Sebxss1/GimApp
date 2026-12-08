package com.edu.iub.gimapp.domain.repository

import com.edu.iub.gimapp.domain.model.CuentaUsuario
import com.edu.iub.gimapp.domain.model.DatosCuenta

interface UsuarioRepository {
    suspend fun listar(desplazamiento: Int): List<CuentaUsuario>
    suspend fun crear(datos: DatosCuenta, clave: String): CuentaUsuario
    suspend fun actualizar(id: Int, datos: DatosCuenta): CuentaUsuario
    suspend fun cambiarClave(id: Int, claveActual: String?, claveNueva: String)

    companion object {
        const val PAGINA = 25
    }
}
