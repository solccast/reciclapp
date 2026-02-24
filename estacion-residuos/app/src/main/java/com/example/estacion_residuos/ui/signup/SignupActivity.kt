package com.example.estacion_residuos.ui.signup

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import android.widget.*
import androidx.activity.viewModels
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.ViewModelProvider
import com.example.estacion_residuos.EstacionReciclajeApplication
import com.example.estacion_residuos.MainActivity
import com.example.estacion_residuos.R
import com.example.estacion_residuos.data.local.db.DatabaseProvider
import com.example.estacion_residuos.data.session.SessionManager
import com.example.estacion_residuos.repository.UserDataRepository
import com.example.estacion_residuos.repository.UsuarioRepository
import com.example.estacion_residuos.ui.auth.UserDataState
import com.example.estacion_residuos.ui.auth.UserDataViewModel

class SignupActivity : AppCompatActivity() {
    private val signupViewModel: SignupViewModel by viewModels {
        SignupViewModelFactory((application as EstacionReciclajeApplication).authRepository)
    }
    //Necesito saber el id que se le asigno al usuario una vez creado
    private lateinit var userViewModel: UserDataViewModel
    //Variables de mi UI
    private lateinit var username: EditText
    private lateinit var password: EditText
    private lateinit var btnRegister: Button
    private lateinit var linkLogin: TextView
    //Variables de la UI para ocultar/mostrar la contraseña
    private lateinit var ivTogglePassword: ImageView
    private var isPasswordVisible = false
    //Variables para las validaciones
    private lateinit var tvUsernameError: TextView
    private lateinit var tvPasswordError: TextView
    private lateinit var tvRegisterError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        initComponents()
        initViewModel()
        initListeners()
        observeSignupViewModel()
        observeUserViewModel()
    }

    private fun initComponents() {
        username = findViewById<EditText>(R.id.etUsername)
        password = findViewById<EditText>(R.id.etPassword)
        btnRegister = findViewById<Button>(R.id.btnRegister)
        linkLogin = findViewById<TextView>(R.id.linklogin)
        ivTogglePassword = findViewById(R.id.ivTogglePassword)
        tvUsernameError = findViewById(R.id.tvUsernameError)
        tvPasswordError = findViewById(R.id.tvPasswordError)
        tvRegisterError = findViewById<TextView>(R.id.tvRegisterError)
    }

    private fun initViewModel() {

        val database = DatabaseProvider.getDatabase(applicationContext)

        val usuarioRepository = UsuarioRepository(usuarioDao = database.usuarioDao())

        val userDataRepository = UserDataRepository(applicationContext)

        val factory = UserDataViewModelFactory(
            usuarioRepository,
            userDataRepository
        )

        userViewModel =
            ViewModelProvider(this, factory)[UserDataViewModel::class.java]
    }

    private fun initListeners() {
        username.doAfterTextChanged {
            clearInputError(username,tvUsernameError)
            hideError(tvRegisterError)
        }

        password.doAfterTextChanged {
            clearInputError(password,tvPasswordError)
            hideError(tvRegisterError)
        }

        btnRegister.setOnClickListener {
            clearFieldErrors()

            if (isFormValid()) {
            signupViewModel.signup(
                username.text.toString(),
                password.text.toString()
            )
                }
        }

        linkLogin.setOnClickListener {
            finish()
        }

        ivTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible

            if (isPasswordVisible) {
                password.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye_open)
            } else {
                password.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                ivTogglePassword.setImageResource(R.drawable.ic_eye_closed)
            }

            password.setSelection(password.text.length)
        }
    }

    private fun isFormValid(): Boolean {
        var isValid = true

        if (username.text.isBlank()) {
            showInputError(
                username,
                tvUsernameError,
                "El usuario no puede estar vacío"
            )
            isValid = false
        }

        if (password.text.isBlank()) {
            showInputError(
                password,
                tvPasswordError,
                "La contraseña no puede estar vacía"
            )
            isValid = false
        }

        return isValid
    }

    private fun observeSignupViewModel() {
        signupViewModel.signupState.observe(this) { state ->
            when (state) {
                is SignupState.Loading -> showSignupLoading()
                is SignupState.Success -> handleSignupSuccess(state)
                is SignupState.Error -> showSignupFieldError(tvRegisterError, state.message)
            }
        }
    }

    private fun showSignupLoading() {
        Toast.makeText(this, "Creando usuario...", Toast.LENGTH_SHORT).show()
    }
    private fun handleSignupSuccess(state: SignupState.Success) {
        //1. Guardo los tokens
        SessionManager.saveToken(this, state.accessToken, state.refreshToken)
        //2. Pido los datos del usuario
        userViewModel.userData()
    }
    private fun showSignupFieldError(errorView: TextView, message: String) {
        errorView.text = message
        errorView.visibility = View.VISIBLE
    }

    private fun hideError(errorView: TextView) {
        errorView.visibility = View.GONE
    }

    private fun clearFieldErrors() {
        hideError(tvUsernameError)
        hideError(tvPasswordError)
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
        //4. Guardo con ROOM data del usuario
        userViewModel.saveUserInRoom(state.id, state.username)
        //5. Me voy al home
        navigateToHome()
    }
    private fun navigateToHome() {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("SHOW_WELCOME", true)
        }
        startActivity(intent)
        finish()
    }
    private fun showUserDataError() {
        TODO("Not yet implemented")
    }
}