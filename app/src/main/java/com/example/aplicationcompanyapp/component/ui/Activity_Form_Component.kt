package com.example.aplicationcompanyapp.component.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.aplicationcompanyapp.component.data.ComponentDTO
import com.example.aplicationcompanyapp.component.data.ComponentDatabaseHelper
import com.example.aplicationcompanyapp.computer.data.ComputerDatabaseHelper
import com.example.aplicationcompanyapp.computer.data.ComputerDTO
import com.example.aplicationcompanyapp.databinding.ActivityFormComponentBinding
import com.example.aplicationcompanyapp.utils.Constants

class Activity_Form_Component : AppCompatActivity() {

    private lateinit var binding: ActivityFormComponentBinding
    private lateinit var db: ComponentDatabaseHelper
    private lateinit var computerDb: ComputerDatabaseHelper
    private var computers: List<ComputerDTO> = listOf()
    private var computerIdFromIntent: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        this.binding = ActivityFormComponentBinding.inflate(layoutInflater)
        this.db = ComponentDatabaseHelper(this)
        this.computerDb = ComputerDatabaseHelper(this)
        setContentView(binding.root)

        Log.d("ComponentForm", "Activity_Form_Component iniciada")

        setupSpinners()
        loadComputers()

        val operationType = intent.getStringExtra("action_type")
        computerIdFromIntent = intent.getIntExtra("computer_id", -1)

        Log.d("ComponentForm", "Tipo operación: $operationType, ComputerId: $computerIdFromIntent")

        if (operationType == "UPDATE") {
            val componentId = intent.getIntExtra("component_id", -1)
            Log.d("ComponentForm", "Modo UPDATE para componente ID: $componentId")

            if (componentId == -1) {
                finish()
                return
            }

            val component = db.getComponentById(componentId)
            component?.let {
                // Configurar spinners con datos existentes
                val typeIndex = Constants.COMPONENT_TYPES.indexOf(it.type)
                if (typeIndex != -1) binding.spinnerType.setSelection(typeIndex)

                val manufacturerIndex = Constants.COMPONENT_MANUFACTURERS.indexOf(it.manufacturer)
                if (manufacturerIndex != -1) binding.spinnerManufacturer.setSelection(manufacturerIndex)

                val capacityIndex = Constants.COMPONENT_CAPACITIES.indexOf(it.capacity)
                if (capacityIndex != -1) binding.spinnerCapacity.setSelection(capacityIndex)

                binding.inputPrice.setText(it.price.toString())

                // Seleccionar el computador correspondiente
                val computerIndex = computers.indexOfFirst { computer -> computer.code == it.computerId }
                if (computerIndex != -1) {
                    binding.spinnerComputer.setSelection(computerIndex)
                }
            }
        } else if (computerIdFromIntent != -1) {
            // Si se pasa un computer_id, seleccionar ese computador
            Log.d("ComponentForm", "Seleccionando computador específico: $computerIdFromIntent")
            val computerIndex = computers.indexOfFirst { it.code == computerIdFromIntent }
            if (computerIndex != -1) {
                binding.spinnerComputer.setSelection(computerIndex)
                binding.spinnerComputer.isEnabled = false
                Log.d("ComponentForm", "Computador seleccionado en posición: $computerIndex")
            } else {
                Log.e("ComponentForm", "No se encontró computador con ID: $computerIdFromIntent")
            }
        }

        binding.buttonBack.setOnClickListener {
            Log.d("ComponentForm", "Botón Volver presionado")
            finish()
        }

