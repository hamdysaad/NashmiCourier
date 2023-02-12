package com.shgardi.intro.presentation

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.shgardi.intro.R

class DotIndicatorAdapter(
    private val count: Int,
    private val current: Int,
    private val context: Context
) : RecyclerView.Adapter<DotIndicatorAdapter.VH>() {

    inner class VH(ItemView: View) : RecyclerView.ViewHolder(ItemView) {
        val imageView: ImageView = itemView.findViewById(R.id.image_view)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.dot_indicator_item, parent, false)
        return VH(view)
    }

    override fun getItemCount(): Int {
        return count
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        when (position) {
            current -> holder.imageView.setImageDrawable(context.getDrawable(R.drawable.selected_dot))
            else -> holder.imageView.setImageDrawable(context.getDrawable(R.drawable.unselected_dot))
        }
    }
}