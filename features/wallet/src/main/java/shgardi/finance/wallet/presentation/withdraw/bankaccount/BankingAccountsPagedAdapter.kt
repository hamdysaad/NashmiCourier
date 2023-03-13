package shgardi.finance.wallet.presentation.withdraw.bankaccount

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import shgardi.finance.wallet.R

class BankingAccountsPagedAdapter(val bankAccountsListeners: BankingAccountListeners) :
    PagingDataAdapter<MainBankAccountUiState, BankingAccountsPagedAdapter.VoucherViewHolder>(
        ITEM_COMPARATOR
    ) {
    var lastPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VoucherViewHolder {
        return VoucherViewHolder(DataBindingUtil.inflate(LayoutInflater.from(parent.context)  , viewType , parent , false))
    }

    override fun getItemViewType(position: Int): Int {
        return getItem(position)?.getLayoutRes() ?: R.layout.empty_bank_accounts
    }

    override fun onBindViewHolder(holder: VoucherViewHolder, position: Int) {
        holder.bindItem(getItem(position), position)
    }

    companion object {
        private val ITEM_COMPARATOR = object : DiffUtil.ItemCallback<MainBankAccountUiState>() {
            override fun areItemsTheSame(
                oldItem: MainBankAccountUiState,
                newItem: MainBankAccountUiState
            ): Boolean =
                oldItem.getId() == newItem.getId()

            override fun areContentsTheSame(
                oldItem: MainBankAccountUiState,
                newItem: MainBankAccountUiState
            ): Boolean =
                oldItem.toString() == newItem.toString()
        }
    }


    inner class VoucherViewHolder(val binding : ViewDataBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bindItem(item: MainBankAccountUiState?, position: Int) {
            item?.bind(binding, position, itemView.context, bankAccountsListeners)
        }
    }

}