package com.example.estacion_residuos.ui.utils

import android.app.Activity
import android.content.Context
import android.view.View
import com.example.estacion_residuos.R
import com.example.estacion_residuos.data.session.SessionManager
import com.getkeepsafe.taptargetview.TapTarget
import com.getkeepsafe.taptargetview.TapTargetView

object TapTargetUtils {

    /**
     * Overlay de bienvenida / onboarding
     * Se muestra solo si el usuario recién inicia sesión
     */
    fun showWelcomeScanOverlay(
        activity: Activity,
        context: Context,
        targetView: View
    ) {

        TapTargetView.showFor(
            activity,
            TapTarget.forView(
                targetView,
                "¡Escaneá desde acá! ♻️",
                "Usá el botón central para escanear residuos y ganar puntos ⭐\n" +
                        "Cada escaneo genera una trivia 🧠\n" +
                        "Respondé bien y transforma tu bosque. "
            )
                .outerCircleColor(R.color.basura_verde)
                .targetCircleColor(android.R.color.white)
                .titleTextSize(26)
                .descriptionTextSize(18)
                .textColor(android.R.color.white)
                .drawShadow(true)
                .cancelable(true)
                .tintTarget(false),
            object : TapTargetView.Listener() {

                override fun onOuterCircleClick(view: TapTargetView) {
                    onTargetCancel(view)
                }

                override fun onTargetCancel(view: TapTargetView?) {
                    super.onTargetCancel(view)
                }
            }
        )
    }

    /**
     * Tooltip informativo contextual (íconos info, ayudas, etc)
     */
    fun showInfoOverlay(
        activity: Activity,
        targetView: View,
        title: String,
        description: String
    ) {
        TapTargetView.showFor(
            activity,
            TapTarget.forView(
                targetView,
                title,
                description
            )
                .outerCircleColor(R.color.green)
                .outerCircleAlpha(0.96f)
                .targetCircleColor(android.R.color.white)
                .titleTextSize(20)
                .descriptionTextSize(16)
                .textColor(android.R.color.white)
                .drawShadow(true)
                .cancelable(true)
                .tintTarget(true),
            object : TapTargetView.Listener() {}
        )
    }
}
