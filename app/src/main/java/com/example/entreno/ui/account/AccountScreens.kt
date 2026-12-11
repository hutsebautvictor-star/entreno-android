package com.example.entreno.ui.account

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.entreno.data.Settings
import com.example.entreno.data.ThemeMode
import com.example.entreno.data.WeightUnit
import com.example.entreno.ui.OutlineSection
import com.example.entreno.ui.Screen
import android.app.TimePickerDialog
import android.os.Build
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import java.util.Calendar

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
    onPhotoTaken: (Bitmap) -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onWeightUnit: (WeightUnit) -> Unit,
    onReminderChange: (Set<Int>, Int, Int) -> Unit,
    onLogout: () -> Unit,
) {
    val user = state.currentUser

    Screen("Perfil y ajustes") {
        if (user == null) {
            OutlineSection("Perfil", "Usuario de demostración")
        } else {
            ProfilePhoto(state.photo, onPhotoTaken)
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

        ReminderSection(settings, onReminderChange)

        TextButton(onClick = onLogout) {
            Text(if (user == null) "Salir de la demo" else "Cerrar sesión")
        }
    }
}

@Composable
private fun ProfilePhoto(photo: Bitmap?, onPhotoTaken: (Bitmap) -> Unit) {
    val context = LocalContext.current
    var permissionDenied by rememberSaveable { mutableStateOf(false) }

    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) onPhotoTaken(bitmap)
    }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
        if (granted) takePhoto.launch(null)
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (photo != null) {
            Image(
                bitmap = photo.asImageBitmap(),
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(120.dp).clip(CircleShape),
            )
        } else {
            Box(
                Modifier.size(120.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) { Text("Sin foto") }
        }
        TextButton(onClick = {
            val hasPermission = context.checkSelfPermission(Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
            if (hasPermission) takePhoto.launch(null) else askPermission.launch(Manifest.permission.CAMERA)
        }) { Text(if (photo == null) "Hacer foto" else "Cambiar foto") }
        if (permissionDenied) {
            Text(
                "Sin permiso de cámara no se puede hacer la foto. Puedes activarlo en los ajustes del móvil.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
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

@Composable
private fun ReminderSection(settings: Settings, onReminderChange: (Set<Int>, Int, Int) -> Unit) {
    val context = LocalContext.current
    var permissionDenied by rememberSaveable { mutableStateOf(false) }
    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
    }
    val days = listOf(
        Calendar.MONDAY to "L", Calendar.TUESDAY to "M", Calendar.WEDNESDAY to "X",
        Calendar.THURSDAY to "J", Calendar.FRIDAY to "V", Calendar.SATURDAY to "S",
        Calendar.SUNDAY to "D",
    )

    Text("Recordatorio de entrenamiento", style = MaterialTheme.typography.titleMedium)
    MultiChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        days.forEachIndexed { index, (day, label) ->
            val selected = day in settings.reminderDays
            SegmentedButton(
                checked = selected,
                onCheckedChange = {
                    val newDays = if (selected) settings.reminderDays - day else settings.reminderDays + day
                    onReminderChange(newDays, settings.reminderHour, settings.reminderMinute)
                    val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                            PackageManager.PERMISSION_GRANTED
                    if (newDays.isNotEmpty() && needsPermission) {
                        askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                shape = SegmentedButtonDefaults.itemShape(index, days.size),
                icon = {},
            ) { Text(label) }
        }
    }
    TextButton(onClick = {
        TimePickerDialog(
            context,
            { _, hour, minute -> onReminderChange(settings.reminderDays, hour, minute) },
            settings.reminderHour,
            settings.reminderMinute,
            true,
        ).show()
    }) { Text("Hora: %02d:%02d".format(settings.reminderHour, settings.reminderMinute)) }
    Text(
        if (settings.reminderDays.isEmpty()) "Elige al menos un día para activar el recordatorio."
        else "Te avisaremos los días marcados a esa hora.",
        style = MaterialTheme.typography.bodySmall,
    )
    if (permissionDenied) {
        Text(
            "Sin permiso de notificaciones no recibirás los avisos. Puedes activarlo en los ajustes del móvil.",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}