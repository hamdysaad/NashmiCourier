package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model.Response
import kotlinx.android.synthetic.main.item_final_regions.view.*

class FinalAreasAdapter(

) : RecyclerView.Adapter<FinalAreasAdapter.RegionsViewHolder>() {
    var mCallback: ((Response?) -> Unit)? = null
    var mItems =  listOf<Response>()
    fun setItems(items: List<Response>){
        mItems = items
        notifyDataSetChanged()
    }

    fun setCallback(callback: ((Response?) -> Unit)? = null){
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