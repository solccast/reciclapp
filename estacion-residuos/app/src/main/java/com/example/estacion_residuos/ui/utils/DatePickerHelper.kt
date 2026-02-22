package com.example.estacion_residuos.ui.utils

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Button
import android.widget.NumberPicker
import com.example.estacion_residuos.R
import java.text.DateFormatSymbols
import java.util.Locale
import java.util.Calendar

object DatePickerHelper {
    fun obtenerFechaActual(): Pair<Int, Int> {
        val calendar = Calendar.getInstance()
        return Pair(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1
        )
    }

    /**
     * Muestra un diálogo personalizado con NumberPickers para Mes y Año.
     */
    fun mostrarSelectorMes(
        context: Context,
        currentYear: Int,
        currentMonth: Int,
        onDateSelected: (year: Int, month: Int) -> Unit
    ) {
        val inflater = LayoutInflater.from(context)
        val dialogView = inflater.inflate(R.layout.dialog_month_year_picker, null)

        val monthPicker = dialogView.findViewById<NumberPicker>(R.id.picker_month)
        val yearPicker = dialogView.findViewById<NumberPicker>(R.id.picker_year)
        val btnConfirmar = dialogView.findViewById<Button>(R.id.btnConfirmar)
        val btnCancelar = dialogView.findViewById<Button>(R.id.btnCancelar)

        // fecha actual para los límites
        val (añoActual, mesActual) = obtenerFechaActual()

        val meses = DateFormatSymbols(Locale("es", "ES")).months.filter { it.isNotEmpty() }.toTypedArray()

        yearPicker.minValue = añoActual - 5
        yearPicker.maxValue = añoActual
        yearPicker.value = if (currentYear > añoActual) añoActual else currentYear //para q no elija un año del futuro

        fun actualizarLimiteMeses(añoSeleccionado: Int) {
            if (añoSeleccionado == añoActual) {
                monthPicker.maxValue = mesActual //seteamos el máximo permitido
                if (monthPicker.value > mesActual) monthPicker.value = mesActual
            } else {
                monthPicker.maxValue = 12
            }
        }

        monthPicker.minValue = 1
        monthPicker.displayedValues = meses
        actualizarLimiteMeses(yearPicker.value)
        monthPicker.value = currentMonth

        yearPicker.setOnValueChangedListener { _, _, newVal ->
            actualizarLimiteMeses(newVal)
        }

        // Crear y mostrar el diálogo
        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        // Configurar acciones de tus botones personalizados
        btnConfirmar.setOnClickListener {
            onDateSelected(yearPicker.value, monthPicker.value)
            dialog.dismiss()
        }

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    fun obtenerTextoPeriodo(year: Int, month: Int): String {
        val symbols = DateFormatSymbols(Locale("es", "ES"))
        val mesNombre = symbols.months[month - 1]
        return "${mesNombre.replaceFirstChar { it.uppercase() }} $year"
    }

}