package com.mnasat.nashmi.courier.presentation.wallettransactions

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.formattingDateAndTime
import kotlinx.android.synthetic.main.item_transaction_history.view.*

class TransactionHistoryAdapter(
        private val context: Context,
        private val items: MutableList<Any>,
        private var mListener: OnItemClickListener
) : RecyclerView.Adapter<TransactionHistoryAdapter.ViewHolder>() {

    private var transactionType: Int = 0

    companion object {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        var layout = -1
        when (viewType) {
            TransactionItemType.ITEM -> {
                layout = R.layout.item_transaction_history
                Log.e("TransactionItemType", "onCreateViewHolder: ITEM")
            }
            TransactionItemType.DAY -> {
                layout = R.layout.item_transaction_history_day
                Log.e("TransactionItemType", "onCreateViewHolder: DAY")
            }
            TransactionItemType.MONTH -> {
                layout = R.layout.item_transaction_history_month
                Log.e("TransactionItemType", "onCreateViewHolder: MONTH")
            }
        }

        val v = LayoutInflater
                .from(parent.context)
                .inflate(layout, parent, false)
        return ViewHolder(v)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]


        if (item is TransactionDayItem)
            holder.setDayItem(item)

        if (item is TransactionMonthItem)
            holder.setMonthItem(item)

        if (item is TransactionItem) {
            holder.setItem(item)
            holder.itemView.cl_container_transaction_item.setOnClickListener {
                mListener.onTransactionItemClick(item)
            }
        }


    }

    override fun getItemViewType(position: Int): Int {
        if (items[position] is TransactionItem)
            transactionType = TransactionItemType.ITEM

        if (items[position] is TransactionDayItem)
            transactionType = TransactionItemType.DAY

        if (items[position] is TransactionMonthItem)
            transactionType = TransactionItemType.MONTH

        return transactionType
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        //transaction item view
        private lateinit var ivIcon: ImageView
        private lateinit var tvDesc: TextView
        private lateinit var tvTime: TextView
        private lateinit var tvType: TextView
        private lateinit var tvValue: TextView

        //transaction day item view
        private lateinit var tvDayName: TextView
        private lateinit var tvDayDate: TextView

        //transaction month item view
        private lateinit var tvMonthName: TextView
        private lateinit var tvYearName: TextView

        init {
            when (transactionType) {
                TransactionItemType.ITEM -> {
                    ivIcon = itemView.findViewById(R.id.iv_icon_transaction_history_item)
                    tvDesc = itemView.findViewById(R.id.tv_transaction_desc_transaction_details)
                    tvTime = itemView.findViewById(R.id.iv_time_transaction_history_item)
                    tvType = itemView.findViewById(R.id.iv_desc_transaction_history_item)
                    tvValue = itemView.findViewById(R.id.tv_transaction_value_transaction_history_item)
                }
                TransactionItemType.DAY -> {
                    tvDayName = itemView.findViewById(R.id.tv_day_name_item_transaction_day)
                    tvDayDate = itemView.findViewById(R.id.tv_date_item_transaction_day)
                }
                TransactionItemType.MONTH -> {
                    tvMonthName = itemView.findViewById(R.id.tv_month_name_item_transaction_month)
                    tvYearName = itemView.findViewById(R.id.tv_year_item_transaction_month)
                }
            }
        }

        fun setItem(transaction: TransactionItem) {
            tvDesc.text = transaction.description

//            tvTime.text = transaction.createdAt.toLocalTime()
            tvTime.text = transaction.createdAt.formattingDateAndTime()
            Log.e("createdAt", "onCreate: " + transaction.createdAt)


            tvType.text = transaction.transactionType
            tvValue.text = transaction.amount.toString().plus(" ").plus(context.getString(R.string.currency_unit))
            when (transaction.transactionTypeId) {
                TransactionType.CREATE_ACCOUNT ->
                    ivIcon.setImageResource(R.drawable.icon_ionic_wallet)
                TransactionType.DEPOSIT ->
                    ivIcon.setImageResource(R.drawable.icon_awesome_sign_out_alt_1)
                TransactionType.WITHDRAW ->
                    ivIcon.setImageResource(R.drawable.icon_awesome_sign_out_alt)
            }
        }


        fun setDayItem(transaction: TransactionDayItem) {
            tvDayName.text = transaction.dayName
            tvDayDate.text = transaction.dayDate
        }

        fun setMonthItem(transaction: TransactionMonthItem) {
            tvMonthName.text = transaction.monthName
            tvYearName.text = transaction.yearName
        }


    }

    interface OnItemClickListener {
        fun onTransactionItemClick(transaction: Any)
    }
}
