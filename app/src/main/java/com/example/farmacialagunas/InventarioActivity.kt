package com.example.farmacialagunas

import android.content.Intent // 1. IMPORTAMOS EL INTENT PARA NAVEGAR
import android.database.Cursor
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class InventarioActivity : AppCompatActivity() {

    private lateinit var dbHelper: FarmaciaDbHelper
    private lateinit var adapter: MedicamentoAdapter
    private lateinit var rvInventario: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventario)

        dbHelper = FarmaciaDbHelper(this)

        inyectarDatosDemostracion()

        rvInventario = findViewById(R.id.rv_inventario)
        rvInventario.layoutManager = LinearLayoutManager(this)

        // 2. MODIFICAMOS LA INICIALIZACIÓN DEL ADAPTADOR AGREGANDO LAS LLAVES { } PARA MANEJAR EL CLICK
        adapter = MedicamentoAdapter(emptyList()) { medicamentoSeleccionado ->
            // 3. AQUÍ SE COCE LA MAGIA CUANDO SE TOCA UNA TARJETA:
            // Creamos el viaje hacia la pantalla de detalle (que crearemos en el siguiente paso)
            val intent = Intent(this, DetalleMedicamentoActivity::class.java)

            // Metemos el ID del medicamento en los extras del viaje para recuperarlo en la otra pantalla
            intent.putExtra("MEDICAMENTO_ID", medicamentoSeleccionado.id)

            // ¡Iniciamos el viaje!
            startActivity(intent)
        }

        rvInventario.adapter = adapter

        consultarYMostrarMedicamentos("")

        val etBuscarInventario = findViewById<EditText>(R.id.et_buscar_inventario)
        etBuscarInventario.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val textoBusqueda = s.toString().trim()
                consultarYMostrarMedicamentos(textoBusqueda)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun consultarYMostrarMedicamentos(query: String) {
        val listaDeBD = mutableListOf<Medicamento>()

        val cursor: Cursor = if (query.isEmpty()) {
            dbHelper.obtenerTodosLosMedicamentos()
        } else {
            dbHelper.buscarMedicamentos(query)
        }

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_ID))
                val nombre = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_NOMBRE))
                val principio = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_PRINCIPIO))
                val stock = cursor.getInt(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_STOCK))
                val lote = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_LOTE))
                val vencimiento = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_MED_VENCIMIENTO))

                listaDeBD.add(Medicamento(id, nombre, principio, stock, lote, vencimiento))
            } while (cursor.moveToNext())
        }
        cursor.close()

        adapter.actualizarLista(listaDeBD)
    }

    private fun inyectarDatosDemostracion() {
        val cursor = dbHelper.obtenerTodosLosMedicamentos()
        if (cursor.count == 0) {
            dbHelper.insertarMedicamento("Amlodipino Teva 5mg", "Amlodipino", 25, "LOTE123", "12/08/2026")
            dbHelper.insertarMedicamento("Paracetamol Genfar 500mg", "Paracetamol", 150, "LOTE998", "30/11/2027")
            dbHelper.insertarMedicamento("Ibuprofeno Mk 400mg", "Ibuprofeno", 80, "LOTE404", "15/01/2026")
        }
        cursor.close()
    }
}