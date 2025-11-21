package com.example.aplicationcompanyapp.login.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aplicationcompanyapp.component.data.ComponentDatabaseHelper
import com.example.aplicationcompanyapp.computer.data.ComputerDatabaseHelper
import com.example.aplicationcompanyapp.dashboard.ui.Activity_Dash_Board
import com.example.aplicationcompanyapp.databinding.ActivityLoginBinding
import com.example.aplicationcompanyapp.databinding.DialogForgotPasswordBinding
import com.example.aplicationcompanyapp.databinding.DialogRegisterBinding
import com.example.aplicationcompanyapp.user.data.UserDatabaseHelper
import com.example.aplicationcompanyapp.user.data.UserDTO

class Activity_Login : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var db: UserDatabaseHelper

    private lateinit var dbComputer: ComputerDatabaseHelper
    private lateinit var dbComponent: ComponentDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = UserDatabaseHelper(this)
        this.dbComputer = ComputerDatabaseHelper(this)
        this.dbComponent = ComponentDatabaseHelper(this)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Botón de Login
        binding.buttonLoggin.setOnClickListener {
            handleLogin()
        }

        // Texto "¿Olvidaste tu contraseña?"
        binding.lblforgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }

        // Botón de Registrarse (en el texto)
        binding.lblRegister.setOnClickListener {
            showRegisterDialog()
        }
    }

    private fun handleLogin() {
        val username = binding.inputuser.text.toString().trim()
        val password = binding.inputPasword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese usuario y contraseña", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            if (db.validateUser(username, password)) {
                Toast.makeText(this, "¡Bienvenido $username!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, Activity_Dash_Board::class.java)
                startActivity(intent)
                finish() // Cerrar esta actividad para que no pueda volver atrás
            } else {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error del sistema: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showRegisterDialog() {
        val dialogBinding = DialogRegisterBinding.inflate(LayoutInflater.from(this))

        val dialog = AlertDialog.Builder(this)
            .setTitle("Registrar Nuevo Usuario")
            .setView(dialogBinding.root)
            .setPositiveButton("Registrar") { dialogInterface, _ ->
                handleRegister(
                    dialogBinding.editUsername.text.toString(),
                    dialogBinding.editPassword.text.toString(),
                    dialogBinding.editConfirmPassword.text.toString()
                )
            }
            .setNegativeButton("Cancelar") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun handleRegister(username: String, password: String, confirmPassword: String) {
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 4) {
            Toast.makeText(this, "La contraseña debe tener al menos 4 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        // Verificar si el usuario ya existe
        if (db.userExists(username)) {
            Toast.makeText(this, "El usuario ya existe", Toast.LENGTH_SHORT).show()
            return
        }

        // Registrar nuevo usuario
        val userDTO = UserDTO(0, username, password)
        if (db.insertUser(userDTO)) {
            Toast.makeText(this, "¡Usuario registrado exitosamente!", Toast.LENGTH_LONG).show()

            // Auto-completar campos de login
            binding.inputuser.setText(username)
            binding.inputPasword.setText(password)
        } else {
            Toast.makeText(this, "Error al registrar usuario", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showForgotPasswordDialog() {
        val dialogBinding = DialogForgotPasswordBinding.inflate(LayoutInflater.from(this))

        val currentUsername = binding.inputuser.text.toString().trim()
        if (currentUsername.isNotEmpty()) {
            dialogBinding.editUsername.setText(currentUsername)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Recuperar Contraseña")
            .setView(dialogBinding.root)
            .setPositiveButton("Cambiar Contraseña") { dialogInterface, _ ->
                handlePasswordChange(
                    dialogBinding.editUsername.text.toString(),
                    dialogBinding.editNewPassword.text.toString(),
                    dialogBinding.editConfirmPassword.text.toString()
                )
            }
            .setNegativeButton("Cancelar") { dialogInterface, _ ->
                dialogInterface.dismiss()
            }
            .create()

        dialog.show()
    }

    private fun handlePasswordChange(username: String, newPassword: String, confirmPassword: String) {
        if (username.isEmpty()) {
            Toast.makeText(this, "Ingrese el nombre de usuario", Toast.LENGTH_SHORT).show()
            return
        }

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Ingrese la nueva contraseña y su confirmación", Toast.LENGTH_SHORT).show()
            return
        }

        if (newPassword != confirmPassword) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            return
        }

        if (newPassword.length < 4) {
            Toast.makeText(this, "La contraseña debe tener al menos 4 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        // Verificar si el usuario existe
        val user = db.getUserByUsername(username)
        if (user == null) {
            Toast.makeText(this, "Usuario no encontrado", Toast.LENGTH_SHORT).show()
            return
        }

        // Cambiar la contraseña
        if (db.updateUserPassword(username, newPassword)) {
            Toast.makeText(this, "¡Contraseña cambiada exitosamente!", Toast.LENGTH_LONG).show()

            // Actualizar los campos en el login
            binding.inputuser.setText(username)
            binding.inputPasword.setText(newPassword)
        } else {
            Toast.makeText(this, "Error al cambiar la contraseña", Toast.LENGTH_SHORT).show()
        }
    }
}