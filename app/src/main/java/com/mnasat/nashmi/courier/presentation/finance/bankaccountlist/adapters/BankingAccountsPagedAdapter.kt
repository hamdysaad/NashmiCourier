package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.BankAccountsListeners
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.BankingAccountListeners
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState.MainBankAccountUiState
import kotlinx.android.synthetic.main.item_select_bank_account.view.*

class BankingAccountsPagedAdapter(val bankAccountsListeners: BankingAccountListeners) :
    PagingDataAdapter<MainBankAccountUiState, BankingAccountsPagedAdapter.VoucherViewHolder>(
        ITEM_COMPARATOR
    ) {
    lateinit var context: Context
    var lastPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VoucherViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        context = parent.context
        return VoucherViewHolder(view)

    }

    override fun getItemViewType(position: Int): Int {
        return getItem(position)?.getLayoutRes() ?: R.layout.empty_bank_accounts
    }

    override fun onBindViewHolder(holder: VoucherViewHolder, position: Int) {
        holder.bindItem(getItem(position), position)
        holder.itemView.radio_selected_account.isEnabled = false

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


    inner class VoucherViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        fun bindItem(item: MainBankAccountUiState?, position: Int) {
            item?.bind(itemView, position, context, bankAccountsListeners)
        }
    }

}