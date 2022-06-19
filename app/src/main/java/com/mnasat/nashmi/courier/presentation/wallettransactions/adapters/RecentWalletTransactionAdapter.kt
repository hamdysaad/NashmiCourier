package com.mnasat.nashmi.courier.presentation.wallettransactions.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.wallettransactions.listeners.WalletTransactionsListeners
import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.WalletTransactionsUiStateItem

class RecentWalletTransactionAdapter(val walletTransactionsListeners: WalletTransactionsListeners) :
    RecyclerView.Adapter<RecentWalletTransactionAdapter.ViewHolder>() {
    lateinit var context: Context
    private val differCallback = object : DiffUtil.ItemCallback<WalletTransactionsUiStateItem>() {
        override fun areItemsTheSame(
            oldItem: WalletTransactionsUiStateItem,
            newItem: WalletTransactionsUiStateItem
        ): Boolean {
            return oldItem.getId() == newItem.getId()
        }

        override fun areContentsTheSame(
            oldItem: WalletTransactionsUiStateItem,
            newItem: WalletTransactionsUiStateItem
        ): Boolean {
            return oldItem.toString() == newItem.toString()
        }
    }
    val differ = AsyncListDiffer(this, differCallback)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        context = parent.context
        return ViewHolder(view)
    }

    override fun getItemViewType(position: Int): Int {
        return differ.currentList[position]?.getLayoutRes() ?: R.layout.courier_item_transaction_history
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bindItem(differ.currentList[position], position)
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    inner class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        fun bindItem(item: WalletTransactionsUiStateItem?, position: Int) {
            item?.bind(itemView, position, context, walletTransactionsListeners)
        }
    }


}