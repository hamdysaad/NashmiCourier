package shgardi.finance.wallet.presentation.bankaccounts

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import shgardi.finance.wallet.databinding.BanksListItemBinding
import shgardi.finance.wallet.domain.models.ActiveBankItem

class BanksListAdapter(
    var activeBankItem: List<ActiveBankItem>,
    var myListener: OnBankListAdapterItemClick
) : RecyclerView.Adapter<BanksListAdapter.ViewHolder>(), Filterable {

    var filterList: List<ActiveBankItem> = ArrayList()
    var filter: BanksCustomFilter? = null

    init {
        filterList = activeBankItem
    }

    override fun getFilter(): Filter {
        if (filter == null) {
            filter = BanksCustomFilter(filterList as ArrayList<ActiveBankItem>, this)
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
        return activeBankItem.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.tvBankName.text = activeBankItem[position].name
        holder.itemView.setOnClickListener {
            myListener.onBankListItemClick(activeBankItem[position].name, activeBankItem[position].id)
        }
    }

    interface OnBankListAdapterItemClick {
        fun onBankListItemClick(bankName: String?, bankId: String?)
    }

    inner class ViewHolder(binding: BanksListItemBinding) : RecyclerView.ViewHolder(binding.root) {
        val tvBankName: TextView = binding.tvBankName
    }


}
                                