package com.edu.iub.gimapp.data.repository

import com.edu.iub.gimapp.data.remote.UsuarioApi
import com.edu.iub.gimapp.data.remote.request.ClaveRequest
import com.edu.iub.gimapp.data.remote.request.UsuarioActualizarRequest
import com.edu.iub.gimapp.data.remote.request.UsuarioCrearRequest
import com.edu.iub.gimapp.domain.model.DatosCuenta
import com.edu.iub.gimapp.domain.repository.UsuarioRepository
import javax.inject.Inject
import retrofit2.HttpException

class UsuarioRepositoryImpl @Inject constructor(
    private val api: UsuarioApi,
    private val solicitudes: Solicitudes,
    private val sesion: SesionActual,
) : UsuarioRepository {
    override suspend fun listar(desplazamiento: Int) = solicitudes.ejecutar {
        api.listar(UsuarioRepository.PAGINA, desplazamiento).map { it.modelo() }
    }

    override suspend fun crear(datos: DatosCuenta, clave: String) = solicitudes.ejecutar {
        api.crear(UsuarioCrearRequest(datos.nombre, datos.correo, clave, datos.rol.codigo)).modelo()
    }

    override suspend fun actualizar(id: Int, datos: DatosCuenta) = solicitudes.ejecutar {
        val token = sesion.token
        val cuenta = api.actualizar(
            id,
            UsuarioActualizarRequest(datos.nombre, datos.correo, datos.rol.codigo, datos.activo),
        ).modelo()
        sesion.sincronizarCuenta(token, cuenta)
        cuenta
    }

    override suspend fun cambiarClave(id: Int, claveActual: String?, claveNueva: String) {
        solicitudes.ejecutar {
            val respuesta = api.cambiarClave(id, ClaveRequest(claveActual, claveNueva))
            if (!respuesta.isSuccessful) throw HttpException(respuesta)
        }
    }
}
