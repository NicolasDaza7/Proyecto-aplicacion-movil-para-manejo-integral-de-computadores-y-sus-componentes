package com.example.aplicationcompanyapp.computer.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.aplicationcompanyapp.computer.data.ComputerDTO
import com.example.aplicationcompanyapp.computer.data.ComputerDatabaseHelper
import com.example.aplicationcompanyapp.databinding.ActivityFormComputerBinding
import com.example.aplicationcompanyapp.utils.Constants

class Activity_Form_Computer : AppCompatActivity() {

    private lateinit var binding: ActivityFormComputerBinding
    private lateinit var db: ComputerDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        this.binding = ActivityFormComputerBinding.inflate(layoutInflater)
        this.db = ComputerDatabaseHelper(this)
        setContentView(binding.root)

        Log.d("ComputerForm", "Activity_Form_Computer creada")

        setupSpinners()
        val operationType = intent.getStringExtra("action_type")
        Log.d("ComputerForm", "Tipo de operación: $operationType")

        if(operationType == "UPDATE"){
            val computerCode = intent.getIntExtra("computer_code", -1)
            Log.d("ComputerForm", "Modo UPDATE para código: $computerCode")
            if(computerCode == -1){
                finish()
            }
            val computer = db.getComputerByCode(computerCode)
            computer?.let {
                binding.inputCode.setText(it.code.toString())
                binding.inputCode.isEnabled = false
                binding.spinnerBrand.setSelection(Constants.COMPUTER_BRANDS.indexOf(it.brand))
                binding.spinnerModel.setSelection(Constants.COMPUTER_MODELS.indexOf(it.model))
                binding.spinnerProcessor.setSelection(Constants.PROCESSORS.indexOf(it.processor))
                binding.inputRam.setText(it.ram.toString())
                binding.inputStorage.setText(it.storage.toString())
                binding.inputPrice.setText(it.price.toString())
                Log.d("ComputerForm", "Datos del computador cargados para edición")
            }
        } else {
            Log.d("ComputerForm", "Modo CREATE")
        }

        binding.buttonBack.setOnClickListener {
            Log.d("ComputerForm", "Botón Volver presionado")
            finish()
        }