        binding.buttonAccept.setOnClickListener {
            Log.d("ComponentForm", "Botón Aceptar presionado")
            if (validateInputs()) {
                handleComponentOperation(operationType)
            } else {
                Log.d("ComponentForm", "Validación falló")
            }
        }
    }

    private fun handleComponentOperation(operationType: String?) {
        try {
            val type = binding.spinnerType.selectedItem.toString()
            val manufacturer = binding.spinnerManufacturer.selectedItem.toString()

            // Obtener capacidad del spinner
            val capacityPosition = binding.spinnerCapacity.selectedItemPosition
            val capacity = Constants.COMPONENT_CAPACITIES[capacityPosition]

            val priceText = binding.inputPrice.text.toString()
            val price = priceText.toInt()

            val selectedComputerPosition = binding.spinnerComputer.selectedItemPosition
            val selectedComputer = computers[selectedComputerPosition]
            val computerId = selectedComputer.code

            Log.d("ComponentForm", "Datos capturados - Tipo: $type, Fabricante: $manufacturer, " +
                    "Capacidad: $capacity, Precio: $price, ComputerId: $computerId")

            val component = ComponentDTO(0, type, manufacturer, capacity, price, computerId)

            if (operationType == "CREATE") {
                createComponent(component)
            } else {
                updateComponent(component)
            }
        } catch (e: Exception) {
            Log.e("ComponentForm", "Error procesando operación: ${e.message}")
            Toast.makeText(this, "Error al procesar la operación", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createComponent(component: ComponentDTO) {
        Log.d("ComponentForm", "Intentando crear componente...")
        val result = db.addComponent(component)
        Log.d("ComponentForm", "Resultado de addComponent: $result")

        if (result != -1L) {
            Log.d("ComponentForm", "Componente creado exitosamente con ID: $result")
            Toast.makeText(this, "¡Componente creado exitosamente!", Toast.LENGTH_SHORT).show()
            clearInputs()

            // Si venía de un computador específico, regresar a esa vista
            if (computerIdFromIntent != -1 && !binding.spinnerComputer.isEnabled) {
                Log.d("ComponentForm", "Regresando a vista anterior...")
                finish()
            }
        } else {
            Log.e("ComponentForm", "Error al crear el componente en la base de datos")
            Toast.makeText(this, "Error al crear el componente", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateComponent(component: ComponentDTO) {
        val componentId = intent.getIntExtra("component_id", -1)
        component.id = componentId

        Log.d("ComponentForm", "Intentando actualizar componente ID: $componentId")
        val result = db.updateComponent(component)
        Log.d("ComponentForm", "Resultado de updateComponent: $result")

        if (result > 0) {
            Log.d("ComponentForm", "Componente actualizado exitosamente")
            Toast.makeText(this, "¡Componente actualizado exitosamente!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Log.e("ComponentForm", "Error al actualizar el componente")
            Toast.makeText(this, "Error al actualizar el componente", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupSpinners() {
        try {
            Log.d("ComponentForm", "Configurando spinners...")

            // Spinner de Tipo
            val typeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Constants.COMPONENT_TYPES)
            typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerType.adapter = typeAdapter

            // Spinner de Fabricante
            val manufacturerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Constants.COMPONENT_MANUFACTURERS)
            manufacturerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerManufacturer.adapter = manufacturerAdapter

            // Spinner de Capacidad (con "GB")
            val capacityStrings = Constants.COMPONENT_CAPACITIES.map { "$it GB" }
            val capacityAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, capacityStrings)
            capacityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerCapacity.adapter = capacityAdapter

            Log.d("ComponentForm", "Spinners configurados exitosamente")
        } catch (e: Exception) {
            Log.e("ComponentForm", "Error configurando spinners: ${e.message}")
        }
    }

    private fun loadComputers() {
        try {
            computers = computerDb.getComputers()
            Log.d("ComponentForm", "Computadores cargados: ${computers.size}")

            val computerStrings = computers.map { "Código: ${it.code} - ${it.brand} ${it.model}" }
            val computerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, computerStrings)
            computerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerComputer.adapter = computerAdapter

            if (computers.isEmpty()) {
                Toast.makeText(this, "No hay computadores disponibles. Cree un computador primero.", Toast.LENGTH_LONG).show()
                Log.w("ComponentForm", "No hay computadores disponibles")
            }
        } catch (e: Exception) {
            Log.e("ComponentForm", "Error cargando computadores: ${e.message}")
            Toast.makeText(this, "Error al cargar computadores", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validateInputs(): Boolean {
        Log.d("ComponentForm", "Validando inputs...")

        // Validar precio
        if (binding.inputPrice.text.toString().isEmpty()) {
            binding.inputPrice.error = "Ingrese el precio"
            Log.d("ComponentForm", "Validación falló: precio vacío")
            return false
        }

        val price = binding.inputPrice.text.toString().toIntOrNull()
        if (price == null || price <= 0) {
            binding.inputPrice.error = "Ingrese un precio válido (número positivo)"
            Log.d("ComponentForm", "Validación falló: precio inválido")
            return false
        }

        if (computers.isEmpty()) {
            Toast.makeText(this, "No hay computadores disponibles", Toast.LENGTH_SHORT).show()
            Log.d("ComponentForm", "Validación falló: no hay computadores")
            return false
        }

        Log.d("ComponentForm", "Validación exitosa")
        return true
    }

    private fun clearInputs() {
        Log.d("ComponentForm", "Limpiando inputs...")
        binding.inputPrice.setText("")
        binding.spinnerType.setSelection(0)
        binding.spinnerManufacturer.setSelection(0)
        binding.spinnerCapacity.setSelection(0)
        if (binding.spinnerComputer.isEnabled) {
            binding.spinnerComputer.setSelection(0)
        }
        Log.d("ComponentForm", "Inputs limpiados")
    }
}