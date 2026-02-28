package com.example.estacion_residuos

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.example.estacion_residuos.databinding.ActivityMainBinding
import com.example.estacion_residuos.ui.auth.AuthEvents
import com.example.estacion_residuos.ui.auth.AuthViewModel
import com.example.estacion_residuos.ui.auth.AuthViewModelFactory
import com.example.estacion_residuos.ui.auth.LoginActivity
import com.example.estacion_residuos.ui.auth.SessionState
import com.example.estacion_residuos.ui.scanner.ScannerActivity
import kotlinx.coroutines.launch
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    private val authViewModel: AuthViewModel by viewModels {AuthViewModelFactory(
        (application as EstacionReciclajeApplication).authRepository) }
    //Esto es para refrescar el home al volver del scanner
    private val scannerLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            supportFragmentManager.setFragmentResult(
                "REFRESH_HOME",
                Bundle.EMPTY
            )
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        initNavigation()
        observeSession()

        // Inset para el BottomNavigationView
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavView) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, 0, 0, systemBars.bottom)
            insets
        }

        // Inset para el FAB
        ViewCompat.setOnApplyWindowInsetsListener(binding.fabScanner) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val params = view.layoutParams as androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
            params.bottomMargin = systemBars.bottom + (16 * resources.displayMetrics.density).toInt()
            view.layoutParams = params
            insets
        }

        lifecycleScope.launch {
                AuthEvents.logoutEvent.collect {
                    Log.d("DEBUG_AUTH", "5. MainActivity recibió el evento de Logout. Navego al Login...")
                    // Limpiamos navegación y vamos al login
                    val intent = Intent(this@MainActivity, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()

                    Toast.makeText(this@MainActivity, "Sesión expirada. Ingresá de nuevo.", Toast.LENGTH_LONG).show()
                }
            }
    }

    // Navigation
    private fun initNavigation() {
        val navHost = supportFragmentManager
            .findFragmentById(R.id.fragmentContainerView) as NavHostFragment

        navController = navHost.navController

        binding.bottomNavView.setOnItemSelectedListener { item ->
            if (item.itemId == binding.bottomNavView.selectedItemId) {
                // Si tocás el tab que ya está activo, no hacés nada
                return@setOnItemSelectedListener false
            }
            navController.navigate(
                item.itemId,
                null,
                androidx.navigation.NavOptions.Builder()
                    .setPopUpTo(navController.graph.startDestinationId, false)
                    .setLaunchSingleTop(true)
                    .build()
            )
            true
        }

        binding.fabScanner.setOnClickListener {
            scannerLauncher.launch(Intent(this, ScannerActivity::class.java))
        }

    }
    // Session handling (LOGOUT)
    private fun observeSession() {
        authViewModel.sessionState.observe(this) { state ->
            if (state is SessionState.LoggedOut) {
                navigateToLogin()
            }
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
