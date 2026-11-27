package com.example.myapp.data.remote

object ApiConfig {
    // Emulador de Android Studio: 10.0.2.2 apunta al PC donde corre el backend.
    // Celular real: usa la IP de tu PC en la red WiFi, por ejemplo "http://192.168.1.50:8080/"
    // y agrégala también en res/xml/network_security_config.xml
    const val BASE_URL = "http://10.0.2.2:8080/"
}
