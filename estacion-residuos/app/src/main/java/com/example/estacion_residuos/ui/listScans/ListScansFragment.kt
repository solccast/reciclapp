package com.example.estacion_residuos.ui.listScans

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.estacion_residuos.EstacionReciclajeApplication
import com.example.estacion_residuos.data.session.SessionManager
import com.example.estacion_residuos.databinding.FragmentListScansBinding
import com.example.estacion_residuos.repository.QuizRepository
import com.example.estacion_residuos.repository.ResiduoEscaneadoRepository
import com.example.estacion_residuos.ui.utils.TapTargetUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ListScansViewModelFactory(
    private val escaneosRepo: ResiduoEscaneadoRepository,
    private val quizRepository: QuizRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ListScansViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ListScansViewModel(escaneosRepo = escaneosRepo, quizRepo = quizRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
class ListScansFragment : Fragment() {

    private var _binding: FragmentListScansBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ListScansViewModel by viewModels {
        val app = requireActivity().application as EstacionReciclajeApplication
        ListScansViewModelFactory(
            escaneosRepo = app.escaneosRepository,
            quizRepository = app.quizGameRepository
        )
    }

    private val adapter = ResumenResiduosAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListScansBinding.inflate(inflater, container, false)
        return binding.root
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.headerContainer) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }


        setupRecycler()
        setupEmptyState()
        observeScans()

        SessionManager.getUserId(requireContext())
            ?.let(viewModel::loadScans)
        binding.ivInfo.setOnClickListener {
            TapTargetUtils.showInfoOverlay(
                activity = requireActivity(),
                targetView = binding.ivInfo,
                title = "Acá vas a ver los escaneos realizados, puntos obtenidos y el estado actual de las preguntas.",
                description = "Accedé a la pregunta tocando la zona que titila en el bosque. Recordá que tenés un día para contestar ⏱️"
            )
        }
    }

        private fun setupRecycler() {
        binding.recyclerResiduos.apply {
            adapter = this@ListScansFragment.adapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupEmptyState() {
        binding.listaVaciaEscaneos.emptyStateTitle.text = "No hay escaneos en este momento"
    }

    private fun observeScans() {
        viewModel.isLoading.observe(viewLifecycleOwner){ isLoading ->
            binding.loadingScans.root.isVisible = isLoading

            if (isLoading){
                binding.recyclerResiduos.isVisible = false //listado no se muestra
                binding.listaVaciaEscaneos.root.isVisible = false //lista vacía no se muestra
            } else {
                binding.recyclerResiduos.isVisible = true
            }

        }
        viewModel.escaneos.observe(viewLifecycleOwner) { escaneos ->
            if (viewModel.isLoading.value == false){
                adapter.submitList(escaneos)
                val isEmpty = escaneos.isNullOrEmpty()
                binding.recyclerResiduos.visibility =
                    if (isEmpty) View.GONE else View.VISIBLE

                binding.listaVaciaEscaneos.root.visibility =
                    if (isEmpty) View.VISIBLE else View.GONE

            }

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
