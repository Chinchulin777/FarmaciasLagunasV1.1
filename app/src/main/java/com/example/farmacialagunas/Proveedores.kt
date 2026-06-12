package com.example.farmacialagunas

import android.database.Cursor
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class Proveedores : AppCompatActivity() {

    private lateinit var dbHelper: FarmaciaDbHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ProveedorAdapter
    private lateinit var btnSeleccionar: Button
    private var enModoSeleccion = false

    // Guardamos la lista global aquí para poder filtrarla sin saturar la Base de Datos
    private var listaCompletaProveedores: List<Proveedor> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_proveedores)

        dbHelper = FarmaciaDbHelper(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Configurar el RecyclerView para la lista de proveedores
        recyclerView = findViewById(R.id.rv_proveedores)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 2. Cargar los datos desde SQLite e inicializar el adaptador
        listaCompletaProveedores = obtenerListaProveedoresDesdeBD()
        adapter = ProveedorAdapter(listaCompletaProveedores)
        recyclerView.adapter = adapter

        // 3. CONFIGURAR EL BUSCADOR EN TIEMPO REAL
        val etBuscarProveedor = findViewById<EditText>(R.id.et_buscar_proveedor)
        etBuscarProveedor.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Cada vez que el usuario escribe o borra una letra, filtramos
                filtrarLista(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // 4. Configurar el botón "+ Nuevo"
        val btnNuevoProveedor = findViewById<Button>(R.id.btn_nuevo_proveedor)
        btnNuevoProveedor.setOnClickListener {
            mostrarDialogoFormulario()
        }

        // 5. CONFIGURAR EL BOTÓN SELECCIONAR / ELIMINAR EN LOTE
        btnSeleccionar = findViewById(R.id.btn_seleccionar_proveedor)
        btnSeleccionar.setOnClickListener {
            if (!enModoSeleccion) {
                // Entrar al modo de selección
                enModoSeleccion = true
                btnSeleccionar.text = "Eliminar"
                btnSeleccionar.setBackgroundColor(android.graphics.Color.parseColor("#EF4444")) // Rojo clínico/alerta
                btnSeleccionar.setTextColor(android.graphics.Color.WHITE)

                adapter.modoSeleccion = true
                adapter.idsSeleccionados.clear()
                adapter.notifyDataSetChanged()
            } else {
                // Ejecutar la acción de eliminación si hay elementos marcados
                val seleccionados = adapter.idsSeleccionados
                if (seleccionados.isNotEmpty()) {

                    // PASO COHESIVO: Aplicamos el tema DialogoClinico aquí
                    val builder = AlertDialog.Builder(this, R.style.DialogoClinico)
                        .setTitle("¿Eliminar proveedores?")
                        .setMessage("Se eliminarán permanentemente los ${seleccionados.size} proveedores seleccionados.")
                        .setPositiveButton("Eliminar") { _, _ ->
                            for (id in seleccionados) {
                                dbHelper.eliminarProveedor(id)
                            }
                            Toast.makeText(this, "Proveedores eliminados", Toast.LENGTH_SHORT).show()
                            salirModoSeleccion()
                        }
                        .setNegativeButton("Cancelar", null)

                    val dialog = builder.create()
                    dialog.show()

                    // Cambiamos el color de los botones de texto para coincidir con tu diseño limpio
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(android.graphics.Color.parseColor("#EF4444")) // Rojo Alerta
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(android.graphics.Color.parseColor("#6B7280")) // Gris Neutro
                } else {
                    // Si presionó el botón pero no marcó ninguno, simplemente sale del modo
                    salirModoSeleccion()
                }
            }
        }
    }

    // Cambia el estado de la pantalla volviendo los controles a su aspecto original
    private fun salirModoSeleccion() {
        enModoSeleccion = false
        btnSeleccionar.text = "Seleccionar"
        btnSeleccionar.setBackgroundColor(android.graphics.Color.parseColor("#F3F4F6")) // Gris minimalista
        btnSeleccionar.setTextColor(android.graphics.Color.parseColor("#374151"))

        adapter.modoSeleccion = false
        adapter.idsSeleccionados.clear()

        // Refrescamos la lista de la pantalla leyendo directamente los datos actualizados de SQLite
        listaCompletaProveedores = obtenerListaProveedoresDesdeBD()
        adapter.actualizarLista(listaCompletaProveedores)
    }

    // Función encargada de filtrar por Nombre, Tipo o Ubicación
    private fun filtrarLista(texto: String) {
        if (texto.isEmpty()) {
            // Si el buscador está vacío, mostramos todos los registros
            adapter.actualizarLista(listaCompletaProveedores)
        } else {
            // Filtramos la lista buscando coincidencias
            val listaFiltrada = listaCompletaProveedores.filter { proveedor ->
                proveedor.nombre.contains(texto, ignoreCase = true) ||
                        proveedor.tipo.contains(texto, ignoreCase = true) ||
                        proveedor.ubicacion.contains(texto, ignoreCase = true)
            }
            adapter.actualizarLista(listaFiltrada)
        }
    }

    // Lee la BD y devuelve la lista de proveedores
    private fun obtenerListaProveedoresDesdeBD(): List<Proveedor> {
        val lista = mutableListOf<Proveedor>()
        val cursor: Cursor = dbHelper.obtenerTodosLosProveedores()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_PROV_ID))
                val nombre = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_PROV_NOMBRE))
                val tipo = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_PROV_TIPO))
                val telefono = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_PROV_TELEFONO))
                val correo = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_PROV_CORREO))
                val ubicacion = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_PROV_UBICACION))
                val estado = cursor.getString(cursor.getColumnIndexOrThrow(FarmaciaDbHelper.KEY_PROV_ESTADO))

                lista.add(Proveedor(id, nombre, tipo, telefono, correo, ubicacion, estado))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    private fun mostrarDialogoFormulario() {
        // Vinculamos también el estilo personalizado para homogeneizar el comportamiento de la ventana
        val builder = AlertDialog.Builder(this, R.style.DialogoClinico)
        val vistaFormulario = LayoutInflater.from(this).inflate(R.layout.dialog_nuevo_proveedor, null)
        builder.setView(vistaFormulario)

        // Creamos la instancia del diálogo antes para poder cerrarlo manualmente
        val dialog = builder.create()

        // Mantenemos tu configuración para que respete las esquinas redondeadas de tu diseño XML
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Enlazamos los campos de texto
        val etNombre = vistaFormulario.findViewById<EditText>(R.id.et_nombre_prov)
        val etTipo = vistaFormulario.findViewById<EditText>(R.id.et_tipo_prov)
        val etTelefono = vistaFormulario.findViewById<EditText>(R.id.et_telefono_prov)
        val etCorreo = vistaFormulario.findViewById<EditText>(R.id.et_correo_prov)
        val etUbicacion = vistaFormulario.findViewById<EditText>(R.id.et_ubicacion_prov)
        val etEstado = vistaFormulario.findViewById<EditText>(R.id.et_estado_prov)

        // Enlazamos los nuevos botones personalizados de la interfaz
        val btnGuardar = vistaFormulario.findViewById<Button>(R.id.btn_guardar_dialog)
        val btnCancelar = vistaFormulario.findViewById<Button>(R.id.btn_cancelar_dialog)

        // Acción del botón Guardar
        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val tipo = etTipo.text.toString().trim()
            val telefono = etTelefono.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val ubicacion = etUbicacion.text.toString().trim()
            val estado = etEstado.text.toString().trim()

            if (nombre.isNotEmpty()) {
                val resultado = dbHelper.insertarProveedor(nombre, tipo, telefono, correo, ubicacion, estado)

                if (resultado != -1L) {
                    Toast.makeText(this, "Proveedor guardado con éxito", Toast.LENGTH_SHORT).show()

                    // Recargamos el RecyclerView al instante
                    val listaActualizada = obtenerListaProveedoresDesdeBD()
                    adapter.actualizarLista(listaActualizada)

                    dialog.dismiss() // Cerramos la ventana
                } else {
                    Toast.makeText(this, "Error al guardar en la base de datos", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show()
            }
        }

        // Acción del botón Cancelar
        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        // Mostramos la ventana flotante estilizada
        dialog.show()
    }
}