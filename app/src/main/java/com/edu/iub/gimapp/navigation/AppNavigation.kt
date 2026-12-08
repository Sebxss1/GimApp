package com.edu.iub.gimapp.navigation

import android.net.Uri
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.edu.iub.gimapp.R
import com.edu.iub.gimapp.domain.model.Usuario
import com.edu.iub.gimapp.domain.repository.SesionRepository
import com.edu.iub.gimapp.ui.catalogos.CatalogosRoute
import com.edu.iub.gimapp.ui.catalogos.existencias.ExistenciasRoute
import com.edu.iub.gimapp.ui.entradas.detalle.EntradaDetalleRoute
import com.edu.iub.gimapp.ui.entradas.formulario.EntradaFormularioRoute
import com.edu.iub.gimapp.ui.entradas.listado.EntradasRoute
import com.edu.iub.gimapp.ui.login.LoginRoute
import com.edu.iub.gimapp.ui.movimientos.conteo.ConteoRoute
import com.edu.iub.gimapp.ui.movimientos.formulario.MovimientoFormularioRoute
import com.edu.iub.gimapp.ui.movimientos.kardex.KardexRoute
import com.edu.iub.gimapp.ui.movimientos.listado.MovimientosRoute
import com.edu.iub.gimapp.ui.mas.MasScreen
import com.edu.iub.gimapp.ui.panel.PanelRoute
import com.edu.iub.gimapp.ui.productos.detalle.ProductoDetalleRoute
import com.edu.iub.gimapp.ui.productos.formulario.ProductoFormularioRoute
import com.edu.iub.gimapp.ui.productos.listado.ProductosRoute
import com.edu.iub.gimapp.ui.proveedores.detalle.ProveedorDetalleRoute
import com.edu.iub.gimapp.ui.proveedores.formulario.ProveedorFormularioRoute
import com.edu.iub.gimapp.ui.proveedores.listado.ProveedoresRoute
import com.edu.iub.gimapp.ui.reportes.ReportesRoute
import com.edu.iub.gimapp.ui.salidas.detalle.SalidaDetalleRoute
import com.edu.iub.gimapp.ui.salidas.formulario.SalidaFormularioRoute
import com.edu.iub.gimapp.ui.salidas.listado.SalidasRoute
import com.edu.iub.gimapp.ui.usuarios.clave.UsuarioClaveRoute
import com.edu.iub.gimapp.ui.usuarios.listado.UsuariosRoute

private const val INICIO = "inicio"
private const val PRODUCTOS = "productos"
private const val DETALLE = "productos/{productoId}"
private const val NUEVO = "productos/nuevo"
private const val EDITAR = "productos/{productoId}/editar"
private const val CATALOGOS = "catalogos"
private const val EXISTENCIAS = "bodegas/{bodegaId}/existencias?nombre={nombre}"
private const val PROVEEDORES = "proveedores"
private const val PROVEEDOR_DETALLE = "proveedores/{proveedorId}"
private const val PROVEEDOR_NUEVO = "proveedores/nuevo"
private const val PROVEEDOR_EDITAR = "proveedores/{proveedorId}/editar"
private const val ENTRADAS = "entradas"
private const val ENTRADA_NUEVA = "entradas/nueva"
private const val ENTRADA_DETALLE = "entradas/{entradaId}"
private const val MAS = "mas"
private const val SALIDAS = "salidas"
private const val SALIDA_NUEVA = "salidas/nueva"
private const val SALIDA_DETALLE = "salidas/{salidaId}"
private const val MOVIMIENTOS = "movimientos"
private const val MOVIMIENTO_NUEVO = "movimientos/nuevo/{esConteo}"
private const val CONTEO_DETALLE = "movimientos/conteos/{conteoId}"
private const val KARDEX = "productos/{productoId}/kardex"
private const val REPORTES = "reportes?alertas={alertas}"
private const val USUARIOS = "usuarios"
private const val USUARIO_CLAVE = "usuarios/{usuarioId}/clave?nombre={nombre}"

private val pestanas = listOf(
    Triple(INICIO, "Inicio", R.drawable.gim_inicio),
    Triple(PRODUCTOS, "Productos", R.drawable.gim_productos),
    Triple(ENTRADAS, "Entradas", R.drawable.gim_entradas),
    Triple(SALIDAS, "Salidas", R.drawable.gim_salidas),
    Triple(MAS, "Más", R.drawable.gim_mas),
)

