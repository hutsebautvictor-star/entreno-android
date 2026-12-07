# Entreno

Base de la práctica final de Android. La app se inspira en el flujo de [openGym](https://github.com/DuarteSantos8/openGym): elegir una rutina, registrar series y consultar el progreso.

## Abrir y ejecutar

1. Clona el repositorio y abre su carpeta raíz en Android Studio Quail 2 (2026.1.2) o una versión posterior compatible con AGP 9.3.
2. Usa el JDK integrado de Android Studio para Gradle (JDK 21 en el entorno de referencia). Instala la plataforma Android SDK 36.1 y los Build Tools 36.0.0 desde el SDK Manager si faltan.
3. Sincroniza Gradle, selecciona la configuración `app` y pulsa **Run** con un emulador o un dispositivo con Android 6.0 (API 23) o posterior.
4. En la pantalla inicial, pulsa **Ver demo**. Room cargará dos rutinas de ejemplo.

Para compilar desde terminal con el JDK y el SDK configurados:

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

El proyecto incluye el Gradle Wrapper 9.5.0. Las versiones de AGP, Kotlin y las dependencias se fijan en `gradle/libs.versions.toml`. KSP se usa durante la compilación para generar el código de Room.

## Reparto

| Bloque | Pantallas | Paquete |
|---|---|---|
| Cuenta y ajustes | Inicio de sesión, registro, perfil y ajustes | `ui.account` |
| Rutinas | Inicio (Mis rutinas), detalle, crear o editar rutina | `ui.routines` |
| Entrenamiento | Entrenamiento activo, historial, progreso | `ui.training` |

Cada persona puede trabajar en una rama para su bloque. Las rutas están reunidas en `EntrenoNavHost.kt`. Las pantallas de detalle, edición y entrenamiento reciben solo el ID de la rutina.

## Qué incluye la base

- Nueve pantallas en Compose con Material 3 y Navigation Compose.
- Rutinas de ejemplo en una base local Room. La pantalla las lee con `LazyColumn` desde el estado del `RoutineViewModel`.
- Flujo `pantalla → ViewModel → Repository → DAO de Room`. La aplicación construye el repositorio y lo entrega al ViewModel mediante su fábrica.
- Contenido desplazable con ancho acotado y centrado en pantallas amplias.

El inicio de sesión y el registro son esquemas. El botón **Ver demo** permite explorar el resto de la app. Quedan por desarrollar la gestión de cuentas, la edición de rutinas, el registro de sesiones y las dos funciones avanzadas previstas: el gráfico de progreso y los recordatorios. Los permisos se incorporarán con la función que los necesite.
