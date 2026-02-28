package com.example.estacion_residuos.ui.canjes

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.estacion_residuos.EstacionReciclajeApplication
import com.example.estacion_residuos.R
import com.example.estacion_residuos.data.session.SessionManager
import com.example.estacion_residuos.ui.utils.Periodo
import com.example.estacion_residuos.ui.utils.setupLoading
import com.example.estacion_residuos.ui.utils.showGreenOkayDialog
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.progressindicator.CircularProgressIndicator
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.estacion_residuos.databinding.FragmentBenefitBinding
import com.example.estacion_residuos.databinding.FragmentCanjesBinding
import com.example.estacion_residuos.databinding.FragmentPuntosStatsBinding

class CanjesPuntosFragment: Fragment(R.layout.fragment_canjes) {
    private var _binding: FragmentCanjesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CanjesPuntosViewModel by viewModels {
        val userId = SessionManager.getUserId(requireContext()) ?: 0
        CanjesPuntosViewModelFactory(userId, (requireActivity().application as EstacionReciclajeApplication).canjeRepository)
    }
    val colorSeleccionado = Color.parseColor("#95A952")
    val colorNormal = Color.parseColor("#F1F5E9")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCanjesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.headerContainerCanjes) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        /* Por defecto al inicio la lista mostrará el chip de esta semana*/
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupPeriodo)
        chipGroup.check(R.id.chipSemana)
        actualizarColoresChips(chipGroup)

        view.findViewById<ImageView>(R.id.ivBackCanjes).setOnClickListener {
            findNavController().popBackStack()
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            actualizarColoresChips(group)
            val id = checkedIds.firstOrNull()
            when(id){
                R.id.chipHistorico -> viewModel.cargarCanjesPorPeriodo(Periodo.HISTORICO)
                R.id.chipSemana -> viewModel.cargarCanjesPorPeriodo(Periodo.SEMANA)
                R.id.chipMes -> viewModel.cargarCanjesPorPeriodo(Periodo.MES)
                R.id.chipMesPasado -> viewModel.cargarCanjesPorPeriodo(Periodo.MES_PASADO)
            }
        }

        val listaVaciaView = view.findViewById<View>(R.id.listaVaciaCanjes)

        val recycler = view.findViewById<RecyclerView>(R.id.rvCanjes)

        val loadingIndicatorCanje = view.findViewById<CircularProgressIndicator>(R.id.loadingCanje)
        setupLoading(viewModel.isLoading, loadingIndicatorCanje, recycler)

        viewModel.canjes.observe(viewLifecycleOwner){ canjes ->
            if (canjes.isNullOrEmpty()){
                recycler.visibility = View.GONE
                listaVaciaView.visibility = View.VISIBLE
            } else {
                val adapter = CanjesAdapter(canjes){
                        canje -> showGreenOkayDialog(requireContext(), canje.titulo, canje.descripcion)
                }
                recycler.adapter = adapter
                recycler.visibility = View.VISIBLE
                listaVaciaView.visibility = View.GONE
            }

        }

    }

    private fun actualizarColoresChips(group: ChipGroup){
        for (i in 0 until group.childCount) {
            val chip = group.getChildAt(i) as? Chip
            chip?.let {
                val color = if (it.isChecked) colorSeleccionado else colorNormal
                it.chipBackgroundColor = ColorStateList.valueOf(color)
            }
        }
    }

}

