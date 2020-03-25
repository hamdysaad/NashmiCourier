package com.mnasat.nashmi.courier.adapters

import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.regions.RegionResponse
import com.mnasat.nashmi.courier.utilis.region_custom_filter.RegionsCustomFilter
import kotlinx.android.synthetic.main.regions_list_item.view.*
import java.lang.Exception
import java.util.ArrayList


//type = 1 -->Regions
//type = 2 -->Cities
class RegionsListAdapter(
        var regionList: List<RegionResponse>,
        var type: Int, var myListener: RegionItemListener?
) : androidx.recyclerview.widget.RecyclerView.Adapter<RegionsListAdapter.ViewHolder>(), Filterable {

    var filterList: List<RegionResponse> = ArrayList()
    var filter: RegionsCustomFilter? = null

    init {
        filterList = regionList
    }

    override fun getFilter(): Filter {
        if (filter == null) {
            filter = RegionsCustomFilter(filterList as ArrayList<RegionResponse>, this)
        }

        return filter!!
    }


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
        fun onRegionItemClick(position: Int, regionObject: RegionResponse, type: Int)
        fun onCitiesItemClick(position: Int, regionObject: RegionResponse, type: Int)
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView), View.OnClickListener {

        init {
            itemView.setOnClickListener(this)
        }

        val regionName: TextView = itemView.regionName

        override fun onClick(v: View) {
            try {
                if (myListener != null) {
                    if (type == 1)
                        myListener!!.onRegionItemClick(adapterPosition, regionList[adapterPosition], type)
                    else //adapterPosition will be city position in list
                        myListener!!.onCitiesItemClick(adapterPosition, regionList[adapterPosition], type)
                }
            } catch (e: Exception) {
            }

        }
    }


}
                                