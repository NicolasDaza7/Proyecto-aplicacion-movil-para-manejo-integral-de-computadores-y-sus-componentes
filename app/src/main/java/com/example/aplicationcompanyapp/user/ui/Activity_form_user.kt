package com.example.aplicationcompanyapp.user.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.aplicationcompanyapp.dashboard.ui.Activity_Dash_Board
import com.example.aplicationcompanyapp.databinding.ActivityFormUserBinding
import com.example.aplicationcompanyapp.user.data.UserDTO
import com.example.aplicationcompanyapp.user.data.UserDatabaseHelper

class Activity_form_user : AppCompatActivity() {

    private lateinit var binding: ActivityFormUserBinding
    private lateinit var db: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        this.binding = ActivityFormUserBinding.inflate(layoutInflater)
        this.db = UserDatabaseHelper(this)
        setContentView(binding.root)

        /* Se obtiene el tipo de operación que se va a ejecutar en la operación */
        val operationType = intent.getStringExtra("action_type")
        if (operationType == "UPDATE") {
            /* Se obtiene el identificador de user ID recibido por parámetro */
            val userId = intent.getIntExtra("user_id", -1)
            if (userId == -1) {
                finish()
                return
            }

            /* Se consulta la información de usuario */
            val user = db.getUserById(userId)

            /* Se asigna la información a los componentes visuales */
            user?.let {
                this.binding.inputUserName.setText(it.username)
                this.binding.inputPassword.setText(it.password)
            }
        }

        this.binding.buttonBack.setOnClickListener {
            if (operationType == "CREATE") {
                val intent = Intent(this, Activity_Dash_Board::class.java)
                startActivity(intent)
            } else {
                val intent = Intent(this, Activity_Show_User::class.java)
                startActivity(intent)
            }
            finish()
        }

        this.binding.buttonAccept.setOnClickListener {
            if (operationType == "CREATE") {
                handleCreateUser()
            } else {
                handleUpdateUser()
            }
        }
    }

    private fun handleCreateUser() {
        val username = this.binding.inputUserName.text.toString().trim()
        val password = this.binding.inputPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese usuario y contraseña", Toast.LENGTH_SHORT).show()
            return
        }

        /* Validar si el usuario existe */
        if (db.validateUser(username, password)) {
            /* El usuario ya existe con esas credenciales, no se agrega */
            Toast.makeText(this, "¡El registro ya existe en BD!", Toast.LENGTH_SHORT).show()
        } else {
            /* Se agrega el registro en BD*/
            val userDTO = UserDTO(0, username, password)
            if (db.insertUser(userDTO)) {
                Toast.makeText(this, "¡Registro de usuario agregado!", Toast.LENGTH_SHORT).show()
                /* Se limpian los datos */
                this.binding.inputUserName.setText("")
                this.binding.inputPassword.setText("")
            } else {
                Toast.makeText(this, "Error al agregar usuario", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleUpdateUser() {
        val userId = intent.getIntExtra("user_id", -1)
        val username = this.binding.inputUserName.text.toString().trim()
        val password = this.binding.inputPassword.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese usuario y contraseña", Toast.LENGTH_SHORT).show()
            return
        }

        val userDTO = UserDTO(userId, username, password)
        if (db.updateUser(userDTO)) {
            Toast.makeText(this, "¡Registro de usuario actualizado!", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, Activity_Show_User::class.java)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Error al actualizar usuario", Toast.LENGTH_SHORT).show()
        }
    }
}