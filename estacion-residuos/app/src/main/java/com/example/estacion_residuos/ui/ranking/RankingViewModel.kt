package com.example.estacion_residuos.ui.ranking

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
import com.example.estacion_residuos.data.models.TipoResiduo
import com.example.estacion_residuos.data.remote.model.ranking.UserRanking
import com.example.estacion_residuos.repository.RankingRepository

class RankingViewModel(private val repository: RankingRepository) : ViewModel(){
    private val _ranking = MutableLiveData<List<UserRanking>>()
    val ranking: LiveData<List<UserRanking>> = _ranking

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun cargarRanking(semanal: Boolean, material: TipoResiduo?) {
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val materialString = material?.toString()

                _ranking.value =
                    if (semanal) {
                        repository.getRankingSemanal(materialString)
                    } else {
                        repository.getRankingHistorico(materialString)
                    }

            } catch (e: Exception) {
                _error.value = e.message ?: "Error desconocido"
            } finally {
                _isLoading.value = false
            }
        }
    }
}