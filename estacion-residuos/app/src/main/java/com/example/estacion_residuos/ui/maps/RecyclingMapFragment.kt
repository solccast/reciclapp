package com.example.estacion_residuos.ui.maps

import android.Manifest
import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import com.example.estacion_residuos.R
import com.example.estacion_residuos.data.remote.model.maps.RecyclingPoint
import com.example.estacion_residuos.data.remote.model.maps.RouteInfo
import com.example.estacion_residuos.ui.utils.LocationPermissionHelper
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.Locale
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class RecyclingMapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var myLocationOverlay: MyLocationNewOverlay
    private lateinit var permissionHelper: LocationPermissionHelper

    private val dataLoader by lazy { RecyclingMapDataLoader(this) }
    private val viewModel: RecyclingMapViewModel by viewModels()
    private lateinit var routeInfoContainer: View
    private lateinit var tvRouteInfo: TextView

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_recycling_map)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, systemBars.top, 0, systemBars.bottom)
            insets
        }

        observeViewModel()

        routeInfoContainer = findViewById(R.id.routeInfoContainer)
        tvRouteInfo = findViewById(R.id.tvRouteInfo)

        setupMap()
        setupPermissionHelper()

        permissionHelper.checkAndRequest()
        addRecyclingMarkers()
        // Botón volver: siempre hace finish(), sin importar desde dónde se llegó
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }


    // ────────────────────────────────
    // MAP
    // ────────────────────────────────
    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }
    private fun observeViewModel() {
        // Observamos selectedPoint
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.selectedPoint.collect { point ->
                    point?.let { restoreSelectedMarker(it) }
                }
            }
        }

        // Observamos routeInfo
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.routeInfo.collect { routeInfo ->
                    if (routeInfo != null) showRouteInfo(routeInfo)
                    else hideRouteInfo()
                }
            }
        }
    }

    private fun restoreSelectedMarker(point: RecyclingPoint) {
        // Cerrar todos los info windows
        mapView.overlays.filterIsInstance<Marker>().forEach { it.closeInfoWindow() }

        // Mostrar info window del marker seleccionado
        mapView.overlays
            .filterIsInstance<Marker>()
            .find { (it.relatedObject as? RecyclingPoint)?.name == point.name }
            ?.showInfoWindow()

        // Redibujar la ruta si existe y si tenemos origen
        val origin = viewModel.originPoint.value
        val routeInfo = viewModel.routeInfo.value

        if (origin != null && routeInfo != null) {
            // Recalcular ruta sobre el mismo origen y destino
            dataLoader.drawWalkingRoute(
                mapView = mapView,
                from = origin,
                to = point.toGeoPoint()
            ) { /* actualiza el overlay, pero no necesitamos cambiar el ViewModel */ }
        }
    }



    private fun setupMap() {
        mapView = findViewById(R.id.map)
        val centerPoint = viewModel.selectedPoint.value?.toGeoPoint()
            ?: RecyclingPointsProvider.firstPoint()

        mapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(15.0)
            controller.setCenter(centerPoint)
        }
        myLocationOverlay = MyLocationNewOverlay(
            GpsMyLocationProvider(this),
            mapView
        )

        myLocationOverlay.enableMyLocation()
        myLocationOverlay.enableFollowLocation()

        mapView.overlays.add(myLocationOverlay)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun addRecyclingMarkers() {
        RecyclingPointsProvider.points.forEach { recyclingPoint ->

            val marker = Marker(mapView).apply {
                position = recyclingPoint.toGeoPoint()
                title = recyclingPoint.name
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                relatedObject = recyclingPoint
            }
            marker.setOnMarkerClickListener { m, _ ->
                hideRouteInfo()

                val selected = m.relatedObject as? RecyclingPoint
                    ?: return@setOnMarkerClickListener true
                if (viewModel.selectedPoint.value?.name == selected.name) {
                    return@setOnMarkerClickListener true
                }

                viewModel.selectPoint(selected)

                mapView.overlays
                    .filterIsInstance<Marker>()
                    .forEach { it.closeInfoWindow() }
                m.showInfoWindow()
                drawRouteTo(selected)
                true
            }
            mapView.overlays.add(marker)
        }
        val mapEventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                hideRouteInfo()
                mapView.overlays
                    .filterIsInstance<Marker>()
                    .forEach { it.closeInfoWindow() }
                return false
            }

            override fun longPressHelper(p: GeoPoint?): Boolean = false
        })

        mapView.overlays.add(mapEventsOverlay)
        mapView.invalidate()
    }

    private fun drawRouteTo(destination: RecyclingPoint) {
        val location = myLocationOverlay.myLocation ?: return
        val origin = GeoPoint(location.latitude, location.longitude)

        // Guardamos el punto de origen
        viewModel.setOriginPoint(origin)

        dataLoader.drawWalkingRoute(
            mapView = mapView,
            from = origin,
            to = destination.toGeoPoint()
        ) { routeInfo ->
            viewModel.setRouteInfo(routeInfo)
        }
    }

    private fun setupPermissionHelper() {
        permissionHelper = LocationPermissionHelper(
            caller = this,
            contextProvider = { this },
            onPermissionGranted = { enableUserLocation() },
            onPermissionDenied = { showPermissionDeniedMessage() }
        )
    }
    private fun enableUserLocation() {
        myLocationOverlay.enableMyLocation()
        myLocationOverlay.enableFollowLocation()
    }
        // ────────────────────────────────
        // UI
        // ────────────────────────────────
        private fun showRouteInfo(routeInfo: RouteInfo) {
            val distance =
                if (routeInfo.distanceKm < 1)
                    "${(routeInfo.distanceKm * 1000).toInt()} m"
                else
                    String.format(Locale.US, "%.1f km", routeInfo.distanceKm)

            val minutes = routeInfo.durationMinutes
            val time =
                if (minutes >= 60) {
                    val h = minutes / 60
                    val m = minutes % 60
                    if (m > 0) "${h} h ${m} min" else "${h} h"
                } else {
                    "$minutes min"
                }

            tvRouteInfo.text = "🚶‍♂️ A pie · $distance · ⌛ $time"

            if (routeInfoContainer.visibility != View.VISIBLE) {
                routeInfoContainer.apply {
                    visibility = View.VISIBLE
                    alpha = 0f
                    translationY = height.toFloat()
                    animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(250)
                        .start()
                }
            }
        }
    private fun showPermissionDeniedMessage() {
        Toast.makeText(
            this,
            "Activá la ubicación para calcular rutas",
            Toast.LENGTH_SHORT
        ).show()
    }

        // ────────────────────────────────
        // LOCATION
        // ────────────────────────────────
        private fun hideRouteInfo() {
            if (routeInfoContainer.isVisible) {
                routeInfoContainer.animate()
                    .alpha(0f)
                    .translationY(routeInfoContainer.height.toFloat())
                    .setDuration(200)
                    .withEndAction {
                        routeInfoContainer.visibility = View.GONE
                    }
                    .start()
            }
        }

        private object RecyclingPointsProvider {

            val points = listOf(
                RecyclingPoint(
                    name = "Estación Informática",
                    latitude = -34.913,
                    longitude = -57.9495
                ),
                RecyclingPoint(
                    name = "Estación Ingeniería",
                    latitude = -34.915,
                    longitude = -57.951
                ),
            )

            fun firstPoint(): GeoPoint = points.first().toGeoPoint()
        }

    }
