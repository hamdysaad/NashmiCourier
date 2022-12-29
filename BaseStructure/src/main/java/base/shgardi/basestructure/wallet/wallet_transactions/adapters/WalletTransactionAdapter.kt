package base.shgardi.basestructure.wallet.wallet_transactions.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.ItemTransactionHistoryBinding
import base.shgardi.basestructure.wallet.wallet_transactions.listeners.WalletTransactionsListeners
import base.shgardi.basestructure.wallet.wallet_transactions.ui_state.TransactionUiState

class WalletTransactionAdapter(val walletTransactionsListeners: WalletTransactionsListeners) :
    PagingDataAdapter<TransactionUiState, WalletTransactionAdapter.ViewHolder>(differCallback) {
    lateinit var context: Context

    companion object {
        private val differCallback = object : DiffUtil.ItemCallback<TransactionUiState>() {
            override fun areItemsTheSame(
                oldItem: TransactionUiState,
                newItem: TransactionUiState
            ): Boolean {
                return oldItem.getId() == newItem.getId()
            }

            override fun areContentsTheSame(
                oldItem: TransactionUiState,
                newItem: TransactionUiState
            ): Boolean {
                return oldItem.toString() == newItem.toString()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = getItem(position)
        data?.let { holder.setModel(it) }
    }

    override fun onViewAttachedToWindow(holder: ViewHolder) {
        super.onViewAttachedToWindow(holder)
        holder.bind()
    }

    override fun onViewDetachedFromWindow(holder: ViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.unBind()
    }

    inner class ViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        lateinit var itemLayoutBinding: ItemTransactionHistoryBinding

        init {
            bind()
        }

        fun bind() {
            itemLayoutBinding = DataBindingUtil.bind(itemView)!!
        }

        fun unBind() {
            itemLayoutBinding.unbind()
        }

        fun setModel(item: TransactionUiState) {
            itemLayoutBinding.eventListeners = walletTransactionsListeners
            itemLayoutBinding.itemUiState = item
        }
    }

}