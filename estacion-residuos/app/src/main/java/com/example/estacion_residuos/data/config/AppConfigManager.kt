package com.example.estacion_residuos.data.config

import android.content.Context
import android.util.Patterns
import androidx.core.content.edit

object AppConfigManager {

    private const val PREF_NAME = "app_config"
    private const val KEY_SERVER_URL = "server_url"
    const val BASE_URL_ESTACION_RESIDUOS_BACKEND =
        "https://stunning-space-bassoon-jj6qj4976p6rcqr67-8000.app.github.dev/"
    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /**
     * Devuelve la URL guardada o la URL por defecto si no hay ninguna.
     */
    fun getBaseUrl(context: Context): String {
        val savedUrl = prefs(context).getString(KEY_SERVER_URL, null)
        return savedUrl ?: BASE_URL_ESTACION_RESIDUOS_BACKEND
    }

    fun saveBaseUrl(context: Context, url: String) {
        prefs(context).edit {
            putString(KEY_SERVER_URL, url)
        }
    }

    /**
     * Valida que la URL:
     * - No esté vacía
     * - Comience con http o https
     * - Sea una URL válida
     */
    fun isValidUrl(url: String): Boolean {
        if (url.isBlank()) return false
        if (!url.startsWith("http://") && !url.startsWith("https://")) return false
        return Patterns.WEB_URL.matcher(url).matches()
    }
}