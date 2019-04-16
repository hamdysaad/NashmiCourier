package com.mnasat.nashmi.courier.utilis.region_custom_filter

import android.widget.Filter

import com.mnasat.nashmi.courier.adapters.RegionsListAdapter
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.regions.RegionResponse

import java.util.ArrayList

/**
 * Created by Shehab on 12/03/2018.
 */

//This is the class that will search our data.
class RegionsCustomFilter(internal var filterList: ArrayList<RegionResponse>, internal var adapter: RegionsListAdapter) : Filter() {

    //FILTERING OCURS
    override fun performFiltering(constraint: CharSequence?): Filter.FilterResults {
        var constraint = constraint
        val results = Filter.FilterResults()

        //CHECK CONSTRAINT VALIDITY
        if (constraint != null && constraint.length > 0) {
            //CHANGE TO UPPER
            constraint = constraint.toString().toUpperCase()
            //STORE OUR FILTERED PLAYERS
            val filteredCountries = ArrayList<RegionResponse>()

            for (i in filterList.indices) {
                //CHECK
                if (filterList[i].name.toUpperCase().contains(constraint)) {
                    //ADD PLAYER TO FILTERED PLAYERS
                    filteredCountries.add(filterList[i])
                }
            }

            results.count = filteredCountries.size
            results.values = filteredCountries
        } else {
            results.count = filterList.size
            results.values = filterList

        }


        return results
    }

    override fun publishResults(charSequence: CharSequence, filterResults: Filter.FilterResults) {

        adapter.regionList = filterResults.values as ArrayList<RegionResponse>
        //REFRESH
        adapter.notifyDataSetChanged()
    }
}
