package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.City
import kotlinx.android.synthetic.main.item_final_regions.view.*

class FinalCitiesAdapter() :
    RecyclerView.Adapter<FinalCitiesAdapter.AreasViewHolder>() {
    var mCities = listOf<City>()
    var mCallback: ((City) -> Unit)? = null

    fun setCities(cities: List<City>) {
        this.mCities = cities
        notifyDataSetChanged()
    }

    fun setCallback(mCallback: ((City) -> Unit)? = null) {
        this.mCallback = mCallback
    }

    inner class AreasViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AreasViewHolder {
        return AreasViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_final_regions, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return mCities.size
    }

    override fun onBindViewHolder(holder: AreasViewHolder, position: Int) {
        val item = mCities[position]
        holder.itemView.tvRegionName.text = item.name
        holder.itemView.setOnClickListener {
            mCallback?.invoke(item)
        }
    }

}