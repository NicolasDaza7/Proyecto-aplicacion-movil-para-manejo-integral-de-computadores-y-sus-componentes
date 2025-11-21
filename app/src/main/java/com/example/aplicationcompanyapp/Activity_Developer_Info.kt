package com.example.aplicationcompanyapp.developer.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.aplicationcompanyapp.databinding.ActivityDeveloperInfoBinding

class Activity_Developer_Info : AppCompatActivity() {

    private lateinit var binding: ActivityDeveloperInfoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDeveloperInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDeveloperInfo()
        setupContactButtons()

        binding.idButtonBack.setOnClickListener {
            finish()
        }
    }

    private fun setupDeveloperInfo() {
        binding.idDeveloperName.text = "Nicolas"
        binding.idDeveloperId.text = "Estudiante"
        binding.idDeveloperCourse.text = "Programación II"
        binding.idDeveloperProject.text = "CompanyApp - Gestión de Computadores y Componentes"
        binding.idDeveloperDescription.text = "Aplicación móvil desarrollada en Android Studio para la gestión integral de computadores y sus componentes. Incluye funcionalidades CRUD completas, interfaz intuitiva y base de datos SQLite."
    }

    private fun setupContactButtons() {
        // Botón de Email
        binding.buttonEmail.setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SEND).apply {
                type = "message/rfc822"
                putExtra(Intent.EXTRA_EMAIL, arrayOf("nicolas.molano02@uptc.edu.co"))
                putExtra(Intent.EXTRA_SUBJECT, "Contacto desde CompanyApp")
                putExtra(Intent.EXTRA_TEXT, "Hola Nicolas,\n\nMe contacto desde la aplicación CompanyApp...")
            }
            try {
                startActivity(Intent.createChooser(emailIntent, "Enviar email..."))
            } catch (e: Exception) {
                Toast.makeText(this, "No hay aplicación de email instalada", Toast.LENGTH_SHORT).show()
            }
        }

        // Botón de GitHub
        binding.buttonGitHub.setOnClickListener {
            val githubUrl = "https://github.com/NicolasDaza7?tab=repositories"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl))
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "No se puede abrir el enlace", Toast.LENGTH_SHORT).show()
            }
        }

        // Botón de WhatsApp
        binding.buttonWhatsApp.setOnClickListener {
            val phoneNumber = "+57 3209326685"
            val message = "Hola, me contacto desde la aplicación CompanyApp"
            val url = "https://api.whatsapp.com/send?phone=$phoneNumber&text=${Uri.encode(message)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            try {
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "WhatsApp no está instalado", Toast.LENGTH_SHORT).show()
            }
        }
    }
}