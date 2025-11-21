package com.example.aplicationcompanyapp.user.ui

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
import com.example.aplicationcompanyapp.user.data.UserDTO
import com.example.aplicationcompanyapp.user.data.UserDatabaseHelper
import com.google.android.material.button.MaterialButton

class UserAdapter(private var users: List<UserDTO>, private var context: Context): RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    private val db: UserDatabaseHelper = UserDatabaseHelper(context)

    class UserViewHolder(itemView: View): RecyclerView.ViewHolder(itemView){
        val username: TextView = itemView.findViewById(R.id.idUsername)
        val password: TextView = itemView.findViewById(R.id.idPassword)
        val updateButton: MaterialButton = itemView.findViewById(R.id.buttonUpdate)
        val deleteButton: MaterialButton = itemView.findViewById(R.id.buttonDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.activity_card_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]
        holder.username.text = "Usuario: ${user.username}"
        holder.password.text = "Contraseña: ${user.password}"

        holder.deleteButton.setOnClickListener {
            val builder = AlertDialog.Builder(holder.itemView.context)
            builder.setTitle("Confirmar acción")
            builder.setMessage("¿Estás seguro de que quieres eliminar este usuario?")

            builder.setPositiveButton("Sí") { dialog, _ ->
                if (db.deleteUserById(user.id)) {
                    refreshData(db.getAllUsers())
                    Toast.makeText(holder.itemView.context, "¡Usuario eliminado!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(holder.itemView.context, "Error al eliminar usuario", Toast.LENGTH_SHORT).show()
                }
            }

            builder.setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            builder.show()
        }

        holder.updateButton.setOnClickListener {
            val intent = Intent(holder.itemView.context, Activity_form_user::class.java).apply {
                putExtra("action_type", "UPDATE")
                putExtra("user_id", user.id)
            }
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = users.size

    fun refreshData(newUsers: List<UserDTO>){
        users = newUsers
        notifyDataSetChanged()
    }
}