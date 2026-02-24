package com.example.estacion_residuos.ui.auth

import android.os.Bundle
import android.app.AlertDialog
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.estacion_residuos.R
import android.content.Intent
import android.text.InputType
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import com.example.estacion_residuos.MainActivity
import com.example.estacion_residuos.data.session.SessionManager
import com.example.estacion_residuos.ui.signup.SignupActivity
import androidx.core.widget.doAfterTextChanged
import com.example.estacion_residuos.EstacionReciclajeApplication
import com.example.estacion_residuos.databinding.ActivityLoginBinding
import com.example.estacion_residuos.repository.AuthRepository
import com.example.estacion_residuos.ui.maps.RecyclingMapActivity
import com.example.estacion_residuos.ui.signup.UserDataViewModelFactory

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private val authViewModel: AuthViewModel by viewModels {
        AuthViewModelFactory(AuthRepository())
    }

    private val userViewModel: UserDataViewModel by viewModels {
        val app = application as EstacionReciclajeApplication
        UserDataViewModelFactory(app.usuarioRepository, app.userDataRepository)
    }

    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initListeners()
        observeAuthViewModel()
        observeUserViewModel()
    }

    private fun initListeners() {
        binding.etUsername.doAfterTextChanged {
            clearInputError(binding.etUsername, binding.tvUsernameError)
            hideError(binding.tvLoginError)
        }

        binding.etPassword.doAfterTextChanged {
            clearInputError(binding.etPassword, binding.tvPasswordError)
            hideError(binding.tvLoginError)
        }

        binding.btnLogin.setOnClickListener {
            clearFieldErrors()
            if (isFormValid()) {
                authViewModel.login(
                    binding.etUsername.text.toString(),
                    binding.etPassword.text.toString()
                )
            }
        }

        binding.linksignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }

        binding.ivTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                binding.etPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                binding.ivTogglePassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                binding.etPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                binding.ivTogglePassword.setImageResource(R.drawable.ic_eye_closed)
            }
            binding.etPassword.setSelection(binding.etPassword.text.length)
        }
        // Mapa con puntos de reciclaje
        binding.ivRecyclingPoints.setOnClickListener {
            startActivity(Intent(this, RecyclingMapActivity::class.java))
        }
        //Para la configuración
        binding.ivConfig.setOnClickListener {
            crearDialogoDeConfiguración()
        }
    }

    private fun crearDialogoDeConfiguración() {
        val builder = AlertDialog.Builder(this)
        val view = layoutInflater.inflate(R.layout.dialog_config_url, null)

        val etUrl = view.findViewById<EditText>(R.id.etSettingsUrl)
        val btnConfirmar = view.findViewById<Button>(R.id.btnConfirmar)
        val btnCancelar = view.findViewById<Button>(R.id.btnCancelar)

        val prefs = getSharedPreferences("AppConfig", MODE_PRIVATE)
        val urlGuardada = prefs.getString("server_url", "")
        etUrl.setText(urlGuardada)

        builder.setView(view)
        val dialog = builder.create()

        btnConfirmar.setOnClickListener {
            val urlInput = etUrl.text.toString().trim().trimEnd('/')
            if (urlInput.isEmpty()) {
                etUrl.error = "El campo no puede estar vacío"
            } else if (!urlInput.startsWith("https://") && !urlInput.startsWith("http://")) {
                etUrl.error = "La URL debe comenzar con http:// o https://"
            } else {
                prefs.edit().putString("server_url", urlInput).apply()
                Toast.makeText(this, "Configuración guardada", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun isFormValid(): Boolean {
        var isValid = true
        if (binding.etUsername.text.isBlank()) {
            showInputError(binding.etUsername, binding.tvUsernameError, "El usuario no puede estar vacío")
            isValid = false
        }
        if (binding.etPassword.text.isBlank()) {
            showInputError(binding.etPassword, binding.tvPasswordError, "La contraseña no puede estar vacía")
            isValid = false
        }
        return isValid
    }
private fun observeAuthViewModel() {
        //Este lo uso para el login y registro de usuario
        authViewModel.loginState.observe(this) { state ->
            when (state) {
                is LoginState.Loading -> showLoginLoading()
                is LoginState.Success -> handleLoginSuccess(state)
                is LoginState.Error -> showLoginFieldError(binding.tvLoginError, state.message)
            }
        }
    }
    private fun showLoginLoading() {
        Toast.makeText(this, "Cargando...", Toast.LENGTH_SHORT).show()
    }
    private fun handleLoginSuccess(state: LoginState.Success) {
        //1. Guardo los tokens
        SessionManager.saveToken(this, state.accessToken, state.refreshToken)
        //2. Pido los datos del usuario
        userViewModel.userData()
    }
    private fun showLoginFieldError(errorView: TextView, message: String) {
        errorView.text = message
        errorView.visibility = View.VISIBLE
    }
    private fun hideError(errorView: TextView) {
        errorView.visibility = View.GONE
    }

    private fun clearFieldErrors() {
        hideError(binding.tvUsernameError)
        hideError(binding.tvPasswordError)
        hideError(binding.tvLoginError) // si querés limpiar también el error general
    }

    private fun showInputError(
        editText: EditText,
        errorView: TextView,
        message: String
    ) {
        editText.setBackgroundResource(R.drawable.bg_input_error)
        errorView.text = message
        errorView.visibility = View.VISIBLE
    }
    private fun clearInputError(
        editText: EditText,
        errorView: TextView
    ) {
        editText.setBackgroundResource(R.drawable.bg_input_normal)
        errorView.visibility = View.GONE
    }
    private fun observeUserViewModel(){
        userViewModel.userDataState.observe(this){state ->
            when (state){
                is UserDataState.Loading -> showUserLoading()  //Uso el de login
                is UserDataState.Success -> handleUserDataSuccess(state)
                is UserDataState.Error -> showUserDataError()
            }
        }
    }
    private fun showUserLoading() {
        Toast.makeText(this, "Cargando...", Toast.LENGTH_SHORT).show()
    }
    private fun handleUserDataSuccess(state: UserDataState.Success) {
        //3. Guardo los datos del usuario
        SessionManager.saveDataUser(this, state.id, state.username)
        //4. Me voy al home
        navigateToHome()
    }
    private fun navigateToHome() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
    private fun showUserDataError() {
        TODO("Not yet implemented")
    }
}
