package com.example.estacion_residuos.ui.benefit

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.estacion_residuos.R
import com.example.estacion_residuos.data.local.entities.Beneficio

class BeneficiosAdapter (
    private val items: List<Beneficio>,
    private val onClick: (Beneficio) -> Unit
) : RecyclerView.Adapter<BeneficiosAdapter.ViewHolder>(){

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val img: ImageView = view.findViewById(R.id.imgProductoBeneficio)
        val titulo: TextView = view.findViewById<TextView>(R.id.txtTituloBeneficio)
        val descripcion: TextView = view.findViewById<TextView>(R.id.txtDescripcionBeneficio)
        val puntosNeccesarios : TextView = view.findViewById<TextView>(R.id.txtPuntosNecesarioBeneficio)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_beneficio, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.titulo.text = item.titulo
        holder.descripcion.text = item.descripcion
        holder.puntosNeccesarios.text = item.puntosNecesarios.toString() + " ★"
        cargarImagen(holder, item)
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size

    private fun cargarImagen(holder: ViewHolder, item: Beneficio){
        if (item.imgUrl.isNullOrEmpty()){
            holder.img.setImageResource(R.drawable.arbol_beneficio_placeholder)
        } else {
            val srcImg: Any? =  verificarSrcImg(holder.itemView, item)
            Glide.with(holder.itemView.context)
                .load(srcImg)
                .error(R.drawable.arbol_beneficio_placeholder)
                .into(holder.img)
        }
    }

    private fun verificarSrcImg(view: View, item: Beneficio): Any?{
        if (item.imgUrl?.startsWith("drawable/") == true){ //Aunque no le pase null por la verificación anterior, por la definición de la entidad es necesario contemplar el caso
            val context = view.context
            val imgName = item.imgUrl.substringAfter("drawable/")
            val resId = context.resources.getIdentifier(imgName, "drawable", context.packageName)
            return if (resId != 0) resId else null
        } else
            return item.imgUrl
    }
}