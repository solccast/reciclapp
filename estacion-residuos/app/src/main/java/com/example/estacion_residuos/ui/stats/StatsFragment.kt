package com.example.estacion_residuos.ui.stats

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.example.estacion_residuos.R
import com.google.android.material.button.MaterialButton
import androidx.fragment.app.commit

class StatsFragment : Fragment(R.layout.fragment_stats){

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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