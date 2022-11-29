package com.mnasat.nashmi.courier.presentation.addbankaccount

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BanksList
import com.mnasat.nashmi.courier.databinding.BanksListItemBinding
import com.mnasat.nashmi.courier.presentation.utiles.BanksCustomFilter

class BanksListAdapter(
    var banksList: List<BanksList>,
    var myListener: OnBankListAdapterItemClick
) : RecyclerView.Adapter<BanksListAdapter.ViewHolder>(), Filterable {

    var filterList: List<BanksList> = ArrayList()
    var filter: BanksCustomFilter? = null

    init {
        filterList = banksList
    }

    override fun getFilter(): Filter {
        if (filter == null) {
            filter = BanksCustomFilter(filterList as ArrayList<BanksList>, this)
        }

        return filter!!
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            BanksListItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return banksList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvBankName.text = banksList[position].name
        holder.itemView.setOnClickListener {
            myListener.onBankListItemClick(banksList[position].name, banksList[position].id)
        }
    }

    interface OnBankListAdapterItemClick {
        fun onBankListItemClick(bankName: String?, bankId: String?)
    }

    inner class ViewHolder(binding: BanksListItemBinding) : RecyclerView.ViewHolder(binding.root) {
        val tvBankName: TextView = binding.tvBankName
    }


}
                                