package com.example.farmacialagunas

import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity2 : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Carga el hermoso diseño de Farmacia Lagunas que tienes en activity_main
        setContentView(R.layout.activity_login2)

        // 1. Vincular los componentes del diseño XML
        val tilUsuario = findViewById<TextInputLayout>(R.id.tilUsuario)
        val tilPassword = findViewById<TextInputLayout>(R.id.tilPassword)
        val etUsuario = findViewById<TextInputEditText>(R.id.etUsuario)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnIngresar = findViewById<Button>(R.id.btnIngresar)

        // 2. Configurar la acción del botón de inicio de sesión
        btnIngresar.setOnClickListener {
            val usuarioInput = etUsuario.text.toString().trim()
            val passwordInput = etPassword.text.toString().trim()

            // Limpiar errores visuales previos
            tilUsuario.error = null
            tilPassword.error = null

            // --- VALIDACIONES DE CAMPOS VACÍOS ---
            if (usuarioInput.isEmpty()) {
                tilUsuario.error = "Este campo es obligatorio"
                return@setOnClickListener
            }

            if (passwordInput.isEmpty()) {
                tilPassword.error = "Este campo es obligatorio"
                return@setOnClickListener
            }

            // --- VALIDACIÓN DE CREDENCIALES ---
            val usuarioPrueba = "sofia.amaya"
            val passwordPrueba = "admin123"

            if (usuarioInput == usuarioPrueba && passwordInput == passwordPrueba) {
                Toast.makeText(this, "¡Bienvenido al sistema!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_LONG).show()
            }
        }
    }

    // --- FUNCIÓN PARA OCULTAR TECLADO Y QUITAR FOCO AL TOCAR FUERA ---
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val v: View? = currentFocus
            if (v is TextInputEditText) {
                val outRect = Rect()
                v.getGlobalVisibleRect(outRect)

                // Si el toque NO fue dentro del TextInputEditText
                if (!outRect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                    v.clearFocus() // Quita el cursor/foco del campo
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(v.windowToken, 0) // Esconde el teclado
                }
            }
        }
        return super.dispatchTouchEvent(event)
    }
}