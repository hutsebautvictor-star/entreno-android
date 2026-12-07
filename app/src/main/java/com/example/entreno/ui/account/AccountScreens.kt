package com.example.entreno.ui.account

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.entreno.ui.OutlineSection
import com.example.entreno.ui.Screen

@Composable
fun LoginScreen(onRegister: () -> Unit, onOpenDemo: () -> Unit) {
    Screen("Entreno") {
        Text("Inicio de sesión")
        AccountField("Correo electrónico")
        AccountField("Contraseña")
        Button(onClick = {}, enabled = false) { Text("Iniciar sesión") }
        TextButton(onClick = onRegister) { Text("Crear cuenta") }
        Button(onClick = onOpenDemo) { Text("Ver demo") }
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit) {
    Screen("Crear cuenta", onBack) {
        AccountField("Nombre")
        AccountField("Correo electrónico")
        AccountField("Contraseña")
        Button(onClick = {}, enabled = false) { Text("Registrarse") }
    }
}

@Composable
fun ProfileScreen(onExitDemo: () -> Unit) {
    Screen("Perfil y ajustes") {
        OutlineSection("Perfil", "Usuario de demostración")
        OutlineSection("Recordatorio de entrenamiento", "Aquí se configurarán el día y la hora.")
        TextButton(onClick = onExitDemo) { Text("Salir de la demo") }
    }
}

@Composable
private fun AccountField(label: String) {
    OutlinedTextField(
        value = "",
        onValueChange = {},
        label = { Text(label) },
        enabled = false,
        modifier = Modifier.fillMaxWidth(),
    )
}
