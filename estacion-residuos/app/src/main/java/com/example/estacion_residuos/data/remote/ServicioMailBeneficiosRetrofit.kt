package com.example.estacion_residuos.data.remote

import android.content.Context
import com.example.estacion_residuos.data.remote.model.canje.CanjeApi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.estacion_residuos.BuildConfig
import com.example.estacion_residuos.data.config.AppConfigManager

object ServicioMailBeneficiosRetrofit {

    private const val DEFAULT_URL = "http://10.0.2.2:3000/"

    @Volatile
    private var canjeApiInstance: CanjeApi? = null

    @Volatile
    private var currentEmailUrl: String? = null

    private fun derivarUrlEmail(urlBase: String): String {
        return when {
            urlBase.contains("-8000.app.github.dev") ->
                urlBase.replace("-8000.app.github.dev", "-3000.app.github.dev")
            urlBase.contains("localhost:8000") ->
                urlBase.replace("localhost:8000", "localhost:3000")
            urlBase.contains("10.0.2.2:8000") ->
                urlBase.replace("10.0.2.2:8000", "10.0.2.2:3000")
            else -> DEFAULT_URL
        }
    }

    fun canjeApi(context: Context): CanjeApi {
        val baseUrl = AppConfigManager.getBaseUrl(context.applicationContext)
        val emailUrl = derivarUrlEmail(baseUrl)

        if (canjeApiInstance == null || emailUrl != currentEmailUrl) {
            synchronized(this) {
                if (canjeApiInstance == null || emailUrl != currentEmailUrl) {
                    val client = OkHttpClient.Builder().build()

                    canjeApiInstance = Retrofit.Builder()
                        .baseUrl(emailUrl)
                        .client(client)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                        .create(CanjeApi::class.java)

                    currentEmailUrl = emailUrl
                }
            }
        }

        return canjeApiInstance!!
    }
}