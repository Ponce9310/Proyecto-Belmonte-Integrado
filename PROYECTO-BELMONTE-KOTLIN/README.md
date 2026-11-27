# Belmonte - App Android (Kotlin)

App de solicitud y gestión de traslados. Consume el backend Spring Boot + MySQL (`PROYECTO-BELMONTE-BACKEND`).

## Funciones por rol

| Rol | Qué puede hacer |
|---|---|
| Cualquier persona | Iniciar sesión o **crear una cuenta** de pasajero |
| Pasajero | Solicitar traslados (eligiendo ubicaciones guardadas o escribiendo la dirección), ver sus solicitudes, **modificar fecha y hora** mientras estén Pendientes o Asignadas |
| Conductor | Ver sus traslados asignados, iniciarlos y finalizarlos, escanear el QR |
| Administrador | Asignar conductores, **editar y eliminar** solicitudes, gestionar usuarios y conductores, gestionar ubicaciones, ver reportes e historial |

Estados de un traslado: `Pendiente → Asignado → En Curso → Finalizado`.

## Cómo ejecutarla

1. Inicia **MySQL en XAMPP** y ejecuta el backend (`BelmonteBackendApplication`, puerto 8080).
2. Abre esta carpeta en **Android Studio** y espera el Sync de Gradle.
3. Ejecuta en un emulador con **API 26 o superior**. La URL del backend está en `data/remote/ApiConfig.kt` (`10.0.2.2` es el PC visto desde el emulador). Con un celular real, usa la IP de tu PC y agrégala en `res/xml/network_security_config.xml`.

## Cuentas de prueba

| Correo | Contraseña | Rol |
|---|---|---|
| admin@gmail.com | Admin2026 | Administrador |
| pasajero@gmail.com | Pasajero123 | Pasajero |
| dennis@gmail.com | Dennis2026 | Conductor |
| boris@gmail.com | Boris2026 | Conductor |

## Estructura

- `view/`: pantallas (Jetpack Compose).
- `viewmodel/`: estado de las pantallas.
- `data/repository/`: reglas de acceso a datos.
- `data/remote/`: Retrofit (`ApiService`, modelos, token de sesión, manejo de errores).
- `navigation/`: rutas y navegación.

## Notas

- La sesión usa un token JWT que se envía en cada petición.
- Las pantallas de traslados se refrescan solas cada 5 segundos.
- Los archivos de Room (`data/database`, DAO) quedaron de la versión local y ya no se usan para los traslados.
