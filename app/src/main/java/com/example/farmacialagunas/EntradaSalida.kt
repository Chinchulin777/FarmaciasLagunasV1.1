package com.example.farmacialagunas

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

// Importaciones de tu API
import com.example.farmacialagunas.api.RetrofitClient
import com.example.farmacialagunas.api.FdaResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EntradaSalida : AppCompatActivity() {

    private lateinit var dbHelper: FarmaciaDbHelper
    private var tipoMovimientoSeleccionado = "Entrada" // Por defecto en verde

    // Listas para almacenar los datos locales
    private var listaMedicamentos = mutableListOf<String>()
    private var listaProveedores = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_entrada_salida)

        dbHelper = FarmaciaDbHelper(this)

        // 1. VINCULAR VISTAS
        val btnVolver = findViewById<ImageView>(R.id.btn_volver)
        val btnEntrada = findViewById<TextView>(R.id.btn_entrada)
        val btnSalida = findViewById<TextView>(R.id.btn_salida)
        val etMedicamento = findViewById<AutoCompleteTextView>(R.id.et_medicamento)
        val etCantidad = findViewById<EditText>(R.id.et_cantidad)
        val btnScan = findViewById<ImageView>(R.id.btn_scan)
        val etLote = findViewById<EditText>(R.id.et_lote)
        val etFecha = findViewById<EditText>(R.id.et_fecha)
        val tvProveedor = findViewById<TextView>(R.id.tv_proveedor)
        val btnNuevoProveedor = findViewById<TextView>(R.id.btn_nuevo_proveedor)
        val btnConfirmar = findViewById<Button>(R.id.btn_confirmar)
        val btnCancelar = findViewById<Button>(R.id.btn_cancelar)

        // Cargar listas desde SQLite
        cargarDatosDesdeBaseDeDatos()

        // 2. CONFIGURAR AUTOCOMPLETE
        val adapterMedicamentos = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, listaMedicamentos)
        etMedicamento.setAdapter(adapterMedicamentos)
        etMedicamento.threshold = 1 // Mostrar sugerencia desde la primera letra

        etMedicamento.setOnClickListener {
            if (listaMedicamentos.isNotEmpty()) etMedicamento.showDropDown()
        }
        etMedicamento.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus && listaMedicamentos.isNotEmpty()) etMedicamento.showDropDown()
        }

        // 3. ACCIONES PARA BOTONES DE RETROCESO
        btnVolver.setOnClickListener { finish() }
        btnCancelar.setOnClickListener { finish() }

        // 4. CONTROL DE TIPO DE MOVIMIENTO
        btnEntrada.setBackgroundColor(Color.parseColor("#FFFFFF"))
        btnEntrada.setTextColor(Color.parseColor("#2ECC71"))

        btnEntrada.setOnClickListener {
            tipoMovimientoSeleccionado = "Entrada"
            btnEntrada.setBackgroundColor(Color.parseColor("#FFFFFF"))
            btnEntrada.setTextColor(Color.parseColor("#2ECC71"))

            btnSalida.setBackgroundColor(Color.parseColor("#E5E7EB"))
            btnSalida.setTextColor(Color.parseColor("#6B7280"))
        }

        btnSalida.setOnClickListener {
            tipoMovimientoSeleccionado = "Salida"
            btnSalida.setBackgroundColor(Color.parseColor("#EF4444"))
            btnSalida.setTextColor(Color.parseColor("#FFFFFF"))

            btnEntrada.setBackgroundColor(Color.parseColor("#FFFFFF"))
            btnEntrada.setTextColor(Color.parseColor("#6B7280"))
        }

        // 5. DATE PICKER
        etFecha.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                etFecha.setText(String.format("%02d/%02d/%d", day, month + 1, year))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        // 6. SELECTOR DE PROVEEDORES
        tvProveedor.setOnClickListener {
            if (listaProveedores.isEmpty()) {
                Toast.makeText(this, "No hay proveedores registrados", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val proveedoresArray = listaProveedores.toTypedArray()
            AlertDialog.Builder(this).setTitle("Seleccionar Proveedor")
                .setItems(proveedoresArray) { _, position ->
                    tvProveedor.text = proveedoresArray[position]
                    tvProveedor.setTextColor(Color.parseColor("#111827"))
                }.show()
        }

        // Botones extra visuales
        btnScan.setOnClickListener { Toast.makeText(this, "Próximamente", Toast.LENGTH_SHORT).show() }
        btnNuevoProveedor.setOnClickListener { Toast.makeText(this, "Ir a Nuevo Proveedor", Toast.LENGTH_SHORT).show() }

        // 7. BOTÓN CONFIRMAR: LA MAGIA DE LA API OCURRE AQUÍ
        btnConfirmar.setOnClickListener {
            val medNombre = etMedicamento.text.toString().trim()
            val cantidadStr = etCantidad.text.toString().trim()
            val loteStr = etLote.text.toString().trim()
            val fechaStr = etFecha.text.toString().trim()
            val proveedorStr = tvProveedor.text.toString()

            if (medNombre.isEmpty() || cantidadStr.isEmpty() || loteStr.isEmpty() || fechaStr.isEmpty() || proveedorStr == "Seleccionar proveedor...") {
                Toast.makeText(this, "Por favor complete todos los campos obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val cantidad = cantidadStr.toInt()

            // EVALUAMOS SI EL MEDICAMENTO ES NUEVO O YA EXISTE
            val existeEnBD = listaMedicamentos.any { it.equals(medNombre, ignoreCase = true) }

            if (!existeEnBD) {
                if (tipoMovimientoSeleccionado == "Salida") {
                    Toast.makeText(this, "No puedes dar salida a un medicamento que no existe en el inventario", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }

                Toast.makeText(this, "Medicamento nuevo. Consultando API de la FDA...", Toast.LENGTH_SHORT).show()

                RetrofitClient.apiService.consultarMedicamentos(search = medNombre, limit = 1)
                    .enqueue(object : Callback<FdaResponse> {
                        override fun onResponse(call: Call<FdaResponse>, response: Response<FdaResponse>) {
                            var principioActivo = "No especificado"

                            if (response.isSuccessful) {
                                val resultados = response.body()?.results
                                if (!resultados.isNullOrEmpty()) {
                                    val generico = resultados[0].openfda?.genericName?.firstOrNull()
                                    if (generico != null) principioActivo = generico
                                }
                            }

                            // MODIFICADO: Ahora le enviamos el proveedorStr a la función auxiliar
                            guardarNuevoMedicamentoEIngreso(medNombre, principioActivo, cantidad, loteStr, fechaStr, proveedorStr)
                        }

                        override fun onFailure(call: Call<FdaResponse>, t: Throwable) {
                            Toast.makeText(this@EntradaSalida, "Sin conexión a API. Guardando manualmente...", Toast.LENGTH_SHORT).show()
                            // MODIFICADO: También pasamos el proveedorStr aquí
                            guardarNuevoMedicamentoEIngreso(medNombre, "No especificado", cantidad, loteStr, fechaStr, proveedorStr)
                        }
                    })

            } else {
                // EL MEDICAMENTO YA EXISTE: Le mandamos el proveedorStr como último parámetro a tu base de datos
                val resultado = dbHelper.registrarMovimiento(medNombre, tipoMovimientoSeleccionado, cantidad, loteStr, fechaStr, proveedorStr)
                if (resultado != -1L) {
                    Toast.makeText(this, "Movimiento guardado exitosamente", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Error al registrar movimiento", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // MODIFICADO: Agregamos el parámetro 'proveedor' a la función auxiliar
    private fun guardarNuevoMedicamentoEIngreso(nombre: String, principio: String, cantidad: Int, lote: String, fecha: String, proveedor: String) {
        // 1. Insertamos el medicamento con stock inicial 0 en la tabla Medicamentos
        dbHelper.insertarMedicamento(nombre, principio, 0, lote, fecha)

        // 2. Registramos la Entrada pasándole también el proveedor
        val resultado = dbHelper.registrarMovimiento(nombre, "Entrada", cantidad, lote, fecha, proveedor)

        if (resultado != -1L) {
            Toast.makeText(this, "¡Nuevo medicamento registrado y stock actualizado!", Toast.LENGTH_LONG).show()
            finish()
        } else {
            Toast.makeText(this, "Error al registrar en la base de datos", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cargarDatosDesdeBaseDeDatos() {
        listaMedicamentos.clear()
        listaProveedores.clear()

        val cursorMed = dbHelper.obtenerTodosLosMedicamentos()
        if (cursorMed.moveToFirst()) {
            do {
                listaMedicamentos.add(cursorMed.getString(cursorMed.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_NOMBRE)))
            } while (cursorMed.moveToNext())
        }
        cursorMed.close()

        val cursorProv = dbHelper.obtenerTodosLosProveedores()
        if (cursorProv.moveToFirst()) {
            do {
                listaProveedores.add(cursorProv.getString(cursorProv.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_PROV_NOMBRE)))
            } while (cursorProv.moveToNext())
        }
        cursorProv.close()
    }
}