        binding.buttonAccept.setOnClickListener {
            Log.d("ComputerForm", "Botón Aceptar presionado")
            if(validateInputs()){
                val code = binding.inputCode.text.toString().toInt()
                val brand = binding.spinnerBrand.selectedItem.toString()
                val model = binding.spinnerModel.selectedItem.toString()
                val processor = binding.spinnerProcessor.selectedItem.toString()
                val ram = binding.inputRam.text.toString().toInt()
                val storage = binding.inputStorage.text.toString().toInt()
                val price = binding.inputPrice.text.toString().toInt()

                Log.d("ComputerForm", "Datos capturados - Código: $code, Marca: $brand, Modelo: $model, Procesador: $processor, RAM: $ram, Almacenamiento: $storage, Precio: $price")

                val computer = ComputerDTO(code, brand, model, processor, ram, storage, price)

                if(operationType == "CREATE"){
                    // Validar que el código sea único
                    if(db.computerExists(code)){
                        Log.e("ComputerForm", "Código duplicado: $code")
                        Toast.makeText(this, "¡El código $code ya existe! Use un código diferente.", Toast.LENGTH_LONG).show()
                        return@setOnClickListener
                    }

                    Log.d("ComputerForm", "Intentando crear computador...")
                    val result = db.addComputer(computer)
                    Log.d("ComputerForm", "Resultado de addComputer: $result")

                    if(result != -1L){
                        Log.d("ComputerForm", "Computador creado exitosamente con ID: $result")
                        Toast.makeText(this, "¡Computador creado exitosamente!", Toast.LENGTH_SHORT).show()
                        clearInputs()
                    } else {
                        Log.e("ComputerForm", "Error al crear el computador en la base de datos")
                        Toast.makeText(this, "Error al crear el computador. Verifique los logs.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Log.d("ComputerForm", "Intentando actualizar computador...")
                    val result = db.updateComputer(computer)
                    Log.d("ComputerForm", "Resultado de updateComputer: $result")

                    if(result > 0){
                        Log.d("ComputerForm", "Computador actualizado exitosamente")
                        Toast.makeText(this, "¡Computador actualizado exitosamente!", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Log.e("ComputerForm", "Error al actualizar el computador")
                        Toast.makeText(this, "Error al actualizar el computador", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Log.d("ComputerForm", "Validación de inputs falló")
            }
        }
    }

    private fun setupSpinners() {
        try {
            Log.d("ComputerForm", "Configurando spinners...")
            val brandAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Constants.COMPUTER_BRANDS)
            brandAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerBrand.adapter = brandAdapter

            val modelAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Constants.COMPUTER_MODELS)
            modelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerModel.adapter = modelAdapter

            val processorAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, Constants.PROCESSORS)
            processorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerProcessor.adapter = processorAdapter
            Log.d("ComputerForm", "Spinners configurados exitosamente")
        } catch (e: Exception) {
            Log.e("ComputerForm", "Error configurando spinners: ${e.message}")
        }
    }

    private fun validateInputs(): Boolean {
        Log.d("ComputerForm", "Validando inputs...")

        // Validar código
        if(binding.inputCode.text.toString().isEmpty()){
            binding.inputCode.error = "Ingrese un código"
            Log.d("ComputerForm", "Validación falló: código vacío")
            return false
        }

        val code = binding.inputCode.text.toString().toIntOrNull()
        if(code == null || code <= 0){
            binding.inputCode.error = "Ingrese un código válido (número positivo)"
            Log.d("ComputerForm", "Validación falló: código inválido")
            return false
        }

        // Validar RAM
        if(binding.inputRam.text.toString().isEmpty()){
            binding.inputRam.error = "Ingrese la RAM"
            Log.d("ComputerForm", "Validación falló: RAM vacía")
            return false
        }

        val ram = binding.inputRam.text.toString().toIntOrNull()
        if(ram == null || ram <= 0){
            binding.inputRam.error = "Ingrese una RAM válida (número positivo)"
            Log.d("ComputerForm", "Validación falló: RAM inválida")
            return false
        }

        // Validar almacenamiento
        if(binding.inputStorage.text.toString().isEmpty()){
            binding.inputStorage.error = "Ingrese el almacenamiento"
            Log.d("ComputerForm", "Validación falló: almacenamiento vacío")
            return false
        }

        val storage = binding.inputStorage.text.toString().toIntOrNull()
        if(storage == null || storage <= 0){
            binding.inputStorage.error = "Ingrese un almacenamiento válido (número positivo)"
            Log.d("ComputerForm", "Validación falló: almacenamiento inválido")
            return false
        }

        // Validar precio
        if(binding.inputPrice.text.toString().isEmpty()){
            binding.inputPrice.error = "Ingrese el precio"
            Log.d("ComputerForm", "Validación falló: precio vacío")
            return false
        }

        val price = binding.inputPrice.text.toString().toIntOrNull()
        if(price == null || price <= 0){
            binding.inputPrice.error = "Ingrese un precio válido (número positivo)"
            Log.d("ComputerForm", "Validación falló: precio inválido")
            return false
        }

        Log.d("ComputerForm", "Validación exitosa")
        return true
    }

    private fun clearInputs() {
        Log.d("ComputerForm", "Limpiando inputs...")
        binding.inputCode.setText("")
        binding.inputRam.setText("")
        binding.inputStorage.setText("")
        binding.inputPrice.setText("")
        binding.spinnerBrand.setSelection(0)
        binding.spinnerModel.setSelection(0)
        binding.spinnerProcessor.setSelection(0)
        Log.d("ComputerForm", "Inputs limpiados")
    }
}