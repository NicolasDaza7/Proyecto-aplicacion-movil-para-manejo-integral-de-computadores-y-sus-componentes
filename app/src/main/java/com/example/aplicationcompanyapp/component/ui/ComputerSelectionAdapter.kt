package com.example.aplicationcompanyapp.component.ui

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicationcompanyapp.R
import com.example.aplicationcompanyapp.computer.data.ComputerDTO
import com.google.android.material.button.MaterialButton

class ComputerSelectionAdapter(private var computers: List<ComputerDTO>, private var context: Context): RecyclerView.Adapter<ComputerSelectionAdapter.ComputerSelectionViewHolder>() {

    class ComputerSelectionViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        val code: TextView = itemView.findViewById(R.id.idComputerCode)
        val brand: TextView = itemView.findViewById(R.id.idComputerBrand)
        val model: TextView = itemView.findViewById(R.id.idComputerModel)
        val processor: TextView = itemView.findViewById(R.id.idComputerProcessor)
        val viewComponentsButton: MaterialButton = itemView.findViewById(R.id.buttonViewComponents)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComputerSelectionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.activity_card_computer_selection, parent, false)
        return ComputerSelectionViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComputerSelectionViewHolder, position: Int) {
        val computer = computers[position]
        holder.code.text = "Código: ${computer.code}"
        holder.brand.text = "Marca: ${computer.brand}"
        holder.model.text = "Modelo: ${computer.model}"
        holder.processor.text = "Procesador: ${computer.processor}"

        holder.viewComponentsButton.setOnClickListener {
            val intent = Intent(holder.itemView.context, Activity_Show_Components::class.java).apply {
                putExtra("computer_id", computer.code)
                putExtra("computer_brand", computer.brand)
                putExtra("computer_model", computer.model)
            }
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = computers.size

    fun refreshData(newComputers: List<ComputerDTO>){
        computers = newComputers
        notifyDataSetChanged()
    }
}