package com.example.aplicationcompanyapp.user.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplicationcompanyapp.dashboard.ui.Activity_Dash_Board
import com.example.aplicationcompanyapp.databinding.ActivityShowUserBinding
import com.example.aplicationcompanyapp.user.data.UserDatabaseHelper

class Activity_Show_User : AppCompatActivity() {

    private lateinit var binding: ActivityShowUserBinding
    private lateinit var db: UserDatabaseHelper
    private lateinit var adapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        this.binding = ActivityShowUserBinding.inflate(layoutInflater)
        this.db = UserDatabaseHelper(this)
        this.adapter = UserAdapter(db.getAllUsers(), this)
        setContentView(binding.root)

        binding.idRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.idRecyclerView.adapter = this.adapter

        binding.idButtonBack.setOnClickListener {
            val intent = Intent(this, Activity_Dash_Board::class.java)
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.refreshData(db.getAllUsers())
    }
}