@Composable
fun AppNavigation(sesion: SesionRepository) {
    val usuario by sesion.usuario.collectAsStateWithLifecycle()
    val actual = usuario
    if (actual == null) {
        val nav = rememberNavController()
        Scaffold(containerColor = MaterialTheme.colorScheme.background) { espacio ->
            NavHost(nav, startDestination = "login", modifier = Modifier.padding(espacio)) {
                composable("login") { LoginRoute() }
            }
        }
    } else {
        key(actual.id) { InventarioNavigation(actual, sesion::salir) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InventarioNavigation(usuario: Usuario, salir: () -> Unit) {
    val nav = rememberNavController()
    var revisionProductos by rememberSaveable { mutableIntStateOf(0) }
    var revisionProveedores by rememberSaveable { mutableIntStateOf(0) }
    var revisionEntradas by rememberSaveable { mutableIntStateOf(0) }
    var revisionSalidas by rememberSaveable { mutableIntStateOf(0) }
    val entrada by nav.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route
    val pestanaPrincipal = pestanas.any { it.first == ruta }
    val volver = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val puedeEditarProductos = usuario.rol == "administrador" || usuario.rol == "bodeguero"
    val administraUsuarios = usuario.rol == "administrador"
    val enFormulario = ruta in listOf(
        NUEVO,
        EDITAR,
        PROVEEDOR_NUEVO,
        PROVEEDOR_EDITAR,
        ENTRADA_NUEVA,
        SALIDA_NUEVA,
        MOVIMIENTO_NUEVO
    )

    fun cambiarPestana(destino: String) {
        nav.navigate(destino) {
            popUpTo(INICIO) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun abrirProducto(id: Int) = nav.navigate("productos/$id")
    fun abrirKardex(id: Int) = nav.navigate("productos/$id/kardex")
    fun abrirClave(id: Int, nombre: String) =
        nav.navigate("usuarios/$id/clave?nombre=${Uri.encode(nombre)}")

    fun productoGuardado() {
        revisionProductos++
        nav.popBackStack()
    }

    fun proveedorGuardado() {
        revisionProveedores++
        nav.popBackStack()
    }

    fun entradaModificada() {
        revisionEntradas++
        revisionProductos++
    }

    fun salidaModificada() {
        revisionSalidas++
        revisionProductos++
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                title = {
                    Text(
                        when (ruta) {
                            DETALLE -> "Detalle del producto"
                            NUEVO -> "Nuevo producto"
                            EDITAR -> "Editar producto"
                            PRODUCTOS -> "Productos"
                            CATALOGOS -> "Catálogos"
                            EXISTENCIAS -> "Existencias por bodega"
                            PROVEEDORES -> "Proveedores"
                            PROVEEDOR_DETALLE -> "Detalle del proveedor"
                            PROVEEDOR_NUEVO -> "Nuevo proveedor"
                            PROVEEDOR_EDITAR -> "Editar proveedor"
                            ENTRADAS -> "Entradas"
                            ENTRADA_NUEVA -> "Nueva entrada"
                            ENTRADA_DETALLE -> "Detalle de entrada"
                            MAS -> "Más"
                            SALIDAS -> "Salidas"
                            SALIDA_NUEVA -> "Nueva salida"
                            SALIDA_DETALLE -> "Detalle de salida"
                            MOVIMIENTOS -> "Movimientos"
                            MOVIMIENTO_NUEVO -> if (entrada?.arguments?.getBoolean("esConteo") == true) "Nuevo conteo" else "Nuevo traslado"
                            CONTEO_DETALLE -> "Conteo físico"
                            KARDEX -> "Kardex"
                            REPORTES -> "Reportes y alertas"
                            USUARIOS -> "Usuarios"
                            USUARIO_CLAVE -> if (entrada?.arguments?.getInt("usuarioId") == usuario.id) {
                                "Cambiar contraseña"
                            } else {
                                "Restablecer contraseña"
                            }

                            else -> "GIM"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    if (ruta != null && !pestanaPrincipal) {
                        IconButton(onClick = { if (volver != null) volver.onBackPressed() else nav.popBackStack() }) {
                            Icon(
                                painterResource(R.drawable.gim_volver),
                                contentDescription = "Volver"
                            )
                        }
                    }
                },
                actions = {
                    if (!enFormulario && ruta !in listOf(
                            ENTRADA_DETALLE,
                            SALIDA_DETALLE,
                            CONTEO_DETALLE,
                            USUARIO_CLAVE
                        )
                    ) {
                        TextButton(onClick = salir) { Text("Cerrar sesión") }
                    }
                },
            )
        },
        bottomBar = {
            if (pestanaPrincipal) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    pestanas.forEach { (destino, titulo, icono) ->
                        NavigationBarItem(
                            selected = ruta == destino,
                            onClick = { if (ruta != destino) cambiarPestana(destino) },
                            icon = { Icon(painterResource(icono), contentDescription = null) },
                            label = { Text(titulo, maxLines = 1) },
                        )
                    }
                }
            }
        },
    ) { espacio ->
        NavHost(
            nav,
            startDestination = INICIO,
            modifier = Modifier
                .fillMaxSize()
                .padding(espacio)
        ) {
            composable(INICIO) {
                PanelRoute(
                    usuario, ::abrirProducto, abrirReportes = { nav.navigate("reportes") },
                    abrirAlertas = { nav.navigate("reportes?alertas=true") },
                )
            }
            composable(REPORTES, arguments = listOf(navArgument("alertas") {
                type = NavType.BoolType
                defaultValue = false
            })) {
                ReportesRoute(abrirProducto = ::abrirProducto, revision = revisionProductos)
            }
            composable(MAS) {
                MasScreen(
                    catalogos = { nav.navigate(CATALOGOS) },
                    proveedores = { nav.navigate(PROVEEDORES) },
                    movimientos = { nav.navigate(MOVIMIENTOS) },
                    usuarios = if (administraUsuarios) ({ nav.navigate(USUARIOS) }) else null,
                    cambiarClave = { abrirClave(usuario.id, usuario.nombre) },
                )
            }
            if (administraUsuarios) {
                composable(USUARIOS) { UsuariosRoute(usuario, ::abrirClave) }
            }
            composable(
                USUARIO_CLAVE, arguments = listOf(
                    navArgument("usuarioId") { type = NavType.IntType },
                    navArgument("nombre") {
                        type = NavType.StringType
                        defaultValue = "Usuario"
                    },
                )
            ) { destino ->
                UsuarioClaveRoute(
                    nombre = destino.arguments?.getString("nombre") ?: "Usuario",
                    volver = { nav.popBackStack() },
                )
            }
            composable(MOVIMIENTOS) {
                MovimientosRoute(
                    administra = usuario.rol == "administrador",
                    puedeRegistrar = puedeEditarProductos,
                    revision = revisionProductos,
                    abrirConteo = { id -> nav.navigate("movimientos/conteos/$id") },
                    abrirKardex = ::abrirKardex,
                    nuevo = { esConteo -> nav.navigate("movimientos/nuevo/$esConteo") },
                )
            }
            composable(
                CONTEO_DETALLE,
                arguments = listOf(navArgument("conteoId") { type = NavType.IntType })
            ) {
                ConteoRoute(
                    administra = usuario.rol == "administrador", kardex = ::abrirKardex,
                    cambio = { revisionProductos++ },
                )
            }
            composable(
                KARDEX,
                arguments = listOf(navArgument("productoId") { type = NavType.IntType })
            ) {
                KardexRoute()
            }
            composable(SALIDAS) {
                SalidasRoute(
                    abrir = { id -> nav.navigate("salidas/$id") },
                    crear = if (puedeEditarProductos) ({ nav.navigate(SALIDA_NUEVA) }) else null,
                    revision = revisionSalidas,
                )
            }
            composable(
                SALIDA_DETALLE,
                arguments = listOf(navArgument("salidaId") { type = NavType.IntType })
            ) {
                SalidaDetalleRoute(
                    puedeAnular = usuario.rol == "administrador", abrirProducto = ::abrirProducto,
                    alCambiar = ::salidaModificada,
                )
            }
            composable(ENTRADAS) {
                EntradasRoute(
                    abrir = { id -> nav.navigate("entradas/$id") },
                    crear = if (puedeEditarProductos) ({ nav.navigate(ENTRADA_NUEVA) }) else null,
                    revision = revisionEntradas,
                )
            }
            composable(
                ENTRADA_DETALLE,
                arguments = listOf(navArgument("entradaId") { type = NavType.IntType })
            ) {
                EntradaDetalleRoute(
                    puedeConfirmar = puedeEditarProductos,
                    puedeAnular = usuario.rol == "administrador",
                    abrirProducto = ::abrirProducto,
                    alCambiar = ::entradaModificada,
                )
            }
            composable(PROVEEDORES) {
                ProveedoresRoute(
                    abrir = { id -> nav.navigate("proveedores/$id") },
                    crear = if (puedeEditarProductos) ({ nav.navigate(PROVEEDOR_NUEVO) }) else null,
                    revision = revisionProveedores,
                )
            }
            composable(
                PROVEEDOR_DETALLE,
                arguments = listOf(navArgument("proveedorId") { type = NavType.IntType }),
            ) { destino ->
                val id = checkNotNull(destino.arguments).getInt("proveedorId")
                ProveedorDetalleRoute(
                    editar = if (puedeEditarProductos) ({ nav.navigate("proveedores/$id/editar") }) else null,
                    abrirProducto = ::abrirProducto,
                    abrirEntrada = { entradaId -> nav.navigate("entradas/$entradaId") },
                    revision = revisionProveedores,
                    revisionCompras = revisionEntradas,
                )
            }
            composable(CATALOGOS) {
                CatalogosRoute(
                    puedeAdministrar = usuario.rol == "administrador",
                    abrirBodega = { id, nombre ->
                        nav.navigate("bodegas/$id/existencias?nombre=${Uri.encode(nombre)}")
                    },
                )
            }
            composable(
                EXISTENCIAS,
                arguments = listOf(
                    navArgument("bodegaId") { type = NavType.IntType },
                    navArgument("nombre") {
                        type = NavType.StringType
                        defaultValue = "Bodega"
                    },
                ),
            ) { entradaBodega ->
                ExistenciasRoute(
                    entradaBodega.arguments?.getString("nombre") ?: "Bodega",
                    ::abrirProducto
                )
            }
            composable(PRODUCTOS) {
                ProductosRoute(
                    abrirProducto = ::abrirProducto,
                    crearProducto = if (puedeEditarProductos) ({ nav.navigate(NUEVO) }) else null,
                    revision = revisionProductos,
                )
            }
            composable(
                DETALLE,
                arguments = listOf(navArgument("productoId") { type = NavType.IntType })
            ) {
                val id = checkNotNull(it.arguments).getInt("productoId")
                ProductoDetalleRoute(
                    editar = if (puedeEditarProductos) ({ nav.navigate("productos/$id/editar") }) else null,
                    kardex = { abrirKardex(id) },
                    revision = revisionProductos,
                )
            }
            if (puedeEditarProductos) {
                composable(
                    MOVIMIENTO_NUEVO,
                    arguments = listOf(navArgument("esConteo") { type = NavType.BoolType })
                ) {
                    MovimientoFormularioRoute(
                        guardado = { esConteo, id ->
                            revisionProductos++
                            if (esConteo) {
                                nav.navigate("movimientos/conteos/$id") {
                                    popUpTo(MOVIMIENTO_NUEVO) { inclusive = true }
                                }
                            } else nav.popBackStack()
                        },
                        cancelar = { nav.popBackStack() },
                    )
                }
                composable(SALIDA_NUEVA) {
                    SalidaFormularioRoute(
                        guardada = { id ->
                            salidaModificada()
                            nav.navigate("salidas/$id") {
                                popUpTo(SALIDA_NUEVA) {
                                    inclusive = true
                                }
                            }
                        },
                        cancelar = { nav.popBackStack() },
                    )
                }
                composable(ENTRADA_NUEVA) {
                    EntradaFormularioRoute(
                        guardada = { id ->
                            entradaModificada()
                            nav.navigate("entradas/$id") {
                                popUpTo(ENTRADA_NUEVA) {
                                    inclusive = true
                                }
                            }
                        },
                        cancelar = { nav.popBackStack() },
                    )
                }
                composable(PROVEEDOR_NUEVO) {
                    ProveedorFormularioRoute(
                        alGuardar = ::proveedorGuardado,
                        cancelar = { nav.popBackStack() })
                }
                composable(
                    PROVEEDOR_EDITAR,
                    arguments = listOf(navArgument("proveedorId") { type = NavType.IntType }),
                ) {
                    ProveedorFormularioRoute(
                        alGuardar = ::proveedorGuardado,
                        cancelar = { nav.popBackStack() })
                }
                composable(NUEVO) {
                    ProductoFormularioRoute(
                        alGuardar = ::productoGuardado,
                        cancelar = { nav.popBackStack() })
                }
                composable(
                    EDITAR,
                    arguments = listOf(navArgument("productoId") { type = NavType.IntType })
                ) {
                    ProductoFormularioRoute(
                        alGuardar = ::productoGuardado,
                        cancelar = { nav.popBackStack() })
                }
            }
        }
    }
}
