package com.example.entreno.ui.account

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.entreno.ui.OutlineSection
import com.example.entreno.ui.Screen
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import com.example.entreno.data.Settings
import com.example.entreno.data.ThemeMode
import com.example.entreno.data.WeightUnit

@Composable
fun LoginScreen(
    state: AccountUiState,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit,
    onOpenDemo: () -> Unit,
) {
    if (state.isCheckingSession) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Screen("Entreno") {
        Text("Inicio de sesión")
        AccountField("Correo electrónico", email, { email = it })
        AccountField("Contraseña", password, { password = it }, isPassword = true)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { onLogin(email, password) },
            enabled = !state.isLoading && email.isNotBlank() && password.isNotBlank(),
        ) { Text(if (state.isLoading) "Entrando..." else "Iniciar sesión") }
        TextButton(onClick = onRegister) { Text("Crear cuenta") }
        Button(onClick = onOpenDemo) { Text("Ver demo") }
    }
}

@Composable
fun RegisterScreen(
    state: AccountUiState,
    onRegister: (String, String, String) -> Unit,
    onBack: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Screen("Crear cuenta", onBack) {
        AccountField("Nombre", name, { name = it })
        AccountField("Correo electrónico", email, { email = it })
        AccountField("Contraseña", password, { password = it }, isPassword = true)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { onRegister(name, email, password) },
            enabled = !state.isLoading && name.isNotBlank() && email.isNotBlank() && password.isNotBlank(),
        ) { Text(if (state.isLoading) "Creando cuenta..." else "Registrarse") }
    }
}

@Composable
fun ProfileScreen(
    state: AccountUiState,
    settings: Settings,
    onSaveName: (String) -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onWeightUnit: (WeightUnit) -> Unit,
    onLogout: () -> Unit,
) {
    val user = state.currentUser

    Screen("Perfil y ajustes") {
        if (user == null) {
            OutlineSection("Perfil", "Usuario de demostración")
        } else {
            OutlineSection(user.name, user.email)

            var name by rememberSaveable(user.id) { mutableStateOf(user.name) }
            AccountField("Nombre", name, { name = it })
            Button(
                onClick = { onSaveName(name) },
                enabled = name.isNotBlank() && name.trim() != user.name,
            ) { Text("Guardar nombre") }
        }

        Text("Tema", style = MaterialTheme.typography.titleMedium)
        ChoiceRow(
            options = listOf(
                ThemeMode.SYSTEM to "Sistema",
                ThemeMode.LIGHT to "Claro",
                ThemeMode.DARK to "Oscuro",
            ),
            selected = settings.themeMode,
            onSelect = onThemeMode,
        )

        Text("Unidades de peso", style = MaterialTheme.typography.titleMedium)
        ChoiceRow(
            options = listOf(WeightUnit.KG to "kg", WeightUnit.LB to "lb"),
            selected = settings.weightUnit,
            onSelect = onWeightUnit,
        )

        OutlineSection("Recordatorio de entrenamiento", "Aquí se configurarán el día y la hora.")

        TextButton(onClick = onLogout) {
            Text(if (user == null) "Salir de la demo" else "Cerrar sesión")
        }
    }
}

@Composable
private fun <T> ChoiceRow(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (value, label) ->
            SegmentedButton(
                selected = value == selected,
                onClick = { onSelect(value) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
            ) { Text(label) }
        }
    }
}

@Composable
private fun AccountField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isPassword: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(),
    )
}