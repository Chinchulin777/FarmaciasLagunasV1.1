package com.example.farmacialagunas

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class ProveedorAdapter(private var listaProveedores: List<Proveedor>) :
    RecyclerView.Adapter<ProveedorAdapter.ProveedorViewHolder>() {

    // VARIABLES PARA CONTROLAR LA ELIMINACIÓN EN LOTE (Conectadas con Proveedores.kt)
    var modoSeleccion: Boolean = false
    val idsSeleccionados = HashSet<Int>()

    class ProveedorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tv_nombre_prov)
        val tvTipo: TextView = itemView.findViewById(R.id.tv_tipo_prov)
        val tvEstado: TextView = itemView.findViewById(R.id.tv_estado_prov)
        val tvTelefono: TextView = itemView.findViewById(R.id.tv_telefono_prov)
        val tvCorreo: TextView = itemView.findViewById(R.id.tv_correo_prov)
        val tvUbicacion: TextView = itemView.findViewById(R.id.tv_ubicacion_prov)
        val btnLlamar: Button = itemView.findViewById(R.id.btn_llamar_prov)

        // Contenedores del icono para cambiar colores dinámicamente
        val layoutIconoBg: LinearLayout = itemView.findViewById(R.id.layout_icono_bg)
        val ivIconoProv: ImageView = itemView.findViewById(R.id.iv_icono_prov)

        // Cuadro de verificación para la selección
        val cbSeleccionar: CheckBox = itemView.findViewById(R.id.cb_seleccionar_prov)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProveedorViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_proveedor, parent, false)
        return ProveedorViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ProveedorViewHolder, position: Int) {
        val proveedor = listaProveedores[position]

        // Asignamos los textos básicos
        holder.tvNombre.text = proveedor.nombre
        holder.tvTipo.text = proveedor.tipo
        holder.tvTelefono.text = "📞 ${proveedor.telefono}"
        holder.tvCorreo.text = "✉ ${proveedor.correo}"
        holder.tvUbicacion.text = "📍 ${proveedor.ubicacion}"
        holder.tvEstado.text = proveedor.estado

        // LÓGICA DE COLORES DE TU DISEÑO (Activo vs Pendiente)
        if (proveedor.estado.equals("Activo", ignoreCase = true)) {
            // Estilo Verde para Activos
            holder.tvEstado.setTextColor(Color.parseColor("#10B981"))
            holder.tvEstado.setBackgroundColor(Color.parseColor("#ECFDF5"))
            holder.layoutIconoBg.setBackgroundColor(Color.parseColor("#DCFCE7"))
            holder.ivIconoProv.setImageResource(android.R.drawable.ic_menu_myplaces)
            holder.ivIconoProv.setColorFilter(Color.parseColor("#10B981"))
            holder.btnLlamar.setBackgroundColor(Color.parseColor("#10B981"))
        } else {
            // Estilo Azul/Amarillo para Pendientes u otros
            holder.tvEstado.setTextColor(Color.parseColor("#D97706")) // Texto Naranja/Amarillo
            holder.tvEstado.setBackgroundColor(Color.parseColor("#FEF3C7")) // Fondo suave
            holder.layoutIconoBg.setBackgroundColor(Color.parseColor("#DBEAFE")) // Icono fondo azul
            holder.ivIconoProv.setImageResource(android.R.drawable.ic_menu_agenda)
            holder.ivIconoProv.setColorFilter(Color.parseColor("#2563EB")) // Icono azul
            holder.btnLlamar.setBackgroundColor(Color.parseColor("#2563EB")) // Botón azul
        }

        // LÓGICA DE SELECCIÓN EN GRUPO (CHECKBOX)
        if (modoSeleccion) {
            holder.cbSeleccionar.visibility = View.VISIBLE

            // Apagamos el listener temporalmente para evitar fallos visuales al reciclar la vista
            holder.cbSeleccionar.setOnCheckedChangeListener(null)
            holder.cbSeleccionar.isChecked = idsSeleccionados.contains(proveedor.id)

            // Guardamos o sacamos el ID del proveedor según marque el usuario
            holder.cbSeleccionar.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    idsSeleccionados.add(proveedor.id)
                } else {
                    idsSeleccionados.remove(proveedor.id)
                }
            }

            // Atajo: Hacer clic en la tarjeta también marca/desmarca el CheckBox automáticamente
            holder.itemView.setOnClickListener {
                holder.cbSeleccionar.isChecked = !holder.cbSeleccionar.isChecked
            }
        } else {
            // Si el modo selección está apagado, volvemos todo a la normalidad
            holder.cbSeleccionar.visibility = View.GONE
            holder.itemView.setOnClickListener(null)
        }

        // FUNCIONALIDAD DEL BOTÓN LLAMAR (Se mantiene intacta)
        holder.btnLlamar.setOnClickListener {
            val contexto = holder.itemView.context
            if (proveedor.telefono.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:${proveedor.telefono}")
                }
                contexto.startActivity(intent)
            } else {
                Toast.makeText(contexto, "Este proveedor no tiene teléfono", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = listaProveedores.size

    // Método para actualizar la lista cuando agreguemos uno nuevo o eliminemos en grupo
    fun actualizarLista(nuevaLista: List<Proveedor>) {
        this.listaProveedores = nuevaLista
        notifyDataSetChanged()
    }
}