package com.example.aplicationcompanyapp.component.ui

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
import com.example.aplicationcompanyapp.component.data.ComponentDTO
import com.example.aplicationcompanyapp.component.data.ComponentDatabaseHelper
import com.google.android.material.button.MaterialButton

class ComponentAdapter(private var components: List<ComponentDTO>, private var context: Context): RecyclerView.Adapter<ComponentAdapter.ComponentViewHolder>() {

    private val db: ComponentDatabaseHelper = ComponentDatabaseHelper(context)

    class ComponentViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        val type: TextView = itemView.findViewById(R.id.idComponentType)
        val manufacturer: TextView = itemView.findViewById(R.id.idComponentManufacturer)
        val capacity: TextView = itemView.findViewById(R.id.idComponentCapacity)
        val price: TextView = itemView.findViewById(R.id.idComponentPrice)
        val updateButton: MaterialButton = itemView.findViewById(R.id.buttonUpdateComponent)
        val deleteButton: MaterialButton = itemView.findViewById(R.id.buttonDeleteComponent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComponentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.activity_card_component, parent, false)
        return ComponentViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComponentViewHolder, position: Int) {
        val component = components[position]
        holder.type.text = "Tipo: ${component.type}"
        holder.manufacturer.text = "Fabricante: ${component.manufacturer}"
        holder.capacity.text = "Capacidad: ${component.capacity} GB"
        holder.price.text = "Precio: $${component.price}"

        holder.deleteButton.setOnClickListener {
            val builder = AlertDialog.Builder(holder.itemView.context)
            builder.setTitle("Confirmar acción")
            builder.setMessage("¿Estás seguro de que quieres eliminar este componente?")

            builder.setPositiveButton("Sí") { dialog, _ ->
                db.deleteComponentById(component.id)
                refreshData(db.getComponentsByComputerId(component.computerId))
                Toast.makeText(holder.itemView.context, "¡Componente eliminado!", Toast.LENGTH_SHORT).show()
            }

            builder.setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            builder.show()
        }

        holder.updateButton.setOnClickListener {
            val intent = Intent(holder.itemView.context, Activity_Form_Component::class.java).apply {
                putExtra("action_type", "UPDATE")
                putExtra("component_id", component.id)
            }
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = components.size

    fun refreshData(newComponents: List<ComponentDTO>){
        components = newComponents
        notifyDataSetChanged()
    }
}