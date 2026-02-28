package com.example.estacion_residuos.ui.scanner
import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.example.estacion_residuos.databinding.ActivityScannerBinding
import com.example.estacion_residuos.databinding.DialogConfirmResiduoBinding
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import org.json.JSONObject
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.estacion_residuos.EstacionReciclajeApplication
import com.example.estacion_residuos.data.models.TipoResiduo
import com.example.estacion_residuos.data.session.SessionManager
import com.example.estacion_residuos.databinding.DialogQrInvalidoBinding

class ScannerActivity : AppCompatActivity() {
        private lateinit var binding: ActivityScannerBinding
        private val viewModel: ScannerViewModel by viewModels {
            val app = application as EstacionReciclajeApplication
            ScannerViewModelFactory(app.residuosRepository, app.escaneosRepository, app.usuarioRepository)
        }
        private lateinit var cameraExecutor: ExecutorService
        private val barcodeScanner by lazy { BarcodeScanning.getClient() }
        private var analyzing = true    // Detección de análisis

        // PERMISOS
        private val requestCameraPermission =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) {
                    viewModel.onPermissionGranted()
                    startCamera()
                } else {
                    Toast.makeText(this,
                        "Debes aceptar el permiso para continuar",
                        Toast.LENGTH_SHORT).show()
                }
            }

    private fun hasCameraPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, systemBars.bottom)
            insets
        }

        binding = ActivityScannerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cameraExecutor = Executors.newSingleThreadExecutor()
        observeViewModel()
        // Observa permisos y arranca la cámara automáticamente
        viewModel.hasPermission.observe(this) { granted -> if (granted) startCamera() }

        if (hasCameraPermission()) {
            viewModel.onPermissionGranted()
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }

        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }

    // Process QR
    private fun observeViewModel() {
        viewModel.qrResult.observe(this) { qrRaw ->
            qrRaw ?: return@observe
            try {
                val json = JSONObject(qrRaw)

                val idResiduo = json.getString("ID Residuo")
                val tipoResiduoRaw = json.getString("Tipo Residuo")
                val puntos = json.getString("Puntos")
                val tipoResiduo = TipoResiduo.from(tipoResiduoRaw)
                val userId = SessionManager.getUserId(this)!!

                showConfirmDialog(
                    tipoResiduo = tipoResiduo,
                    puntos = puntos,
                    onAceptar = {
                        viewModel.reclamarResiduo(
                            userId = userId,
                            idResiduo = idResiduo,
                            tipo = tipoResiduo,
                            puntos = puntos.toIntOrNull() ?: 0
                        )
                    },
                    onReportar = {
                        val intent = Intent(this, ManualResiduoActivity::class.java)
                        intent.putExtra("QR_RAW", qrRaw)
                        startActivity(intent)
                        finish()
                    }
                )
            } catch (e: Exception) {    // Se valida QR externo a la plataforma
                showQrInvalidoDialog()
            }
        }
        // Resultado del POST
        viewModel.reclamoExitoso.observe(this) { ok ->
            Toast.makeText(
                this,
                if (ok) "Residuo registrado correctamente"
                else "Error al registrar el residuo",
                Toast.LENGTH_SHORT
            ).show()
            //Esto es para que el home se refresque y muestre se ilumine alguna zona
            if (ok) {
                setResult(Activity.RESULT_OK)
            }
            finish()
        }
    }

    // CAMERA
    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }

            val analyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor) { imageProxy ->
                        processImage(imageProxy)
                    }
                }

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                this,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                analyzer
            )

        }, ContextCompat.getMainExecutor(this))
    }

    @OptIn(ExperimentalGetImage::class)
    private fun processImage(imageProxy: ImageProxy) {
        if (!analyzing) {
            imageProxy.close()
            return
        }
        val mediaImage = imageProxy.image ?: return imageProxy.close()

        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )
        barcodeScanner.process(image)
        .addOnSuccessListener { codes ->
            codes.firstOrNull()?.displayValue?.let { viewModel.onQrDetected(it) }
        }
        .addOnCompleteListener {
            imageProxy.close()
        }
    }

    // UI HELPERS
    private fun showConfirmDialog(
        tipoResiduo: TipoResiduo,
        puntos: String,
        onAceptar: () -> Unit,
        onReportar: () -> Unit
    ) {
        val dialog = Dialog(this)
        val dialogBinding = DialogConfirmResiduoBinding.inflate(layoutInflater)

        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog.setCancelable(false)

        dialogBinding.tvTitle.text = "Reciclaste $tipoResiduo"
        dialogBinding.tvSubtitle.text = "Sumaste $puntos puntos"

        dialogBinding.ivResiduo.setImageResource(tipoResiduo.iconRes)

        dialogBinding.btnAceptar.setOnClickListener {
            dialog.dismiss()
            onAceptar()
        }

        dialogBinding.btnReportar.setOnClickListener {
            dialog.dismiss()
            onReportar()
        }
        dialog.show()

        //Modifico el tamaño de la card
        val width = (300 * resources.displayMetrics.density).toInt()
        val height = (450 * resources.displayMetrics.density).toInt()
        dialog.window?.setLayout(width, height)
    }

        private fun showQrInvalidoDialog() {
            val binding = DialogQrInvalidoBinding.inflate(layoutInflater)

            val dialog = AlertDialog.Builder(this)
                .setView(binding.root)
                .setCancelable(false)
                .create()

            //Para que se noten los bordes redondeados
            dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())

            binding.btnRetry.setOnClickListener {
                dialog.dismiss()
                viewModel.resetScanner()
            }

            binding.btnHome.setOnClickListener {
                dialog.dismiss()
                finish() // Retorna a la última sección navegada
            }
            dialog.show()

            // Modifico el tamaño de la card
            val width = (300 * resources.displayMetrics.density).toInt()
            val height = (450 * resources.displayMetrics.density).toInt()
            dialog.window?.setLayout(width, height)
        }
    }