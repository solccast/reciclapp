package com.example.estacion_residuos.repository

import android.content.Context
import com.example.estacion_residuos.data.remote.RetrofitClient
import com.example.estacion_residuos.data.remote.model.residuos.ReclamarResiduoRequest

class ResiduosRepository(
    private val context: Context
) {
    private val api
        get() = RetrofitClient.residuosApi(context.applicationContext)
   suspend fun reclamarResiduo(idResiduo: String) {
        val r = api.reclamarResiduo(ReclamarResiduoRequest(idResiduo))
        if (!r.isSuccessful) throw Exception(r.message())
    }
}
