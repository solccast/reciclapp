package com.example.estacion_residuos.ui.ranking

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.estacion_residuos.R
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.estacion_residuos.data.models.TipoResiduo
import com.example.estacion_residuos.repository.RankingRepository
import com.example.estacion_residuos.ui.utils.setupLoading
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.chip.ChipGroup
import com.google.android.material.progressindicator.CircularProgressIndicator

class RankingFragment: Fragment(R.layout.fragment_ranking) {
    private val viewModel: RankingViewModel by viewModels {
        RankingViewModelFactory(RankingRepository(requireContext()))
    }
    private var semanal = true
    private var materialSeleccionado: TipoResiduo? = null //Tomaré null como que ignifica el global o todos

    override fun onViewCreated(view: View, savedInstanceState: Bundle?){
        super.onViewCreated(view, savedInstanceState)

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val rvRanking = view.findViewById<RecyclerView>(R.id.rvRanking)
        val loadingIndicatorRanking = view.findViewById<CircularProgressIndicator>(R.id.loadingIndicatorRanking)

        setupLoading(viewModel.isLoading, loadingIndicatorRanking, rvRanking)

        val emptyList = view.findViewById<LinearLayout>(R.id.listaVaciaRanking)
        viewModel.isLoading.observe(viewLifecycleOwner){
            isLoading -> if (isLoading) emptyList.visibility = View.GONE
        }


        val toggleGroup = view.findViewById<MaterialButtonToggleGroup>(R.id.toggleGroupPeriodoRanking)
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupMaterialesRanking)

        val rankingAdapter = RankingAdapter()
        rvRanking.layoutManager = LinearLayoutManager(requireContext())
        rvRanking.adapter = rankingAdapter

        //Listener del tiempo
        toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked){
                semanal = (checkedId == R.id.btnRankingSemanal)
                viewModel.cargarRanking(semanal, materialSeleccionado)
            }
        }

        //Listener para el tipo de material seleccionado
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val id = checkedIds.firstOrNull()
            materialSeleccionado = when (id){
                R.id.chipPapel -> TipoResiduo.PAPEL
                R.id.chipPlastico -> TipoResiduo.PLASTICO
                R.id.chipMetal -> TipoResiduo.METAL
                R.id.chipVidrio -> TipoResiduo.VIDRIO
                R.id.chipCarton -> TipoResiduo.CARTON
                else -> null
            }
            viewModel.cargarRanking(semanal, materialSeleccionado)
        }

        fun actualizarLista(ranking: List<Any>?, isLoading: Boolean?) {
            val cargando = isLoading ?: false
            val lista = ranking ?: emptyList()

            if (cargando) { // Si está cargando, ocultamos lista y mensaje de vacío
                emptyList.visibility = View.GONE
                rvRanking.visibility = View.GONE
            } else {
                // termino de cargar
                if (lista.isEmpty()) { //Como no hay datos mostramos eso al user
                    emptyList.visibility = View.VISIBLE
                    rvRanking.visibility = View.GONE
                } else {
                    emptyList.visibility = View.GONE
                    rvRanking.visibility = View.VISIBLE
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner){
            loading -> actualizarLista(viewModel.ranking.value, loading)
        }

        viewModel.ranking.observe(viewLifecycleOwner){ ranking ->
            rankingAdapter.submitList(ranking) //Una vez que se recibe la lista si está vacía se muestra el coso de lista vacía
            actualizarLista(ranking, viewModel.isLoading.value)
        }

        viewModel.cargarRanking(semanal,materialSeleccionado)

    }
}