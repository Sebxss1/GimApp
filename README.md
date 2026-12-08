# GIM para Android

La app permite iniciar y cerrar sesión, consultar el panel y buscar productos
por nombre o SKU. En el detalle se muestran las existencias por bodega, el
stock mínimo y el costo promedio calculado por el backend. Los administradores
y bodegueros pueden crear y editar productos, así como desactivarlos o
reactivarlos con el interruptor del formulario. El rol de consulta puede verlos.

En **Más → Catálogos**, todos los roles pueden consultar categorías, unidades y
bodegas. Dentro de **Bodegas**, la opción **Ver existencias** muestra los
productos y sus cantidades. El administrador puede agregar, editar y cambiar
el estado de los registros de los tres catálogos.

En **Más → Proveedores** se puede buscar por nombre o NIT y consultar los productos
asociados y el historial de compras. Los administradores y bodegueros pueden
crear y editar proveedores, cambiar su estado y administrar los costos de
referencia de los productos asociados.

En **Entradas**, filtra las compras por fechas, proveedor, bodega y estado.
Administradores y bodegueros pueden registrar una compra con varias líneas,
guardarla como borrador o confirmarla para incrementar el stock. Desde el
detalle, un administrador puede anular una entrada confirmada e indicar el
motivo, sujeto a las existencias disponibles para revertirla.

En **Salidas**, consulta los despachos por fechas, bodega,
motivo y estado. Administradores y bodegueros pueden registrar salidas de
varios productos. La app muestra el saldo de la bodega y el backend valida
las cantidades al confirmar. Un administrador puede anular la salida con
un motivo, lo que devuelve las cantidades a la bodega.

En **Más → Movimientos**, consulta el historial, los traslados y
los conteos físicos. Cada producto tiene un acceso a su **Kardex**. Los
administradores y bodegueros pueden registrar traslados y conteos. El
administrador puede aprobar o anular un ajuste con motivo y consultar
la auditoría. Si FastAPI está ejecutándose desde una versión anterior,
reinícialo para habilitar la anulación de conteos.

En **Inicio → Ver reportes**, consulta la valorización del inventario por
categoría o bodega, los totales de movimientos y la mayor y menor rotación.
Movimientos y rotación admiten un período. Desde **Alertas de stock → Ver
todas**, consulta los productos en o por debajo del mínimo y abre su detalle.

En **Más → Usuarios**, el administrador puede crear cuentas, editar sus roles
y estados y restablecer contraseñas. Cualquier usuario puede cambiar su propia
contraseña en **Más → Cambiar contraseña** indicando la actual.

## Ejecutar en el emulador

Instale Android Studio con la plataforma Android SDK 37. Configure PostgreSQL
y prepare los datos de demostración siguiendo el
[README del backend](https://github.com/Sebxss1/gim-backend#readme).

Inicie FastAPI desde la carpeta del backend, con su conexión a Neon ya configurada:

```powershell
.\.venv\Scripts\python.exe -m uvicorn app.main:app --host 0.0.0.0 --port 8000
```

Abra `GimApp` en Android Studio, sincronice Gradle y ejecute la variante
`debug`. El emulador conecta con el equipo anfitrión en
`http://10.0.2.2:8000/`.

En Android 17 o superior, permita el acceso a la red local cuando la app lo
solicite al iniciar sesión. Si ya denegó el permiso, puede habilitarlo desde
**Ajustes > Apps > GIM > Permisos**.

Si la base de desarrollo tiene los datos del seed, puede entrar con
`admin@gim.com` y la contraseña `Admin1234`.

Para un dispositivo físico de desarrollo, defina `gimApiUrl` en su
`gradle.properties` local de Gradle con la IP del equipo donde ejecuta FastAPI.
El teléfono y el equipo deben estar en la misma red y el puerto del servidor
debe estar accesible. La variante `release` requiere una URL HTTPS.

## Código

`navigation` contiene las rutas. Cada pantalla agrupa su `Route`, `Screen`,
`UiState` y `ViewModel`. Las interfaces Retrofit y sus DTO están en
`data/remote`, las implementaciones de repositorio en `data/repository` y
la configuración de Hilt en `di`. La sesión vive en memoria durante el uso
de la app.
