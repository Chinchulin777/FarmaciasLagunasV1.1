package com.example.farmacialagunas

import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {


    private lateinit var dbHelper: FarmaciaDbHelper

    private lateinit var tvBadgeStockBajo: TextView
    private lateinit var tvBadgeVencimiento: TextView
    private lateinit var tvBadgeMovimientos: TextView
    private lateinit var tvSubInventario: TextView
    private lateinit var tvSubProveedores: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        dbHelper = FarmaciaDbHelper(this)

        //Vincular los componentes visuales con los nuevos IDs
        tvBadgeStockBajo = findViewById(R.id.tv_badge_stock_bajo)
        tvBadgeVencimiento = findViewById(R.id.tv_badge_vencimiento)
        tvBadgeMovimientos = findViewById(R.id.tv_badge_movimientos)
        tvSubInventario = findViewById(R.id.tv_sub_inventario)
        tvSubProveedores = findViewById(R.id.tv_sub_proveedores)

        // Configurar la navegación al hacer click en los paneles
        findViewById<CardView>(R.id.btn_inventario).setOnClickListener {
            startActivity(Intent(this, InventarioActivity::class.java))
        }

        findViewById<CardView>(R.id.btn_EntradaSalida).setOnClickListener {
            startActivity(Intent(this, EntradaSalida::class.java))
        }

        findViewById<CardView>(R.id.btn_Proveedores).setOnClickListener {
            startActivity(Intent(this, Proveedores::class.java))
        }

        findViewById<CardView>(R.id.btn_Alertas).setOnClickListener {
            startActivity(Intent(this, Alertas::class.java))
        }
    }



    override fun onResume() {
        super.onResume()
        actualizarContadoresDashboard()
    }

    private fun actualizarContadoresDashboard() {
        val db = dbHelper.readableDatabase

        //  REACTIVIDAD DE INVENTARIO
        var totalMedicamentos = 0
        val cursorInv = db.rawQuery("SELECT COUNT(*) FROM ${FarmaciaDbHelper.TABLA_MEDICAMENTOS}", null)
        if (cursorInv.moveToFirst()) totalMedicamentos = cursorInv.getInt(0)
        cursorInv.close()
        tvSubInventario.text = "$totalMedicamentos productos"

        // REACTIVIDAD DE PROVEEDORES (Total de proveedores)
        var totalProveedores = 0
        val cursorProv = db.rawQuery("SELECT COUNT(*) FROM ${FarmaciaDbHelper.TABLA_PROVEEDORES}", null)
        if (cursorProv.moveToFirst()) totalProveedores = cursorProv.getInt(0)
        cursorProv.close()
        tvSubProveedores.text = "$totalProveedores proveedores"

        // REACTIVIDAD DE STOCK BAJO (Medicamentos con 10 unidades o menos)
        var contadorStockBajo = 0
        val cursorStock = db.rawQuery(
            "SELECT COUNT(*) FROM ${FarmaciaDbHelper.TABLA_MEDICAMENTOS} WHERE ${FarmaciaDbHelper.KEY_MED_STOCK} <= 10",
            null
        )
        if (cursorStock.moveToFirst()) contadorStockBajo = cursorStock.getInt(0)
        cursorStock.close()
        tvBadgeStockBajo.text = "Stock Bajo\n($contadorStockBajo)"

        // REACTIVIDAD DE PRÓXIMOS A VENCER (Medicamentos que vencen en menos de 30 días)
        val contadorVencimientos = calcularMedicamentosProximosAVencer()
        tvBadgeVencimiento.text = "Próximos a\nVencer ($contadorVencimientos)"

        // REACTIVIDAD DE MOVIMIENTOS REGISTRADOS
        // (Calcula cuántas filas hay en la tabla histórica de movimientos si la tienes definida)
        var totalMovimientos = 0
        try {
            val cursorMov = db.rawQuery("SELECT COUNT(*) FROM movimientos", null)
            if (cursorMov.moveToFirst()) totalMovimientos = cursorMov.getInt(0)
            cursorMov.close()
        } catch (e: Exception) {
            // Si la tabla movimientos se llama distinto en tu FarmaciaDbHelper, cámbiala aquí
            totalMovimientos = 0
        }
        tvBadgeMovimientos.text = "Movimientos\nHoy ($totalMovimientos)"
    }

    private fun calcularMedicamentosProximosAVencer(): Int {
        var contador = 0
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT ${FarmaciaDbHelper.KEY_MED_VENCIMIENTO} FROM ${FarmaciaDbHelper.TABLA_MEDICAMENTOS}", null)

        if (cursor.moveToFirst()) {
            val formatoFecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val fechaActual = Date()

            // Definimos el rango límite de la alerta (30 días en el futuro)
            val cal = Calendar.getInstance()
            cal.time = fechaActual
            cal.add(Calendar.DAY_OF_YEAR, 30)
            val fechaLimite = cal.time

            do {
                val vencimientoStr = cursor.getString(0)
                try {
                    val fechaVencimiento = formatoFecha.parse(vencimientoStr)
                    if (fechaVencimiento != null) {
                        // Alerta si ya expiró O si expira en los próximos 30 días
                        if (fechaVencimiento.before(fechaLimite)) {
                            contador++
                        }
                    }
                } catch (e: Exception) {
                    // Ignora formatos mal guardados en la BD
                }
            } while (cursor.moveToNext())
        }
        cursor.close()
        return contador
    }
}