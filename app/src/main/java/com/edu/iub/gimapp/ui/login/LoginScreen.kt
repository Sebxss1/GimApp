package com.edu.iub.gimapp.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.edu.iub.gimapp.R
import com.edu.iub.gimapp.ui.components.Pizarra

@Composable
fun LoginScreen(
    estado: LoginUiState,
    correo: (String) -> Unit,
    clave: (String) -> Unit,
    entrar: () -> Unit,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Image(
                painterResource(R.drawable.gim_logo),
                contentDescription = "GIM · Gestión de Inventario Móvil",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(900f / 420f),
                alignment = Alignment.TopCenter,
                contentScale = ContentScale.FillWidth,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = estado.correo, onValueChange = correo, label = { Text("Correo") },
                modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !estado.cargando,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email, imeAction = ImeAction.Next
                ),
            )
            OutlinedTextField(
                value = estado.clave, onValueChange = clave, label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = !estado.cargando,
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = {
                        visible = !visible
                    }) { Text(if (visible) "Ocultar" else "Ver") }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password, imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { entrar() }),
            )
            estado.error?.let {
                Text(
                    it, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth()
                )
            }
            Button(
                onClick = entrar,
                enabled = !estado.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (estado.cargando) "Iniciando sesión…" else "Iniciar sesión")
            }
            Text("¿Olvidaste tu contraseña?", style = MaterialTheme.typography.labelLarge)
            Text(
                "Solicítala al administrador",
                style = MaterialTheme.typography.bodySmall,
                color = Pizarra
            )
        }
    }
}
