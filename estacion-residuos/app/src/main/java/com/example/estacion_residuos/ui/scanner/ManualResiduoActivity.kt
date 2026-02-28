package com.example.estacion_residuos.ui.scanner

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.estacion_residuos.EstacionReciclajeApplication
import com.example.estacion_residuos.data.models.TipoResiduo
import com.example.estacion_residuos.databinding.ActivityManualResiduoBinding
import java.io.File
import java.util.Date

class ManualResiduoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManualResiduoBinding
    private lateinit var imageUri: Uri

    private val viewModel: ManualResiduoViewModel by viewModels {
        val app = application as EstacionReciclajeApplication
        ManualResiduoViewModelFactory(app.reportesResiduosRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, systemBars.bottom)
            insets
        }

        binding = ActivityManualResiduoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // QR del residuo escaneado
        viewModel.setQrRaw(intent.getStringExtra("QR_RAW") ?: "")

        initViews()
        initListeners()
        observeViewModel()
    }

    private fun initViews() {
        // Spinner con tipos de residuo
        binding.spinnerTipo.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            TipoResiduo.entries
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerTipo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                viewModel.onCategoriaSelected(
                    parent.getItemAtPosition(position) as TipoResiduo
                )
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun initListeners() {
        binding.etComentarios.doAfterTextChanged {viewModel.onComentarioChanged(it.toString()) }
        binding.btnFoto.setOnClickListener {
            imageUri = createImageUri()
            takePicture.launch(imageUri)
        }

        binding.btnConfirmar.setOnClickListener { viewModel.onConfirmarClicked() }
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(this) { state ->
            when (state) {
                is ManualResiduoState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is ManualResiduoState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, "Reporte guardado localmente", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is ManualResiduoState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> Unit
            }
        }
    }

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                binding.imgPreview.setImageURI(imageUri)
                viewModel.onImageSelected(imageUri)
            }
        }

    private fun createImageUri(): Uri {
        val date = Date(System.currentTimeMillis())
        val imageFile = File(filesDir, "residuo_${date}.jpg")
        return FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            imageFile
        )
    }
}