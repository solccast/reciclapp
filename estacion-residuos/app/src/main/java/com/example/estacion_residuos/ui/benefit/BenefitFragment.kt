package com.example.estacion_residuos.ui.benefit

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.estacion_residuos.EstacionReciclajeApplication
import com.example.estacion_residuos.R
import com.example.estacion_residuos.data.local.entities.Beneficio
import com.example.estacion_residuos.data.session.SessionManager
import com.example.estacion_residuos.databinding.FragmentBenefitBinding
import com.example.estacion_residuos.databinding.DialogConfirmacionBeneficioBinding
import com.example.estacion_residuos.ui.utils.setupLoading
import com.example.estacion_residuos.ui.utils.showGreenOkayDialog
import com.example.estacion_residuos.ui.utils.showRedErrorDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class BenefitFragment : Fragment() {

    private var _binding: FragmentBenefitBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BeneficioViewModel by viewModels {
        val userId = SessionManager.getUserId(requireContext()) ?: 0
        val app = requireActivity().application as EstacionReciclajeApplication
        BeneficioViewModelFactory(
            userId,
            app.beneficioRepository,
            app.canjeRepository
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBenefitBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(binding.headerContainer) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        binding.btnHistorialCanjes.setOnClickListener {
            findNavController()
                .navigate(R.id.action_benefitFragment_to_canjesPuntosFragment)
        }

        // Recycler
        binding.recyclerBeneficios.layoutManager =
            GridLayoutManager(requireContext(), 2)

        binding.listaVaciaBeneficios.emptyStateTitle.text =
            "No hay beneficios disponibles en este momento"

        setupLoading(viewModel.isLoading, binding.loadingIndicatorBenefit.root)

        viewModel.listaBeneficios.observe(viewLifecycleOwner) { beneficios ->
            if (beneficios.isNullOrEmpty()) {
                binding.recyclerBeneficios.visibility = View.GONE
                binding.listaVaciaBeneficios.root.visibility = View.VISIBLE
            } else {
                binding.recyclerBeneficios.adapter =
                    BeneficiosAdapter(beneficios) { beneficio ->
                        mostrarPopupConfirmacion(beneficio)
                    }

                binding.recyclerBeneficios.visibility = View.VISIBLE
                binding.listaVaciaBeneficios.root.visibility = View.GONE
            }
        }

        viewModel.estadoCanje.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let {result ->
                result.onSuccess {
                    showGreenOkayDialog(
                        requireContext(),
                        "¡Canje de puntos realizado!",
                        "No te olvides de chequear la carpeta de spam :)"
                    )
                }.onFailure {
                    showRedErrorDialog(
                        requireContext(),
                        "Error al realizar canje",
                        it.message ?: "Ocurrió un error inesperado"
                    )
                }
            }
        }
    }

    private fun mostrarPopupConfirmacion(beneficio: Beneficio) {
        val dialogBinding =
            DialogConfirmacionBeneficioBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.txtDialogMensaje.text =
            "Ingresa tu email para reclamar: ${beneficio.titulo} por ${beneficio.puntosNecesarios} ★ \nDetalle: ${beneficio.descripcion}"

        dialogBinding.btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnConfirmar.setOnClickListener {
            val email = dialogBinding.etEmailBeneficio.text.toString().trim()
            if (validarEmail(email, dialogBinding)){
                //Limpio el cuadro de dialogo
                dialogBinding.btnConfirmar.visibility = View.GONE
                dialogBinding.btnCancelar.visibility = View.GONE
                dialogBinding.tilEmail.visibility = View.GONE
                dialogBinding.loadingCanje.root.visibility = View.VISIBLE //habilito el spinner

                viewModel.realizarCanje(beneficio, email)
                viewModel.estadoCanje.observe(viewLifecycleOwner){
                    result -> dialog.dismiss() //pase lo que pase quito este dialogo y se ocupa la otra parte
                }
            }
        }

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
    }

    private fun validarEmail(email: String, dialogBinding: DialogConfirmacionBeneficioBinding): Boolean{
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            dialogBinding.tilEmail.error = "Se requiere un formato de email válido (obligatorio)"
            return false
        } else {
            dialogBinding.tilEmail.error = null
            return true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}