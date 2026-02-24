package com.example.estacion_residuos.repository

import com.example.estacion_residuos.data.local.dao.ResiduoEscaneadoDao
import com.example.estacion_residuos.data.local.dto.EstadisticaResiduo
import com.example.estacion_residuos.data.remote.model.residuoStat.ResiduoStat
import com.example.estacion_residuos.data.remote.model.residuoStat.ResiduoStatApi
import kotlinx.coroutines.flow.Flow

class ResiduoStatRepository (
    private val api: ResiduoStatApi,
    private val residuosEscaneadosLocal: ResiduoEscaneadoDao
    ){
    suspend fun getTiposResiduosTotales(): List<ResiduoStat>{
        return api.getTiposResiduosTotales()
    }
    suspend fun getTiposResiduosPorUsuario(userId: Int): List<ResiduoStat> {
        return api.getTiposResiduosPorUsuario(userId)
    }
    suspend fun obtenerEstadisticaResiduosMensuales(
        userId: Int,
        fechaInicio: Long,
        fechaFin: Long
    ): Flow<List<EstadisticaResiduo>>{
        return residuosEscaneadosLocal.getEstadisticaPorPeriodo(userId, fechaInicio, fechaFin)
    }
}