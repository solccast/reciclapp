package com.example.estacion_residuos.ui.stats

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import com.example.estacion_residuos.R
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.estacion_residuos.data.remote.model.residuoStat.ResiduoStat
import com.example.estacion_residuos.ui.utils.ColorMapper
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.estacion_residuos.EstacionReciclajeApplication
import com.example.estacion_residuos.data.local.dto.EstadisticaResiduo
import com.example.estacion_residuos.data.session.SessionManager
import com.example.estacion_residuos.ui.utils.DatePickerHelper
import com.example.estacion_residuos.ui.utils.setupLoading
import com.github.mikephil.charting.formatter.PercentFormatter
import com.google.android.material.progressindicator.CircularProgressIndicator

class ResiduosStatsFragment : Fragment(R.layout.fragment_materiales_stats) {
    private val viewModel: ResiduosStatsViewModel by viewModels {
        val userId = SessionManager.getUserId(requireContext()) ?: 0
        ResiduosStatsViewModelFactory(userId = userId, (requireActivity().application as EstacionReciclajeApplication).residuoStatRepository)
    }
    private var selectedYear: Int = 0
    private var selectedMonth: Int = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val barChart = view.findViewById<BarChart>(R.id.barChartMaterial)
        val pieChart = view.findViewById<PieChart>(R.id.pieChartMaterial)
        val tvPeriodo = view.findViewById<TextView>(R.id.tvPeriodoSelectorMaterial)

        val (year, month) = DatePickerHelper.obtenerFechaActual()
        selectedYear = year
        selectedMonth = month
        tvPeriodo.text = DatePickerHelper.obtenerTextoPeriodo(selectedYear, selectedMonth)

        val rvDetalleMaterial = view.findViewById<RecyclerView>(R.id.rvDetalleMaterialesStats)
        val detalleAdapter = MaterialDetailAdapter()
        rvDetalleMaterial.apply{
            layoutManager = LinearLayoutManager(requireContext())
            adapter = detalleAdapter
            isNestedScrollingEnabled = false
            setHasFixedSize(false)
        }

        viewModel.totalesTipoResiduo.observe(viewLifecycleOwner) { listaStats ->
            actualizarGraficoBarras(listaStats, barChart)
        }

        viewModel.estadisticasMensuales.observe(viewLifecycleOwner) { estadisticas ->
            actualizarGraficoTorta(estadisticas, pieChart)
            detalleAdapter.submitList(estadisticas)
        }

        val loadingBarChart = view.findViewById<CircularProgressIndicator>(R.id.loadingBarChartResiduos)
        setupLoading(viewModel.isLoading, loadingBarChart, barChart)

        viewModel.cargarTiposResiduosPersonalStat()

        tvPeriodo.setOnClickListener {
            DatePickerHelper.mostrarSelectorMes(requireContext(), selectedYear, selectedMonth){y, m ->
                selectedYear = y
                selectedMonth = m
                tvPeriodo.text = DatePickerHelper.obtenerTextoPeriodo(selectedYear, selectedMonth)

                viewModel.cargarEstadisticasMensual(selectedYear, selectedMonth)

            }
        }
    }

    private fun actualizarGraficoBarras(stats: List<ResiduoStat>, chart: BarChart) {
        if (stats.isEmpty()) {
            chart.clear()
            chart.setNoDataText("No es posible acceder a la información en este momento")
            chart.setNoDataTextColor(Color.GRAY)
            chart.invalidate()
            return
        }

        val entradas = stats.mapIndexed { index, stat ->
            BarEntry(index.toFloat(), stat.cantidad.toFloat())
        }

        val listaDeColores =
            stats.map { stat -> ColorMapper.getColorPorResiduo(requireContext(), stat.nombre) }

        val dataSet = BarDataSet(entradas, null).apply {
            colors = listaDeColores
        }

        val barData = BarData(dataSet)
        chart.data = barData

        // 3. Configurar el Eje X (Nombres de los residuos)
        chart.xAxis.apply {
            valueFormatter = IndexAxisValueFormatter(stats.map { it.nombre })
            position = XAxis.XAxisPosition.BOTTOM
            setDrawGridLines(false)
            granularity = 1f
        }

        // 4. Ajustes finales del gráfico
        chart.apply {
            legend.isEnabled = false
            axisRight.isEnabled = false // Oculta el eje derecho para mayor limpieza
            description.isEnabled = false
            animateY(1000)
            invalidate() // Obliga a refrescar el dibujo
        }
    }

    private fun actualizarGraficoTorta(
        stats: List<EstadisticaResiduo>,
        chart: PieChart
    ) {
        if (stats.isEmpty()){
            chart.clear()
            chart.setNoDataText("No hay datos para este período")
            chart.setNoDataTextColor(Color.GRAY)
            chart.invalidate()
            return
        }

        val entries = stats.map {
            PieEntry(it.total.toFloat(), it.tipo)
        }

        val colores = stats.map {
            ColorMapper.getColorPorResiduo(requireContext(), it.tipo)
        }

        val dataSet = PieDataSet(entries, null).apply {
            colors = colores
            sliceSpace = 2f
            valueTextSize = 12f
            valueTextColor = Color.BLACK
            valueFormatter = PercentFormatter(chart)
        }

        chart.data = PieData(dataSet)

        chart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            isDrawHoleEnabled = true
            setHoleColor(Color.WHITE)
            setEntryLabelColor(Color.BLACK)
            setEntryLabelTextSize(11f)
            legend.isEnabled = false
            notifyDataSetChanged()
            invalidate()
            animateY(1000)
        }

    }
}