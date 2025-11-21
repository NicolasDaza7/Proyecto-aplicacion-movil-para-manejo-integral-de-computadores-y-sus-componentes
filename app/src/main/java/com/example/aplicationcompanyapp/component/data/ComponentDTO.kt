package com.example.aplicationcompanyapp.component.data

data class ComponentDTO(
    var id: Int = 0,
    var type: String,
    var manufacturer: String,
    var capacity: Int,
    var price: Int,
    var computerId: Int
)