package com.mnasat.nashmi.courier.utilis

import android.widget.Filter
import com.mnasat.nashmi.courier.adapters.BanksListAdapter

import com.mnasat.nashmi.courier.adapters.RegionsListAdapter
import com.mnasat.nashmi.courier.model.banks_list.Response
import com.mnasat.nashmi.courier.model.regions.RegionResponse

import java.util.ArrayList

/**
 * Created by Shehab on 12/03/2018.
 */

//This is the class that will search our data.
class BanksCustomFilter(internal var filterList: ArrayList<Response>, internal var adapter: BanksListAdapter) : Filter() {

    //FILTERING OCURS
    override fun performFiltering(constraint: CharSequence?): Filter.FilterResults {
        var constraint = constraint
        val results = Filter.FilterResults()

        //CHECK CONSTRAINT VALIDITY
        if (constraint != null && constraint.length > 0) {
            //CHANGE TO UPPER
            constraint = constraint.toString().toUpperCase()
            //STORE OUR FILTERED PLAYERS
            val filteredCountries = ArrayList<Response>()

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

        adapter.banksList = filterResults.values as ArrayList<Response>
        //REFRESH
        adapter.notifyDataSetChanged()
    }
}
