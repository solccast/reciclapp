package com.example.estacion_residuos

import android.app.Application
import com.example.estacion_residuos.data.local.db.DatabaseProvider
import com.example.estacion_residuos.data.local.db.seed.DatabaseSeed
import com.example.estacion_residuos.data.remote.OsmdroidInitializer
import com.example.estacion_residuos.data.remote.RetrofitClient
import com.example.estacion_residuos.data.remote.ServicioMailBeneficiosRetrofit
import com.example.estacion_residuos.repository.AuthRepository
import com.example.estacion_residuos.repository.BeneficioRepository
import com.example.estacion_residuos.repository.BosqueRepository
import com.example.estacion_residuos.repository.CanjeRepository
import com.example.estacion_residuos.repository.PreguntaRepository
import com.example.estacion_residuos.repository.PuntosStatsRepository
import com.example.estacion_residuos.repository.QuizRepository
import com.example.estacion_residuos.repository.ReporteResiduoRepository
import com.example.estacion_residuos.repository.ResiduoEscaneadoRepository
import com.example.estacion_residuos.repository.ResiduoStatRepository
import com.example.estacion_residuos.repository.ResiduosRepository
import com.example.estacion_residuos.repository.UserDataRepository
import com.example.estacion_residuos.repository.UsuarioRepository

class EstacionReciclajeApplication : Application() {
    val database by lazy { DatabaseProvider.getDatabase(this) }
    val usuarioRepository by lazy { UsuarioRepository(database.usuarioDao()) }
    val canjeRepository by lazy { CanjeRepository(database.canjeDao(),database.usuarioDao()) }
    val escaneosRepository by lazy { ResiduoEscaneadoRepository(database.residuoEscaneadoDao()) }

    val bosqueRepository by lazy { BosqueRepository(database.bosqueDao()) }
    val quizGameRepository by lazy { QuizRepository(database.juegoDao(), database.residuoEscaneadoDao()) }
    val preguntaRepository by lazy { PreguntaRepository(database.preguntaDao()) }
    val reportesResiduosRepository by lazy { ReporteResiduoRepository(database.reporteResiduoDao()) }
    val puntosStatsRepository by lazy { PuntosStatsRepository(database.residuoEscaneadoDao()) }

    val beneficioRepository by lazy { BeneficioRepository(database.beneficioDao()) }
    val residuosRepository by lazy { ResiduosRepository(applicationContext) }
    val residuoStatRepository by lazy { ResiduoStatRepository(RetrofitClient.residuoStatApi(applicationContext), database.residuoEscaneadoDao()) }
    val userDataRepository by lazy { UserDataRepository(applicationContext) }
    val authRepository by lazy { AuthRepository(applicationContext) }

    override fun onCreate() {
        super.onCreate()
        OsmdroidInitializer.init(this)
        ServicioMailBeneficiosRetrofit.init(this)
        DatabaseSeed.seedPreguntasIfNeeded(this)
    }
}