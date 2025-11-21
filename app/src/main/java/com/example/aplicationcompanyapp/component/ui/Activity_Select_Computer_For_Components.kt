package com.example.aplicationcompanyapp.component.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplicationcompanyapp.computer.data.ComputerDatabaseHelper
import com.example.aplicationcompanyapp.databinding.ActivitySelectComputerForComponentsBinding

class Activity_Select_Computer_For_Components : AppCompatActivity() {

    private lateinit var binding: ActivitySelectComputerForComponentsBinding
    private lateinit var db: ComputerDatabaseHelper
    private lateinit var adapter: ComputerSelectionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        this.binding = ActivitySelectComputerForComponentsBinding.inflate(layoutInflater)
        this.db = ComputerDatabaseHelper(this)
        this.adapter = ComputerSelectionAdapter(db.getComputers(), this)
        setContentView(binding.root)

        binding.idRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.idRecyclerView.adapter = this.adapter

        binding.idButtonBack.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.refreshData(db.getComputers())
    }
}