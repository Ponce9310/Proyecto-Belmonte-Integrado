# Belmonte Backend

Backend académico de Belmonte construido con un único proyecto Spring Boot, Java 21, Maven y MySQL (XAMPP).

> Nota de arquitectura: los siete módulos siguientes están organizados dentro de una única aplicación desplegable. Técnicamente esto es un monolito modular, no siete procesos de microservicios independientes. Esta estructura sigue la indicación de mantener un solo backend.

## Módulos

1. `auth`: inicio de sesión, JWT y autenticación.
2. `usuarios`: registro y gestión básica de usuarios.
3. `pasajeros`: perfiles de pasajeros.
4. `conductores`: perfiles de conductores.
5. `administradores`: perfiles administrativos.
6. `ubicaciones`: direcciones y coordenadas.
7. `traslados`: solicitudes de traslado y estados.

Cada módulo contiene `controller`, `service`, `repository`, `model` y `dto`. `config` contiene configuración transversal de seguridad y manejo de errores.

## Requisitos

- JDK 21
- Maven (o Maven Wrapper incluido)
- MySQL en XAMPP con una base de datos llamada `belmonte_backend_db`

## Configuración local

La configuración por defecto usa `localhost:3306`, usuario `root` y contraseña vacía, como entorno local de XAMPP. Se pueden definir `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` y `JWT_EXPIRATION` como variables de entorno. `JWT_SECRET` debe ser una clave Base64 segura de al menos 32 bytes. No se debe publicar una clave JWT real.

Antes de ejecutar, inicia MySQL en XAMPP. La base `belmonte_backend_db` se crea sola si no existe (`createDatabaseIfNotExist=true`) y las tablas las crea Hibernate. `JWT_SECRET` ya trae una clave de desarrollo en `application.properties` (solo para estudio; en otro entorno defínela por variable de entorno). Ejecuta `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

## Cuentas demo

Al iniciar se crean (si no existen) las mismas cuentas de la app Kotlin, con su perfil. Se desactivan con `app.datos-demo=false`.

| Correo | Contraseña | Rol |
|---|---|---|
| admin@gmail.com | Admin2026 | ADMINISTRADOR |
| pasajero@gmail.com | Pasajero123 | PASAJERO |
| dennis@gmail.com | Dennis2026 | CONDUCTOR |
| boris@gmail.com | Boris2026 | CONDUCTOR |

## API inicial

- `POST /api/usuarios/registro`
- `POST /api/auth/login`
- `GET /api/auth/perfil` (requiere JWT)
- CRUD básico para `/api/pasajeros`, `/api/conductores`, `/api/administradores`, `/api/ubicaciones` y `/api/traslados` (requiere JWT).

## Estado

Los módulos CRUD son una primera base de trabajo y requieren pruebas de reglas de negocio y autorización por rol antes de una entrega final. La conexión con Android/Kotlin y Retrofit se realizará en una etapa posterior.

## Módulos y endpoints añadidos

- `GET /api/notificaciones`: el usuario ve sus notificaciones; el administrador ve todas.
- `POST /api/notificaciones`: el administrador crea una notificación.
- `PATCH /api/notificaciones/{id}/leida`: el destinatario o administrador marca como leída.
- `GET /api/historial`: devuelve los traslados finalizados visibles para el usuario autenticado.
- `GET /api/reportes/resumen`: resumen estadístico, solo administrador.

## Permisos de traslados

- Pasajero: crea solicitudes y consulta solamente las que tienen su correo como `solicitanteUsuario`.
- Conductor: consulta traslados asignados a su correo o al nombre completo de su perfil y solo puede cambiar el estado a `En Curso` o `Finalizado`.
- Administrador: consulta, crea, actualiza y elimina traslados, y asigna conductores.

## CRUD por módulo (todo lo que usa la app Kotlin)

| Módulo | Endpoints | Quién |
|---|---|---|
| Auth | `POST /api/auth/login`, `GET /api/auth/perfil` | todos |
| Usuarios | `POST /api/usuarios/registro` (pasajero), `POST/GET/PUT/DELETE /api/usuarios` | registro público; el resto administrador |
| Conductores | `GET/POST/PUT/DELETE /api/conductores` (la lista incluye `correo`) | administrador |
| Traslados | `POST/GET /api/traslados`, `PUT/DELETE /api/traslados/{id}`, `PATCH .../asignar`, `PATCH .../estado` | según rol |
| Pasajeros, Administradores, Ubicaciones | `GET/POST/PUT/DELETE` | administrador |

`POST /api/usuarios` (administrador) crea un usuario con rol `PASAJERO`, `CONDUCTOR` o `ADMINISTRADOR` y su perfil automáticamente. Al eliminar un usuario también se elimina su perfil. El registro público siempre crea pasajeros.

En `postman/Belmonte.postman_collection.json` está la colección lista para importar (67 peticiones con pruebas automáticas). Inicia sesión sola con las cuentas demo, guarda los ids que va creando y genera correos y fechas nuevos en cada ejecución; basta con pulsar Send, o usar Run collection para ejecutarla completa.

## Ubicaciones, historial y reportes

- **Ubicaciones** (lugares frecuentes que el pasajero puede elegir al solicitar un traslado): cualquier usuario con sesión puede consultarlas; solo el administrador crea, edita y elimina. La dirección es obligatoria y la latitud (-90 a 90) y longitud (-180 a 180) se validan (400 si no cumplen).
- **Historial** (`GET /api/historial`): devuelve solo los traslados `Finalizado` que corresponden al usuario (el pasajero ve los suyos, el conductor los que condujo, el administrador todos).
- **Reportes** (`GET /api/reportes/resumen`, administrador): contadores de traslados totales, pendientes, en curso, finalizados y sin conductor asignado.

## Base de datos (XAMPP)

Se usa el MySQL de XAMPP con `jdbc:mysql://localhost:3306/belmonte_backend_db`, usuario `root` y sin contraseña. Si tu XAMPP trae una versión antigua de MariaDB y al iniciar aparece `Unknown system variable 'transaction_isolation'`, cambia la URL en `application.properties` por la línea `jdbc:mariadb://...` que está comentada (el driver ya viene incluido).

