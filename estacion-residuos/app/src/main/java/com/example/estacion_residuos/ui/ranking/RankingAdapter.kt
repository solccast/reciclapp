package com.example.estacion_residuos.ui.ranking

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.estacion_residuos.R
import com.example.estacion_residuos.data.remote.model.ranking.UserRanking
import org.w3c.dom.Text

class RankingAdapter: RecyclerView.Adapter<RankingAdapter.ViewHolder>() {

    private var items = listOf<UserRanking>()

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val tvPosition = view.findViewById<TextView>(R.id.tvPosition)
        val tvUsername = view.findViewById<TextView>(R.id.tvUsername)
        val tvPoints = view.findViewById<TextView>(R.id.tvPoints)
    }

    fun submitList(newList: List<UserRanking>){
        items = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ranking, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvPoints.text = item.total_puntos.toString() + " ★"
        holder.tvUsername.text = item.username
        holder.tvPosition.text = (position + 1).toString()
    }

    override fun getItemCount(): Int {
        return items.size
    }

}