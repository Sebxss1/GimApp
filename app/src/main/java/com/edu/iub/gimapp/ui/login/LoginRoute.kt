package com.edu.iub.gimapp.ui.login

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.edu.iub.gimapp.BuildConfig

private const val PERMISO_RED_LOCAL = "android.permission.ACCESS_LOCAL_NETWORK"

@Composable
fun LoginRoute(viewModel: LoginViewModel = hiltViewModel()) {
    val contexto = LocalContext.current
    val solicitarPermiso =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) viewModel.entrar() else viewModel.notificarPermisoRedLocal()
        }
    LoginScreen(viewModel.estado, viewModel::correo, viewModel::clave) {
        if (
            BuildConfig.DEBUG && Build.VERSION.SDK_INT >= 37 &&
            ContextCompat.checkSelfPermission(
                contexto,
                PERMISO_RED_LOCAL
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            solicitarPermiso.launch(PERMISO_RED_LOCAL)
        } else {
            viewModel.entrar()
        }
    }
}
