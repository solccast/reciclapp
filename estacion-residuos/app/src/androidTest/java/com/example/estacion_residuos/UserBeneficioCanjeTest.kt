package com.example.estacion_residuos

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.estacion_residuos.data.local.dao.BeneficioDao
import com.example.estacion_residuos.data.local.dao.CanjeDao
import com.example.estacion_residuos.data.local.dao.UsuarioDao
import com.example.estacion_residuos.data.local.db.AppDatabase
import com.example.estacion_residuos.data.local.entities.Beneficio
import com.example.estacion_residuos.data.local.entities.Usuario
import com.example.estacion_residuos.data.local.relations.Canje
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException
import java.time.LocalDateTime
import java.util.Date
import java.util.Locale


class UserBeneficioCanjeTest {
    private lateinit var canjeDao: CanjeDao
    private lateinit var usuarioDao: UsuarioDao
    private lateinit var beneficioDao: BeneficioDao
    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context = context,
            AppDatabase::class.java
        ).build()
        usuarioDao = db.usuarioDao()
        beneficioDao = db.beneficioDao()
        canjeDao = db.canjeDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    //--------------- TESTS ----------------
    @Test
    fun insertUsuario_andGetById() = runBlocking {
        val usuario = Usuario(
            userId = 1,
            username = "sol",
            puntos = 500
        )

        usuarioDao.insertUser(usuario)

        val result = usuarioDao.getUsuarioById(1)

        assertNotNull(result)
        assertEquals("sol", result?.username)
        assertEquals(500, result?.puntos)
    }

    @Test
    fun insertBeneficio_andGetAll() = runBlocking {
        val beneficio = Beneficio(
            beneficioId = 1,
            titulo = "Café gratis",
            descripcion = "Café chico",
            puntosNecesarios = 50
        )


        beneficioDao.insertAll(listOf(beneficio))

        val beneficios = beneficioDao.getBeneficiosDisponibles().first()

        assertEquals(1, beneficios.size)
        assertEquals("Café gratis", beneficios[0].titulo)
    }

    @Test
    fun insertarCanje_andGetHistorial() = runBlocking{
        // Usuario
        val usuario = Usuario(
            userId = 1,
            username = "sol",
            puntos = 500
        )
        usuarioDao.insertUser(usuario)

        // Beneficio
        val beneficio = Beneficio(
            beneficioId = 1,
            titulo = "Café gratis",
            descripcion = "Café chico",
            puntosNecesarios = 50
        )
        beneficioDao.insertAll(listOf(beneficio))

        // Canje
        val canje = Canje(
            userId = 1,
            beneficioId = 1,
            timestamp = Date(2025, 0, 10)
        )
        canjeDao.insert(canje)

        val historial = canjeDao.getHistorialCanjes(1).first()

        assertEquals(1, historial.size)
        assertEquals("Café gratis", historial[0].titulo)
        assertEquals(Date(2025, 0, 10), historial[0].timestamp)
    }

    @Test
    fun mismoBeneficio_puedeCanjearseVariasVeces() = runBlocking{
        val usuario = Usuario(1, "sol", 1000)
        val beneficio = Beneficio(1, "Café", "Café chico", 50)

        usuarioDao.insertUser(usuario)
        beneficioDao.insertAll(listOf(beneficio))

        canjeDao.insert(
            Canje(userId = 1, beneficioId = 1, timestamp = Date())
        )

        canjeDao.insert(
            Canje(userId = 1, beneficioId = 1, timestamp = Date(2025, 0, 10))
        )

        val historial = canjeDao.getHistorialCanjes(1).first()

        assertEquals(2, historial.size)
    }
}