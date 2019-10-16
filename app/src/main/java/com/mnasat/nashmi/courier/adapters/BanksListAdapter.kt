package com.mnasat.nashmi.courier.adapters

import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.banks_list.Response
import com.mnasat.nashmi.courier.model.regions.RegionResponse
import com.mnasat.nashmi.courier.utilis.BanksCustomFilter
import com.mnasat.nashmi.courier.utilis.region_custom_filter.RegionsCustomFilter
import kotlinx.android.synthetic.main.banks_list_item.view.*
import kotlinx.android.synthetic.main.regions_list_item.view.*
import java.util.ArrayList

class BanksListAdapter(
        var banksList: List<Response>,
        var myListener: OnBankListAdapterItemClick
) : RecyclerView.Adapter<BanksListAdapter.ViewHolder>() , Filterable {

    var filterList: List<Response> = ArrayList()
    var filter: BanksCustomFilter? = null

    init {
        filterList = banksList
    }

    override fun getFilter(): Filter {
        if (filter == null) {
            filter = BanksCustomFilter(filterList as ArrayList<Response>, this)
        }

        return filter!!
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(parent.context)
                .inflate(R.layout.banks_list_item, parent, false))
    }

    override fun getItemCount(): Int {
        return banksList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvBankName.text = banksList[position].name
        holder.itemView.setOnClickListener {
            myListener.onBankListItemClick(banksList[position].name , banksList[position].id)
        }
    }

    interface OnBankListAdapterItemClick {
        fun onBankListItemClick(bankName: String, bankId: String)
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val tvBankName: TextView = itemView.tvBankName

    }


}
                                