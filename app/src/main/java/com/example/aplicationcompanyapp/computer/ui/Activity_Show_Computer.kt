package com.example.aplicationcompanyapp.computer.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplicationcompanyapp.computer.data.ComputerDatabaseHelper
import com.example.aplicationcompanyapp.databinding.ActivityShowComputerBinding

class Activity_Show_Computer : AppCompatActivity() {

    private lateinit var binding: ActivityShowComputerBinding
    private lateinit var db: ComputerDatabaseHelper
    private lateinit var adapter: ComputerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        this.binding = ActivityShowComputerBinding.inflate(layoutInflater)
        this.db = ComputerDatabaseHelper(this)

        // Obtener computadores de la base de datos
        val computers = db.getComputers()
        this.adapter = ComputerAdapter(computers, this)

        setContentView(binding.root)

        binding.idRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.idRecyclerView.adapter = this.adapter

        binding.idButtonBack.setOnClickListener {
            finish()
        }

        // Mostrar mensaje si no hay computadores
        if (computers.isEmpty()) {
            Toast.makeText(this, "No hay computadores registrados. Cree un computador primero.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        // Actualizar la lista cuando se regrese a esta actividad
        val updatedComputers = db.getComputers()
        adapter.refreshData(updatedComputers)
    }
}