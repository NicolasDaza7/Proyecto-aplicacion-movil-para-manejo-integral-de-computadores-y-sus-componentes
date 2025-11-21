package com.example.aplicationcompanyapp.component.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplicationcompanyapp.component.data.ComponentDatabaseHelper
import com.example.aplicationcompanyapp.databinding.ActivityShowComponentsBinding

class Activity_Show_Components : AppCompatActivity() {

    private lateinit var binding: ActivityShowComponentsBinding
    private lateinit var db: ComponentDatabaseHelper
    private lateinit var adapter: ComponentAdapter
    private var computerId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        this.binding = ActivityShowComponentsBinding.inflate(layoutInflater)
        this.db = ComponentDatabaseHelper(this)

        computerId = intent.getIntExtra("computer_id", -1)
        val computerBrand = intent.getStringExtra("computer_brand") ?: ""
        val computerModel = intent.getStringExtra("computer_model") ?: ""

        Log.d("ShowComponents", "ComputerId recibido: $computerId, Marca: $computerBrand, Modelo: $computerModel")

        binding.titleApp.text = "Componentes de: $computerBrand $computerModel"

        // Obtener componentes de la base de datos
        val components = db.getComponentsByComputerId(computerId)
        Log.d("ShowComponents", "Componentes encontrados: ${components.size} para computerId: $computerId")

        this.adapter = ComponentAdapter(components, this)
        setContentView(binding.root)

        binding.idRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.idRecyclerView.adapter = this.adapter

        binding.idButtonBack.setOnClickListener {
            finish()
        }

        binding.idButtonAddComponent.setOnClickListener {
            Log.d("ShowComponents", "Agregar componente para computerId: $computerId")
            val intent = Intent(this, Activity_Form_Component::class.java).apply {
                putExtra("action_type", "CREATE")
                putExtra("computer_id", computerId)
            }
            startActivity(intent)
        }

        // Mostrar mensaje si no hay componentes
        if (components.isEmpty()) {
            Toast.makeText(this, "No hay componentes para este computador. Agregue componentes.", Toast.LENGTH_LONG).show()
            Log.d("ShowComponents", "No hay componentes para mostrar")
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d("ShowComponents", "onResume - Actualizando lista de componentes")

        // Actualizar la lista cuando se regrese a esta actividad
        val updatedComponents = db.getComponentsByComputerId(computerId)
        adapter.refreshData(updatedComponents)
        Log.d("ShowComponents", "Componentes actualizados: ${updatedComponents.size}")

        if (updatedComponents.isEmpty()) {
            Toast.makeText(this, "No hay componentes para este computador. Agregue componentes.", Toast.LENGTH_SHORT).show()
        }
    }
}