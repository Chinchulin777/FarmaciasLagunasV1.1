package com.example.farmacialagunas

data class Medicamento(
    val id: Int,
    val nombre: String,
    val principioActivo: String,
    val stock: Int,
    val lote: String,
    val fechaVencimiento: String
)