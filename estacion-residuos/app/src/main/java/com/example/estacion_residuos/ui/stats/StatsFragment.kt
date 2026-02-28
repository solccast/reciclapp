package com.example.estacion_residuos.ui.stats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.example.estacion_residuos.R
import com.google.android.material.button.MaterialButton
import androidx.fragment.app.commit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.estacion_residuos.databinding.FragmentCanjesBinding
import com.example.estacion_residuos.databinding.FragmentRankingBinding
import com.example.estacion_residuos.databinding.FragmentStatsBinding

class StatsFragment : Fragment(R.layout.fragment_stats){
    private var _binding: FragmentStatsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.headerContainer) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        val ivBack = view.findViewById<ImageView>(R.id.ivBack)
        ivBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        //Cnofiguramos los chips de selección
        val btnMateriales = view.findViewById<MaterialButton>(R.id.btnMateriales)
        val btnPuntos = view.findViewById<MaterialButton>(R.id.btnPuntos)

        btnMateriales.setOnClickListener {
            replaceChildFragment(ResiduosStatsFragment())
        }

        btnPuntos.setOnClickListener {
            replaceChildFragment(PuntosStatsFragment())
        }

        // llamamos por primera vez al método
        if (savedInstanceState == null) {
            replaceChildFragment(ResiduosStatsFragment())
        }


    }
    private fun replaceChildFragment(fragment: Fragment) {
        //encargado de manejar fragmentos dentro de otros fragmentos
        childFragmentManager.commit {
            setReorderingAllowed(true)
            setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )

            replace(R.id.fragmentContainerSubStats, fragment)
        }
    }
}