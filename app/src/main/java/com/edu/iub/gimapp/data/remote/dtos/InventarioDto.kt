package com.edu.iub.gimapp.data.remote.dtos

import com.edu.iub.gimapp.domain.model.Alerta
import com.edu.iub.gimapp.domain.model.Existencia
import com.edu.iub.gimapp.domain.model.Movimiento
import com.edu.iub.gimapp.domain.model.RegistroCatalogo
import com.edu.iub.gimapp.domain.model.Panel
import com.edu.iub.gimapp.domain.model.Producto
import com.edu.iub.gimapp.domain.model.Usuario
import java.math.BigDecimal

data class LoginDto(val accessToken: String, val usuario: UsuarioDto)
data class UsuarioDto(val id: Int, val nombre: String, val correo: String, val rol: String) {
    fun modelo() = Usuario(id, nombre, correo, rol)
}

data class ProductoDto(
    val id: Int,
    val sku: String,
    val nombre: String,
    val descripcion: String?,
    val stockTotal: BigDecimal,
    val stockMinimo: BigDecimal,
    val costoPromedio: BigDecimal,
    val precioVenta: BigDecimal,
    val activo: Boolean,
    val categoriaId: Int,
    val unidadId: Int,
    val existencias: List<ExistenciaDto>?,
) {
    fun modelo() = Producto(
        id, sku, nombre, descripcion, stockTotal, stockMinimo, costoPromedio, precioVenta,
        activo, categoriaId, unidadId,
    )
}

data class RegistroCatalogoDto(
    val id: Int,
    val nombre: String,
    val activo: Boolean,
    val abreviatura: String?,
    val ubicacion: String?,
) {
    fun modelo() = RegistroCatalogo(id, nombre, activo, abreviatura, ubicacion)
}

data class ExistenciaDto(val bodegaId: Int, val bodegaNombre: String, val cantidad: BigDecimal) {
    fun modelo() = Existencia(bodegaId, bodegaNombre, cantidad)
}

data class PanelDto(
    val productosActivos: Int,
    val valorInventario: BigDecimal,
    val productosBajoMinimo: Int,
    val movimientosHoy: Int,
    val ultimosMovimientos: List<MovimientoDto>,
) {
    fun modelo(alertas: List<AlertaDto>) = Panel(
        productosActivos, valorInventario, productosBajoMinimo, movimientosHoy,
        ultimosMovimientos.map { it.modelo() }, alertas.map { it.modelo() },
    )
}

data class MovimientoDto(
    val id: Int,
    val tipo: String,
    val cantidad: BigDecimal,
    val fecha: String
) {
    fun modelo() = Movimiento(id, tipo, cantidad, fecha)
}

data class AlertaDto(
    val productoId: Int,
    val nombre: String,
    val stockTotal: BigDecimal,
    val stockMinimo: BigDecimal
) {
    fun modelo() = Alerta(productoId, nombre, stockTotal, stockMinimo)
}

data class ErrorDto(val mensaje: String?, val codigo: String?)
