package com.example.estacion_residuos.repository

import android.content.Context
import com.example.estacion_residuos.data.exception.BeneficioException
import com.example.estacion_residuos.data.local.dao.CanjeDao
import com.example.estacion_residuos.data.local.dao.UsuarioDao
import com.example.estacion_residuos.data.local.dto.CanjeConBeneficio
import com.example.estacion_residuos.data.local.entities.Beneficio
import com.example.estacion_residuos.data.local.relations.Canje
import com.example.estacion_residuos.data.remote.RetrofitClient
import com.example.estacion_residuos.data.remote.model.canje.CanjeRequest
import com.example.estacion_residuos.data.remote.model.canje.CanjeResponse
import kotlinx.coroutines.flow.Flow
import java.util.Date

class CanjeRepository (
    private val canjeDao: CanjeDao,
    private val usuarioDao: UsuarioDao,
    private val context: Context
){
    private val canjeApiRepository = CanjeApiRepository(context)

    fun insert(canje: Canje) = canjeDao.insert(canje)
    fun getCanjesHistorico(userId: Int): Flow<List<CanjeConBeneficio>> = canjeDao.getHistorialCanjes(userId)

    fun getCanjesPorPeriodo(userId: Int, desde: Date, hasta: Date): Flow<List<CanjeConBeneficio>> = canjeDao.getCanjesEntreFechas(userId, desde, hasta)

    suspend fun realizarCanje(userId:Int, email: String, beneficio: Beneficio): Result<Unit>{
        if (usuarioDao.getPuntosById(userId) < beneficio.puntosNecesarios){
            throw BeneficioException.PuntosInsuficientes
        }

        var response: CanjeResponse? = null
        try {
            response = canjeApiRepository.reclamarBeneficioPuntos(email) //Enviamos el email y una vez eso se registra el canje
        } catch (e: Exception){
            throw BeneficioException.ServerError
        }

        if (!response.success) throw BeneficioException.ServerError

        usuarioDao.descontarPuntos(userId, beneficio.puntosNecesarios)

        val canje = Canje(
            userId = userId,
            beneficioId = beneficio.beneficioId,
            timestamp = Date()
        )
        insert(canje)
        return Result.success(Unit)
    }

}
