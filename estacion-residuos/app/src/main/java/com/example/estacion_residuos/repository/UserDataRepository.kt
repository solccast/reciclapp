package com.example.estacion_residuos.repository

import android.content.Context
import com.example.estacion_residuos.data.exception.UserDataException
import com.example.estacion_residuos.data.remote.RetrofitClient
import com.example.estacion_residuos.data.remote.model.userData.UserDataResponse
import java.io.IOException

class UserDataRepository(private val context: Context){
    private val api get() = RetrofitClient.userDataApi(context = context.applicationContext)

    suspend fun userData(): UserDataResponse {
        try {
            val response = api.getUserData()

            return when {
                response.isSuccessful && response.body() != null ->
                    response.body()!!

                response.code() == 401 ->
                    throw UserDataException.Unauthorized

                response.code() in 500..599 ->
                    throw UserDataException.ServerError

                else ->
                    throw UserDataException.Unknown
            }

        } catch (e: IOException) {
            throw UserDataException.NetworkError
        }
    }

}

