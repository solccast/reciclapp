package com.example.estacion_residuos.ui.home

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.estacion_residuos.EstacionReciclajeApplication
import com.example.estacion_residuos.R
import com.example.estacion_residuos.data.models.BosquePoligonos
import com.example.estacion_residuos.data.models.ZonaBosque
import com.example.estacion_residuos.data.session.SessionManager
import com.example.estacion_residuos.databinding.FragmentHomeBinding
import com.example.estacion_residuos.ui.game.QuizActivity
import com.example.estacion_residuos.ui.utils.TapTargetUtils
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        val app = requireActivity().application as EstacionReciclajeApplication
        val userId = SessionManager.getUserId(requireContext())
            ?: throw IllegalStateException("Usuario no logueado")

        HomeViewModelFactory(
            bosqueRepository = app.bosqueRepository,
            quizRepository = app.quizGameRepository,
            usuarioRepo= app.usuarioRepository,
            userId=userId
        )
    }
    private val quizLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                viewModel.cargarEstado()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        // Forzamos la recarga cada vez que el usuario vuelve a ver el Home
        viewModel.cargarEstado()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        //Escuchar refresh desde el scanner
        parentFragmentManager.setFragmentResultListener("REFRESH_HOME", viewLifecycleOwner) { _, _ ->
            viewModel.cargarEstado()
        }
        //Mensaje de bienvenida al usuario que se registro
        val showWelcome = requireActivity().intent.getBooleanExtra("SHOW_WELCOME", false)
        if (showWelcome) {
            TapTargetUtils.showWelcomeScanOverlay(
                activity = requireActivity(),
                context = requireContext(),
                targetView = getScanButton()
            )
            // Consumís el flag para que no vuelva a mostrarse si el fragment se recrea
            requireActivity().intent.removeExtra("SHOW_WELCOME")
        }
        //Muestro el menu con las opciones de ver insignias y  cerrar sesion
        binding.header.ivProfile.setOnClickListener {
            ProfileMenuDialog().show(
                parentFragmentManager,
                ProfileMenuDialog::class.java.simpleName
            )
        }

        // 1. Configurar el ImageSwitcher
        binding.ivBosque.setFactory {
            ImageView(requireContext()).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
        }

        // 2. Definir las animaciones de fundido
        binding.ivBosque.setInAnimation(requireContext(), android.R.anim.fade_in)
        binding.ivBosque.setOutAnimation(requireContext(), android.R.anim.fade_out)

        //3. Modificar el observer del estado del bosque
        viewModel.estadoBosque.observe(viewLifecycleOwner) { estado ->
            // Si el estado es null, no hacemos nada (mantiene la imagen anterior)
            if (estado == null) return@observe

            val imagenRes = when (estado) {
                1 -> R.drawable.bosque1
                2 -> R.drawable.bosque2
                3 -> R.drawable.bosque3
                4 -> R.drawable.bosque4
                5 -> R.drawable.bosque5
                6 -> R.drawable.bosque6
                7 -> R.drawable.bosque7
                8 -> R.drawable.bosque8
                else -> R.drawable.bosque9
            }
            binding.ivBosque.setImageResource(imagenRes)
        }

        viewModel.bosqueClickeable.observe(viewLifecycleOwner) { clickeable ->
            // 1. Obtenemos el estado actual
            val estado = viewModel.estadoBosque.value ?: return@observe
            // 2. Intentamos obtener la zona
            val zona = BosquePoligonos.zonaInteractivaParaEstado(estado)
            // 3. Solo mostramos si el ViewModel dice que es clickeable Y existe una zona física
            if (clickeable && zona != null) {
                mostrarZonaInteractiva(zona)
            } else {
                // Si el estado es 9, zona será null y entrará aquí, ocultando la vista correctamente
                ocultarZonaInteractiva()
            }
        }

        binding.zonaQueSeIlumina.onPoligonoClick = {
            // Solo actuamos si el estado actual realmente permite interacción
            val estadoActual = viewModel.estadoBosque.value ?: 0
            if (estadoActual in 1..8) {
                binding.zonaQueSeIlumina.stopParpadeo()
                viewModel.onBosqueClick()
            }
        }

        viewModel.navegarAPregunta.observe(viewLifecycleOwner) { nav ->
            nav ?: return@observe

            val intent = Intent(requireContext(), QuizActivity::class.java).apply {
                putExtra("SCAN_ID", nav.scanId)
                putExtra("TIPO_RESIDUO", nav.tipoResiduo.name)   //solo anda con el name
            }

        quizLauncher.launch(intent)
        viewModel.onNavegacionConsumida()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.userUiState.collect { state ->
                    binding.header.tvUsername.text = state.saludo
                    binding.header.tvPoints.text = "${state.puntos} ★"
                }
            }
        }
    }
    private fun mostrarZonaInteractiva(zona: ZonaBosque) {
        binding.zonaQueSeIlumina.apply {
            visibility = View.VISIBLE
            setPoligono(zona)
            startParpadeo()
        }
    }
    private fun ocultarZonaInteractiva() {
        binding.zonaQueSeIlumina.apply {
            stopParpadeo()
            visibility = View.GONE
        }
    }
    private fun getScanButton(): View {
        return requireActivity().findViewById(R.id.fabScanner)
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
