package com.mnasat.nashmi.courier.presentation.utiles

import android.widget.Filter
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BanksList
import com.mnasat.nashmi.courier.presentation.addbankaccount.BanksListAdapter
import java.util.*

/**
 * Created by Shehab on 12/03/2018.
 */

//This is the class that will search our data.
class BanksCustomFilter(internal var filterList: ArrayList<BanksList>, internal var adapter: BanksListAdapter) : Filter() {

    //FILTERING OCURS
    override fun performFiltering(constraint: CharSequence?): Filter.FilterResults {
        var constraint = constraint
        val results = Filter.FilterResults()

        //CHECK CONSTRAINT VALIDITY
        if (constraint != null && constraint.isNotEmpty()) {
            //CHANGE TO UPPER
            constraint = constraint.toString().toUpperCase()
            //STORE OUR FILTERED PLAYERS
            val filteredCountries = ArrayList<BanksList>()

            for (i in filterList.indices) {
                //CHECK
                if (filterList[i].name?.toUpperCase()?.contains(constraint) == true) {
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

        adapter.banksList = filterResults.values as ArrayList<BanksList>
        //REFRESH
        adapter.notifyDataSetChanged()
    }
}
