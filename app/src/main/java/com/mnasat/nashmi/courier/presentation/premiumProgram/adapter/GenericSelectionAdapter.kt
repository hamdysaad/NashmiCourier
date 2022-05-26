package com.mnasat.nashmi.courier.presentation.premiumProgram.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.to12Hour
import kotlinx.android.synthetic.main.item_final_regions.view.*


open class GenericSelectionAdapter(
    var items: List<ItemSelection> = listOf(),
    var mCallback: ((ItemSelection) -> Unit)? = null
) :
    RecyclerView.Adapter<GenericSelectionAdapter.ViewHolder>() {


    fun setCallback(mCallback: ((ItemSelection) -> Unit)? = null) {
        this.mCallback = mCallback
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_final_regions, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.itemView.findViewById<TextView>(R.id.tvRegionName).text = getItemName(item)
        holder.itemView.setOnClickListener {
            mCallback?.invoke(item)
        }
    }

    open fun getItemName(item: ItemSelection) = item.name


}