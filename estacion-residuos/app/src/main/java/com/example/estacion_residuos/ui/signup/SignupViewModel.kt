package com.example.estacion_residuos.ui.signup

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.estacion_residuos.data.exception.SignupException
import com.example.estacion_residuos.repository.AuthRepository
import kotlinx.coroutines.launch

class SignupViewModel(
    private val authRepository: AuthRepository
): ViewModel() {

    private val _signupState = MutableLiveData<SignupState>()
    val signupState: LiveData<SignupState> = _signupState

    fun signup(username: String, password: String) {
        viewModelScope.launch {
            _signupState.value = SignupState.Loading

            try {
                val tokens = authRepository.signup(username, password)

                _signupState.value = SignupState.Success(
                    tokens.access,
                    tokens.refresh
                )

            } catch (e: SignupException) {
                _signupState.value = when (e) {
                    SignupException.UserAlreadyExists ->
                        SignupState.Error("El usuario ya existe")

                    SignupException.NetworkError ->
                        SignupState.Error("No se pudo conectar con el servidor")

                    else ->
                        SignupState.Error("Error del servidor. Intente más tarde")
                }
            }
        }
    }

}