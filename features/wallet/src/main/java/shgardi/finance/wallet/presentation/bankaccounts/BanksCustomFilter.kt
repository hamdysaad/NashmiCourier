package shgardi.finance.wallet.presentation.bankaccounts

import android.widget.Filter
import shgardi.finance.wallet.domain.models.ActiveBankItem

//This is the class that will search our data.
class BanksCustomFilter(internal var filterList: ArrayList<ActiveBankItem>, internal var adapter: BanksListAdapter) : Filter() {

    //FILTERING OCURS
    override fun performFiltering(constraint: CharSequence?): Filter.FilterResults {
        var constraint = constraint
        val results = Filter.FilterResults()

        //CHECK CONSTRAINT VALIDITY
        if (constraint != null && constraint.isNotEmpty()) {
            //CHANGE TO UPPER
            constraint = constraint.toString().toUpperCase()
            //STORE OUR FILTERED PLAYERS
            val filteredCountries = ArrayList<ActiveBankItem>()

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

        adapter.activeBankItem = filterResults.values as ArrayList<ActiveBankItem>
        //REFRESH
        adapter.notifyDataSetChanged()
    }
}
