package com.example.estacion_residuos.ui.utils

import android.app.Dialog
import android.content.Context
import android.widget.Button
import android.widget.TextView
import com.example.estacion_residuos.R

fun showGreenOkayDialog(context: Context, title: String, description: String): Dialog{
    /**
     * Función que muestra el cuadro de dialogo verde
     * @param context es suficiente con hacer un requireContext()
     * @param title String con el título
     * @param description String con la descripción
     * Retorna un dialog por si requiere más customización
     */
    val dialog = Dialog(context)
    dialog.setContentView(R.layout.dialog_detalle_alert)
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    val btnCerrar = dialog.findViewById<Button>(R.id.btnCerrarPopup)
    btnCerrar.setOnClickListener { dialog.dismiss() }
    //Seteamos los valores recibidos
    val tvTitle = dialog.findViewById<TextView>(R.id.tvPopupTitle)
    val tvDescription = dialog.findViewById<TextView>(R.id.tvPopupDescription)
    tvTitle.text = title
    tvDescription.text = description

    dialog.show()
    return dialog
}

fun showRedErrorDialog(context: Context, title: String, description: String): Dialog {
    val dialog = Dialog(context)
    dialog.setContentView(R.layout.dialog_detalle_error)
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    val btnCerrar = dialog.findViewById<Button>(R.id.btnCerrarPopup)
    btnCerrar.setOnClickListener { dialog.dismiss() }
    val tvTitle = dialog.findViewById<TextView>(R.id.tvPopupTitle)
    val tvDescription = dialog.findViewById<TextView>(R.id.tvPopupDescription)
    tvTitle.text = title
    tvDescription.text = description
    dialog.show()
    return dialog
}