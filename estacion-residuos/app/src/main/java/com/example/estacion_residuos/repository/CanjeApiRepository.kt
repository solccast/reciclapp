package com.example.estacion_residuos.repository

import android.content.Context
import com.example.estacion_residuos.data.exception.BeneficioException
import com.example.estacion_residuos.data.remote.ServicioMailBeneficiosRetrofit
import com.example.estacion_residuos.data.remote.model.canje.CanjeApi
import com.example.estacion_residuos.data.remote.model.canje.CanjeRequest
import com.example.estacion_residuos.data.remote.model.canje.CanjeResponse
import java.io.IOException

class CanjeApiRepository(private val context: Context) {

    private val canjeApi: CanjeApi
        get() = ServicioMailBeneficiosRetrofit.canjeApi(context.applicationContext)

    suspend fun reclamarBeneficioPuntos(email: String): CanjeResponse {
        val response = canjeApi.reclamarBeneficioPuntos(CanjeRequest(email))

        if (!response.isSuccessful) {
            throw BeneficioException.ServerError
        }
        return response.body()!!
    }
}