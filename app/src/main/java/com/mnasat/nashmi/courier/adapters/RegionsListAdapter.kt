package com.mnasat.nashmi.courier.adapters

import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.regions.RegionResponse
import kotlinx.android.synthetic.main.regions_list_item.view.*


class RegionsListAdapter(private var regionList: List<RegionResponse>, var myListener: RegionItemListener?) : RecyclerView.Adapter<RegionsListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(parent.context)
                .inflate(R.layout.regions_list_item, parent, false))
    }

    override fun getItemCount(): Int {
        return regionList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.regionName.text = regionList[position].name
    }

    interface RegionItemListener {
        fun onRegionItemClick(position: Int, regionObject :RegionResponse)
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView), View.OnClickListener {

        init {
            itemView.setOnClickListener(this)
        }

        val regionName : TextView = itemView.regionName

        override fun onClick(v: View) {
            if (myListener != null) {
                  myListener!!.onRegionItemClick(adapterPosition,regionList[adapterPosition])
            }
        }
    }


}
                                