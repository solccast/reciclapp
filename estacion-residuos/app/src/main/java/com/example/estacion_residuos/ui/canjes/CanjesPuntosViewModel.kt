package com.example.estacion_residuos.ui.canjes

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
import com.example.estacion_residuos.data.local.dto.CanjeConBeneficio
import com.example.estacion_residuos.repository.CanjeRepository
import com.example.estacion_residuos.ui.utils.DateTimeHelper
import com.example.estacion_residuos.ui.utils.Periodo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart

class CanjesPuntosViewModel (private val userId: Int, private val repository: CanjeRepository) : ViewModel() {
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val filtroPeriodo = MutableStateFlow<Periodo>(Periodo.SEMANA) //StateFlow para solicitudes rápidas del usuario, si pide varias sólo toma la última
    val canjes: LiveData<List<CanjeConBeneficio>> = filtroPeriodo.flatMapLatest { periodo ->
        when (periodo){
            Periodo.MES_PASADO -> {
                                    val (inicioMesPasado, finMesPasado) = DateTimeHelper.rangoMesPasado()
                                    repository.getCanjesPorPeriodo(userId, inicioMesPasado, finMesPasado)
                                    }
            Periodo.HOY -> repository.getCanjesPorPeriodo(userId, DateTimeHelper.inicioHoy(),
                DateTimeHelper.ahora())
            Periodo.SEMANA -> repository.getCanjesPorPeriodo(userId, DateTimeHelper.inicioSemana(),
                DateTimeHelper.ahora())
            Periodo.MES -> repository.getCanjesPorPeriodo(userId, DateTimeHelper.inicioMes(),
                DateTimeHelper.ahora())
            Periodo.HISTORICO -> repository.getCanjesHistorico(userId)
        }
            .onStart { _isLoading.postValue(true) }
            .onEach { _isLoading.postValue(false) }
    }.asLiveData()
    fun cargarCanjesPorPeriodo(periodo: Periodo){
        filtroPeriodo.value = periodo
    }
    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

}

class CanjesPuntosViewModelFactory(private val userId:Int, private val repository: CanjeRepository) : ViewModelProvider.Factory{
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CanjesPuntosViewModel::class.java)) {
            return CanjesPuntosViewModel(userId, repository) as T
        }
        throw IllegalArgumentException("Unknown viewmodel class")
    }
}