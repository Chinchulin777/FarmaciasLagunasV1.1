package com.example.farmacialagunas

data class Proveedor(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val telefono: String,
    val correo: String,
    val ubicacion: String,
    val estado: String
)