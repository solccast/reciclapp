package com.example.estacion_residuos.ui.auth

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.estacion_residuos.repository.AuthRepository
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope
import com.example.estacion_residuos.data.exception.AuthException
import com.example.estacion_residuos.data.session.SessionManager

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableLiveData<LoginState>()
    val loginState: LiveData<LoginState> = _loginState

    private val _sessionState = MutableLiveData<SessionState>()
    val sessionState: LiveData<SessionState> = _sessionState

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val tokens = authRepository.login(username, password)
                _loginState.value = LoginState.Success(tokens.access, tokens.refresh)
                _sessionState.value = SessionState.LoggedIn
            } catch (e: AuthException) {
                _loginState.value = when (e) {
                    AuthException.InvalidCredentials ->
                        LoginState.Error("Usuario o contraseña incorrectos")
                    AuthException.NetworkError ->
                        LoginState.Error("No se pudo conectar con el servidor")
                    else ->
                        LoginState.Error("Error del servidor. Intente más tarde")
                }
            }
        }
    }

    fun logout(context: Context) {
        SessionManager.clearSession(context)
        _sessionState.value = SessionState.LoggedOut
    }
}
sealed class SessionState {
    object LoggedOut : SessionState()
    object LoggedIn : SessionState()
}