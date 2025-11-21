package com.example.aplicationcompanyapp.computer.ui

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicationcompanyapp.R
import com.example.aplicationcompanyapp.computer.data.ComputerDTO
import com.example.aplicationcompanyapp.computer.data.ComputerDatabaseHelper
import com.example.aplicationcompanyapp.component.data.ComponentDatabaseHelper
import com.google.android.material.button.MaterialButton

class ComputerAdapter(private var computers: List<ComputerDTO>, private var context: Context): RecyclerView.Adapter<ComputerAdapter.ComputerViewHolder>() {

    private val db: ComputerDatabaseHelper = ComputerDatabaseHelper(context)
    private val componentDb: ComponentDatabaseHelper = ComponentDatabaseHelper(context)

    class ComputerViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        val code: TextView = itemView.findViewById(R.id.idComputerCode)
        val brand: TextView = itemView.findViewById(R.id.idComputerBrand)
        val model: TextView = itemView.findViewById(R.id.idComputerModel)
        val processor: TextView = itemView.findViewById(R.id.idComputerProcessor)
        val ram: TextView = itemView.findViewById(R.id.idComputerRam)
        val storage: TextView = itemView.findViewById(R.id.idComputerStorage)
        val price: TextView = itemView.findViewById(R.id.idComputerPrice)
        val updateButton: MaterialButton = itemView.findViewById(R.id.buttonUpdateComputer)
        val deleteButton: MaterialButton = itemView.findViewById(R.id.buttonDeleteComputer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComputerViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.activity_card_computer, parent, false)
        return ComputerViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComputerViewHolder, position: Int) {
        val computer = computers[position]
        holder.code.text = "Código: ${computer.code}"
        holder.brand.text = "Marca: ${computer.brand}"
        holder.model.text = "Modelo: ${computer.model}"
        holder.processor.text = "Procesador: ${computer.processor}"
        holder.ram.text = "RAM: ${computer.ram} GB"
        holder.storage.text = "Almacenamiento: ${computer.storage} GB"
        holder.price.text = "Precio: $${computer.price}"

        holder.deleteButton.setOnClickListener {
            val builder = AlertDialog.Builder(holder.itemView.context)
            builder.setTitle("Confirmar acción")
            builder.setMessage("¿Estás seguro de que quieres eliminar este computador y todos sus componentes?")

            builder.setPositiveButton("Sí") { dialog, _ ->
                // Eliminar componentes primero
                componentDb.deleteComponentsByComputerId(computer.code)
                // Eliminar computador
                db.deleteComputerByCode(computer.code)
                refreshData(db.getComputers())
                Toast.makeText(holder.itemView.context, "¡Computador eliminado!", Toast.LENGTH_SHORT).show()
            }

            builder.setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            builder.show()
        }

        holder.updateButton.setOnClickListener {
            val intent = Intent(holder.itemView.context, Activity_Form_Computer::class.java).apply {
                putExtra("action_type", "UPDATE")
                putExtra("computer_code", computer.code)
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