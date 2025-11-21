package com.example.aplicationcompanyapp.computer.data

data class ComputerDTO(
    var code: Int = 0,
    var brand: String,
    var model: String,
    var processor: String,
    var ram: Int,
    var storage: Int,
    var price: Int
)