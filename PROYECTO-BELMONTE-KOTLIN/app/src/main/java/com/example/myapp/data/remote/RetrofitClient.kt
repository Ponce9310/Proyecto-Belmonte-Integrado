
package com.example.myapp.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val cliente = OkHttpClient.Builder()
        .addInterceptor { chain ->

            val solicitudOriginal = chain.request()

            val ruta = solicitudOriginal.url().encodedPath()

            val esAutenticacionPublica =
                ruta.endsWith("/api/auth/login") ||
                        ruta.endsWith("/api/usuarios/registro")

            val constructor = solicitudOriginal.newBuilder()

            if (!esAutenticacionPublica) {
                Sesion.token?.let {
                    constructor.header("Authorization", "Bearer $it")
                }
            }

            chain.proceed(constructor.build())
        }
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConfig.BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