## Estados y flujo de un traslado

Mismos estados que la app Kotlin: `Pendiente` → `Asignado` → `En Curso` → `Finalizado`.

- `PATCH /api/traslados/{id}/asignar` (administrador), JSON `{ "conductor": "dennis@gmail.com" }`. Solo funciona con traslados `Pendiente`, el conductor debe existir y no puede tener otro traslado `Asignado` o `En Curso` en la misma fecha y hora.
- `PATCH /api/traslados/{id}/estado` (conductor asignado), JSON `{ "estado": "En Curso" }` o `{ "estado": "Finalizado" }`. Solo se permite `Asignado` → `En Curso` y `En Curso` → `Finalizado`.
- `POST /api/traslados`: origen, destino, fecha y hora son obligatorios; el número de vuelo es opcional.
- `PATCH /api/traslados/{id}/horario` (pasajero dueño o administrador), JSON `{ "fecha": "16/11/2026", "hora": "12:00" }`. Solo con traslados `Pendiente` o `Asignado`; si ya hay conductor, se revisa que no tenga otro traslado a esa hora y se le avisa por notificación.
- Al asignar o cambiar el estado se crean notificaciones automáticas para el pasajero (y para el conductor al asignar).
- Todos los errores devuelven JSON con el mensaje: `{ "error": "texto" }` (la app Kotlin lo muestra tal cual).
- Errores: 400 datos inválidos, 403 sin permiso, 404 no existe, 409 acción no permitida en el estado actual.

Los registros de historial y los reportes se calculan desde la tabla `traslados`; no duplican información. El módulo de notificaciones sí crea la tabla nueva `notificaciones` mediante Hibernate con `ddl-auto=update`.

## Pruebas rápidas de Postman

Inicia sesión en `POST /api/auth/login` y utiliza el JWT devuelto como Bearer Token.

- `GET /api/traslados` con token PASAJERO: solo sus solicitudes.
- `GET /api/traslados` con token CONDUCTOR: solo asignados.
- `GET /api/traslados` con token ADMINISTRADOR: todos.
- `GET /api/historial`: traslados finalizados visibles para el perfil.
- `GET /api/reportes/resumen`: token ADMINISTRADOR.

Para crear notificaciones, usar `POST /api/notificaciones` con un token ADMINISTRADOR y JSON:

```json
{
  "destinatarioCorreo": "dennis@gmail.com",
  "titulo": "Solicitud actualizada",
  "mensaje": "Tu traslado ha sido asignado"
}
```
