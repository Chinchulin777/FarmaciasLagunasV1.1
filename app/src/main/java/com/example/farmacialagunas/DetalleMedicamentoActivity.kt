package com.example.farmacialagunas

import android.database.Cursor
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class DetalleMedicamentoActivity : AppCompatActivity() {

    private lateinit var dbHelper: FarmaciaDbHelper

    private lateinit var tvProveedor: TextView
    private lateinit var tvNombre: TextView
    private lateinit var tvPrincipio: TextView
    private lateinit var tvStock: TextView
    private lateinit var tvLote: TextView
    private lateinit var tvVencimiento: TextView
    private lateinit var btnEditar: TextView

    private var medicamentoId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_medicamento)

        dbHelper = FarmaciaDbHelper(this)

        tvNombre = findViewById(R.id.tv_detalle_nombre)
        tvProveedor = findViewById(R.id.tv_detalle_proveedor)
        tvPrincipio = findViewById(R.id.tv_detalle_principio)
        tvStock = findViewById(R.id.tv_detalle_stock)
        tvLote = findViewById(R.id.tv_detalle_lote)
        tvVencimiento = findViewById(R.id.tv_detalle_vencimiento)
        btnEditar = findViewById(R.id.btn_detalle_editar)

        medicamentoId = intent.getIntExtra("MEDICAMENTO_ID", -1)

        if (medicamentoId != -1) {
            cargarDatosMedicamento(medicamentoId)
        }


        btnEditar.setOnClickListener {
            mostrarDialogEditar()
        }
    }

    private fun cargarDatosMedicamento(id: Int) {
        val cursor: Cursor = dbHelper.obtenerMedicamentoPorId(id)

        if (cursor.moveToFirst()) {
            val nombre = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_NOMBRE))
            val principio = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_PRINCIPIO))
            val stock = cursor.getInt(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_STOCK))
            val lote = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_LOTE))
            val vencimiento = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_VENCIMIENTO))
            val ultimoProveedor = dbHelper.obtenerUltimoProveedor(id)
            tvProveedor.text = ultimoProveedor
            tvNombre.text = nombre
            tvPrincipio.text = principio
            tvStock.text = "$stock unidades"
            tvLote.text = lote
            tvVencimiento.text = vencimiento

        }
        cursor.close()
    }

    private fun mostrarDialogEditar() {
        // 1. Inflar el diseño personalizado que creamos
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_editar_medicamento, null)

        // 2. Enlazar los campos del diálogo
        val etNombre = dialogView.findViewById<EditText>(R.id.et_dialog_nombre)
        val etPrincipio = dialogView.findViewById<EditText>(R.id.et_dialog_principio)
        val etStock = dialogView.findViewById<EditText>(R.id.et_dialog_stock)
        val etLote = dialogView.findViewById<EditText>(R.id.et_dialog_lote)
        val etVencimiento = dialogView.findViewById<EditText>(R.id.et_dialog_vencimiento)
        val etProveedor = dialogView.findViewById<EditText>(R.id.et_dialog_proveedor)
        val btnCancelar = dialogView.findViewById<Button>(R.id.btn_cancelar_dialog)
        val btnGuardar = dialogView.findViewById<Button>(R.id.btn_guardar_dialog)

        // 3. Rellenar los campos del diálogo con el texto actual que está en pantalla
        etNombre.setText(tvNombre.text)
        etPrincipio.setText(tvPrincipio.text)
        etStock.setText(tvStock.text.toString().replace(" unidades", ""))
        etLote.setText(tvLote.text)
        etVencimiento.setText(tvVencimiento.text)
        etProveedor.setText(tvProveedor.text)


        // 4. Construir y mostrar el AlertDialog
        val builder = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false) // Obliga a usar los botones de guardar o cancelar

        val alertDialog = builder.create()
        alertDialog.show()

        // 5. Acción del botón Cancelar
        btnCancelar.setOnClickListener {
            alertDialog.dismiss()
        }

        // 6. Acción del botón Guardar (CÓDIGO CORREGIDO)
        btnGuardar.setOnClickListener {
            val nuevoNombre = etNombre.text.toString().trim()
            val nuevoPrincipio = etPrincipio.text.toString().trim()
            val nuevoStockStr = etStock.text.toString().trim()
            val nuevoLote = etLote.text.toString().trim()
            val nuevoVencimiento = etVencimiento.text.toString().trim()
            val nuevoProveedor = etProveedor.text.toString().trim()

            // Unificamos la validación para que verifique absolutamente todos los campos
            if (nuevoNombre.isEmpty() || nuevoPrincipio.isEmpty() || nuevoStockStr.isEmpty() ||
                nuevoLote.isEmpty() || nuevoVencimiento.isEmpty() || nuevoProveedor.isEmpty()) {
                Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nuevoStock = nuevoStockStr.toInt()

            // 1. Guardar cambios del medicamento en su tabla (Respetando el orden original de tus parámetros)
            val exitoMedicamento = dbHelper.actualizarMedicamentoCompleto(
                medicamentoId, nuevoNombre, nuevoPrincipio, nuevoStock, nuevoLote, nuevoVencimiento
            )

            // 2. Guardar el cambio del proveedor en la tabla movimientos
            dbHelper.actualizarUltimoProveedor(medicamentoId, nuevoProveedor)

            // Si el medicamento se guardó bien, cerramos y refrescamos la pantalla
            if (exitoMedicamento) {
                Toast.makeText(this, "Medicamento actualizado con éxito", Toast.LENGTH_SHORT).show()
                // Volvemos a leer la BD para actualizar los datos que se ven de fondo
                cargarDatosMedicamento(medicamentoId)
                alertDialog.dismiss()
            } else {
                Toast.makeText(this, "Error al actualizar en la base de datos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}