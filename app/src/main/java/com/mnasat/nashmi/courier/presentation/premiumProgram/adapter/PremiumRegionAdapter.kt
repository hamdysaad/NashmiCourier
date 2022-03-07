package com.mnasat.nashmi.courier.presentation.premiumProgram.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.BaseRegion
import kotlinx.android.synthetic.main.item_final_regions.view.*


class PremiumRegionAdapter(
    var items: List<BaseRegion> = listOf(),
    var mCallback: ((BaseRegion) -> Unit)? = null
) :
    RecyclerView.Adapter<PremiumRegionAdapter.ViewHolder>() {


    fun setCallback(mCallback: ((BaseRegion) -> Unit)? = null) {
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
        holder.itemView.tvRegionName.text = item.name?.getLocalizedName()
        holder.itemView.setOnClickListener {
            mCallback?.invoke(item)
        }
    }

}