package com.example.aplicationcompanyapp.dashboard.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.aplicationcompanyapp.databinding.ActivityDashBoardBinding
import com.example.aplicationcompanyapp.developer.ui.Activity_Developer_Info
import com.example.aplicationcompanyapp.user.ui.Activity_Show_User
import com.example.aplicationcompanyapp.user.ui.Activity_form_user

class Activity_Dash_Board : AppCompatActivity() {

    private lateinit var binding: ActivityDashBoardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.binding = ActivityDashBoardBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(this.binding.root)

        setupUserListeners()
        setupComputerListeners()
        setupComponentListeners()
        setupOtherListeners()
    }

    private fun setupUserListeners() {
        this.binding.idCardShowUsers.setOnClickListener {
            val intent = Intent(this, Activity_Show_User::class.java)
            startActivity(intent)
        }

        this.binding.idCardCreateUsers.setOnClickListener {
            val intent = Intent(this, Activity_form_user::class.java).apply {
                putExtra("action_type", "CREATE")
            }
            startActivity(intent)
        }
    }

    private fun setupComputerListeners() {
        this.binding.idCardViewObject1.setOnClickListener {
            val intent = Intent(this, com.example.aplicationcompanyapp.computer.ui.Activity_Show_Computer::class.java)
            startActivity(intent)
        }

        this.binding.idCardCreateObject1.setOnClickListener {
            val intent = Intent(this, com.example.aplicationcompanyapp.computer.ui.Activity_Form_Computer::class.java).apply {
                putExtra("action_type", "CREATE")
            }
            startActivity(intent)
        }
    }

    private fun setupComponentListeners() {
        this.binding.idCardViewObject2.setOnClickListener {
            val intent = Intent(this, com.example.aplicationcompanyapp.component.ui.Activity_Select_Computer_For_Components::class.java)
            startActivity(intent)
        }

        this.binding.idCardCreateObject2.setOnClickListener {
            val intent = Intent(this, com.example.aplicationcompanyapp.component.ui.Activity_Form_Component::class.java).apply {
                putExtra("action_type", "CREATE")
            }
            startActivity(intent)
        }
    }

    private fun setupOtherListeners() {
        // CORREGIDO: Info Desarrollador
        this.binding.idCardLogOut.setOnClickListener {
            val intent = Intent(this, Activity_Developer_Info::class.java)
            startActivity(intent)
        }

        // CORREGIDO: Salir de la aplicación
        this.binding.idCardInfoDev.setOnClickListener {
            Toast.makeText(this, "Cerrando sesión...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, Activity_Introduction::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}