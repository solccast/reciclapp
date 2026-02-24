package com.example.estacion_residuos.data.remote

import android.content.Context
import com.example.estacion_residuos.data.remote.model.auth.AuthApi
import com.example.estacion_residuos.data.remote.model.auth.AuthInterceptor
import com.example.estacion_residuos.data.remote.model.auth.TokenAuthenticator
import com.example.estacion_residuos.data.remote.model.ranking.RankingApi
import com.example.estacion_residuos.data.remote.model.residuoStat.ResiduoStatApi
import com.example.estacion_residuos.data.remote.model.userData.UserDataApi
import com.example.estacion_residuos.data.remote.model.residuos.ResiduosApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.example.estacion_residuos.data.config.AppConfigManager

object RetrofitClient {

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    @Volatile
    private var currentBaseUrl: String? = null

    @Volatile
    private var retrofit: Retrofit? = null

    private fun getRetrofit(context: Context): Retrofit {
        val baseUrl = AppConfigManager.getBaseUrl(context.applicationContext)

        if (retrofit == null || baseUrl != currentBaseUrl) {
            synchronized(this) {
                if (retrofit == null || baseUrl != currentBaseUrl) {

                    val refreshApi = Retrofit.Builder()
                        .baseUrl(baseUrl)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()
                        .create(AuthApi::class.java)

                    val client = OkHttpClient.Builder()
                        .addInterceptor(logging)
                        .addInterceptor(AuthInterceptor(context.applicationContext))
                        .authenticator(TokenAuthenticator(context.applicationContext, refreshApi))
                        .build()

                    retrofit = Retrofit.Builder()
                        .baseUrl(baseUrl)
                        .client(client)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build()

                    currentBaseUrl = baseUrl
                }
            }
        }

        return retrofit!!
    }

    fun authApi(context: Context): AuthApi =
        getRetrofit(context).create(AuthApi::class.java)

    fun userDataApi(context: Context): UserDataApi =
        getRetrofit(context).create(UserDataApi::class.java)

    fun rankingApi(context: Context): RankingApi =
        getRetrofit(context).create(RankingApi::class.java)

    fun residuosApi(context: Context): ResiduosApi =
        getRetrofit(context).create(ResiduosApi::class.java)

    fun residuoStatApi(context: Context): ResiduoStatApi =
        getRetrofit(context).create(ResiduoStatApi::class.java)
}