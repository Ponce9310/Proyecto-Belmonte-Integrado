# 🏢 Proyecto Belmonte Integrado

Solución integral compuesta por una aplicación móvil nativa en Android (**Kotlin**) y su respectivo servicio **Backend**, diseñada para la gestión y operación del ecosistema **Belmonte**.

---

## 📁 Estructura del Repositorio

El proyecto está organizado en un repositorio unificado con los siguientes componentes principales:

```text
Proyecto-Belmonte-Integrado/
├── PROYECTO-BELMONTE-BACKEND/   # API REST y lógica de negocio del servidor
├── PROYECTO-BELMONTE-KOTLIN/    # Código fuente de la aplicación móvil Android (Kotlin)
├── app-release.apk              # Instalador compilado listo para dispositivos Android
└── README.md                    # Documentación general del proyecto
```

---

## 🛠️ Tecnologías Utilizadas

* **Aplicación Móvil:** Kotlin, Android SDK, Gradle.
* **Backend:** Arquitectura API RESTful (servicios y gestión de datos).
* **Control de Versiones:** Git & GitHub.

---

## 🚀 Instalación y Despliegue

### 📱 Opción A: Instalar la App directamente (APK)
1. Descarga el archivo [`app-release.apk`](./app-release.apk) desde la raíz de este repositorio en tu dispositivo Android.
2. Habilita la opción **"Instalar aplicaciones de orígenes desconocidos"** si el sistema lo solicita.
3. Ejecuta el instalador y abre la aplicación.

### 💻 Opción B: Ejecutar el Código Fuente

#### 1. Clonar el repositorio
```bash
git clone [https://github.com/Ponce9310/Proyecto-Belmonte-Integrado.git](https://github.com/Ponce9310/Proyecto-Belmonte-Integrado.git)
cd Proyecto-Belmonte-Integrado
```

#### 2. Configurar el Backend
1. Ingresa a la carpeta `PROYECTO-BELMONTE-BACKEND`.
2. Configura las variables de entorno y credenciales de base de datos según corresponda.
3. Instala las dependencias e inicia el servidor local.

#### 3. Abrir la App en Android Studio
1. Abre **Android Studio** y selecciona **Open**.
2. Navega hasta la carpeta `PROYECTO-BELMONTE-KOTLIN`.
3. Espera a que **Gradle** sincronice las dependencias.
4. Verifica que la URL base de conexión apunte a la dirección de tu servidor Backend y ejecuta la app en un emulador o dispositivo físico.

---

## 👤 Autor

* **Dennis Anthony Ponce Cornejo** – [@Ponce9310](https://github.com/Ponce9310)
