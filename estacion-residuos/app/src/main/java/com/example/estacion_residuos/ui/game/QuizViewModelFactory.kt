package com.example.estacion_residuos.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.estacion_residuos.repository.BosqueRepository
import com.example.estacion_residuos.repository.PreguntaRepository
import com.example.estacion_residuos.repository.QuizRepository
import com.example.estacion_residuos.repository.UsuarioRepository

class QuizViewModelFactory(
    private val preguntaRepo: PreguntaRepository,
    private val juegoRepo: QuizRepository,
    private val usuarioRepo: UsuarioRepository,    // Nuevo parámetro
    private val bosqueRepo: BosqueRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
            return QuizViewModel(preguntaRepo, juegoRepo, usuarioRepo, bosqueRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel")
    }
}

