package com.example.estacion_residuos.ui.benefit;

import com.example.estacion_residuos.repository.BeneficioRepository;
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.estacion_residuos.data.exception.BeneficioException
import com.example.estacion_residuos.data.local.entities.Beneficio
import com.example.estacion_residuos.repository.CanjeRepository
import com.example.estacion_residuos.ui.utils.Event
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BeneficioViewModel(private val userId: Int, private val repository: BeneficioRepository, private val canjeRepository: CanjeRepository): ViewModel(){
    private val _listaBeneficios = MutableLiveData<List<Beneficio>>()
    val listaBeneficios: LiveData<List<Beneficio>> = _listaBeneficios

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    private val _estadoCanje = MutableLiveData<Event<Result<Unit>>>()
    val estadoCanje: LiveData<Event<Result<Unit>>> = _estadoCanje

    val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    init{
        obtenerBeneficios()
    }

    fun obtenerBeneficios(){
        viewModelScope.launch {
            try{
                repository.getBeneficiosDisponibles()
                    .onStart { _isLoading.value = true }
                    .onEach { _isLoading.value = false }
                    .collect { listaBeneficios -> _listaBeneficios.value = listaBeneficios }
            } catch (e: Exception){
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
    fun realizarCanje(beneficio: Beneficio, email: String){
        _isLoading.postValue(true)
        viewModelScope.launch {
            try{
                val result = withContext(Dispatchers.IO){
                    canjeRepository.realizarCanje(userId, email, beneficio)
                }
                _estadoCanje.value = Event(result)
            } catch (e: BeneficioException){
                _estadoCanje.value = Event(Result.failure(e))
            } finally {
                _isLoading.postValue(false)
            }

        }
    }
}

class BeneficioViewModelFactory(private val userId: Int, private val repository: BeneficioRepository, private val canjeRepository: CanjeRepository) : ViewModelProvider.Factory{
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BeneficioViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BeneficioViewModel(userId, repository, canjeRepository) as T
        }
        throw IllegalArgumentException("Unknown viewmodel class")
    }
}
