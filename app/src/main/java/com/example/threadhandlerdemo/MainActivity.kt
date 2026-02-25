package com.example.threadhandlerdemo

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var progressCircular: ProgressBar
    private lateinit var tvProgreso: TextView
    private lateinit var tvCompletado: TextView
    private lateinit var btnIniciar: Button
    private lateinit var btnPausar: Button
    private lateinit var btnDetener: Button
    private lateinit var imgFinal: ImageView

    private var progresoActual = 0
    private var estaPausado = false
    private var estaCancelado = false

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Enlazar las vistas
        progressBar = findViewById(R.id.progressBar)
        progressCircular = findViewById(R.id.progressCircular)
        tvProgreso = findViewById(R.id.tvProgreso)
        tvCompletado = findViewById(R.id.tvCompletado)
        btnIniciar = findViewById(R.id.btnIniciar)
        btnPausar = findViewById(R.id.btnPausar)
        btnDetener = findViewById(R.id.btnDetener)
        imgFinal = findViewById(R.id.imgFinal)

        // Configurar botones
        btnIniciar.setOnClickListener { iniciarDescarga() }
        btnPausar.setOnClickListener { pausarDescarga() }
        btnDetener.setOnClickListener { cancelarDescarga() }
    }

    private fun iniciarDescarga() {
        estaPausado = false
        estaCancelado = false

        btnIniciar.isEnabled = false
        btnPausar.isEnabled = true
        btnDetener.isEnabled = true
        progressCircular.visibility = View.VISIBLE
        tvCompletado.visibility = View.GONE
        imgFinal.visibility = View.GONE

        Thread {
            while (progresoActual < 100 && !estaPausado && !estaCancelado) {
                try {
                    Thread.sleep(50)
                    progresoActual++

                    handler.post {
                        progressBar.progress = progresoActual
                        tvProgreso.text = "Descargando... $progresoActual%"

                        if (progresoActual == 100) {
                            finalizarDescarga()
                        }
                    }
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
        }.start()
    }

    private fun pausarDescarga() {
        estaPausado = true
        btnIniciar.isEnabled = true
        btnIniciar.text = "REANUDAR"
        btnPausar.isEnabled = false
        progressCircular.visibility = View.GONE
        tvProgreso.text = "Descarga pausada al $progresoActual%"
    }

    private fun cancelarDescarga() {
        estaCancelado = true
        progresoActual = 0

        handler.post {
            progressBar.progress = 0
            tvProgreso.text = "Esperando para descargar..."
            btnIniciar.isEnabled = true
            btnIniciar.text = "START DOWNLOAD"
            btnPausar.isEnabled = false
            btnDetener.isEnabled = false
            progressCircular.visibility = View.GONE
            tvCompletado.visibility = View.GONE
            imgFinal.visibility = View.GONE
        }
    }

    private fun finalizarDescarga() {
        btnIniciar.isEnabled = false
        btnIniciar.text = "START DOWNLOAD"
        btnPausar.isEnabled = false
        btnDetener.isEnabled = true
        btnDetener.text = "REINICIAR"

        progressCircular.visibility = View.GONE
        tvProgreso.text = "100%"
        tvCompletado.visibility = View.VISIBLE
        imgFinal.visibility = View.VISIBLE
    }
}