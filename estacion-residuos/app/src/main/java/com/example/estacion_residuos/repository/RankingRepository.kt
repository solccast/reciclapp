package com.example.estacion_residuos.repository

import android.content.Context
import com.example.estacion_residuos.data.remote.RetrofitClient
import com.example.estacion_residuos.data.remote.model.ranking.UserRanking


class RankingRepository(private val context: Context) {
    private val rankingApi
        get() = RetrofitClient.rankingApi(context.applicationContext)

    suspend fun getRankingSemanal(tipoResiduo: String?): List<UserRanking>{
        return rankingApi.getRankingSemanal( tipoResiduo)
    }

    suspend fun getRankingHistorico(tipoResiduo: String?): List<UserRanking>{
        return rankingApi.getRankingGeneral(tipoResiduo)
    }
}