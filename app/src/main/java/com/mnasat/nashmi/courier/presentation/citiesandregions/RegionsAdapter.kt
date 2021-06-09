package com.mnasat.nashmi.courier.presentation.citiesandregions

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.CitiesList
import kotlinx.android.synthetic.main.item_final_regions.view.*

class RegionsAdapter : RecyclerView.Adapter<RegionsAdapter.RegionsViewHolder>() {
    var mCallback: ((CitiesList?) -> Unit)? = null
    var mItems = listOf<CitiesList>()
    fun setItems(items: List<CitiesList>) {
        mItems = items
        notifyDataSetChanged()
    }

    fun setCallback(callback: ((CitiesList?) -> Unit)? = null) {
        this.mCallback = callback
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RegionsViewHolder {
        return RegionsViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_final_regions, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return mItems?.size ?: 0
    }

    override fun onBindViewHolder(holder: RegionsViewHolder, position: Int) {
        val item = mItems?.get(position)
        holder.itemView.tvRegionName.text = item?.name
        holder.itemView.setOnClickListener {
            mCallback?.invoke(item)
        }
    }

    inner class RegionsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
}