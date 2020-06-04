package com.mnasat.nashmi.courier.adapters.currency

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.currency.CurrenciesResponse
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.context
import kotlinx.android.synthetic.main.item_currency.view.*
import java.util.*

class CurrencyAdapter(private var currencies: ArrayList<CurrenciesResponse>,
                      private var mContext: Context,
                      private var mListener: OnItemClickListener,
                      private var selectedPosition: Int
) : androidx.recyclerview.widget.RecyclerView.Adapter<CurrencyAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_currency, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (selectedPosition != -1) {
            if (position == selectedPosition)
                holder.showSelected()
            else
                holder.showNotSelected()
        }
        Log.d("SelectedPosition ", "in adapter " + selectedPosition.toString())

        val currency = currencies[position]
        holder.tvCurrencyTitle.text = currency.name

        holder.itemView.setOnClickListener {
            mListener.onItemClick(position)
        }

    }


    override fun getItemCount(): Int {
        return currencies.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        var tvCurrencyTitle: TextView = itemView.tvCurrencyName
        var ivCurrencyImgChecked: ImageView = itemView.ivCurrencyChecked
//        var view: View = itemView.viewItemCompensationDialog

        fun showSelected() {
            tvCurrencyTitle.setTextColor(context.resources.getColor(R.color.yellow_orange))
            ivCurrencyImgChecked.setImageDrawable(context.getDrawable(R.drawable.ic_checked_orange))
        }

        fun showNotSelected() {
            tvCurrencyTitle.setTextColor(context.resources.getColor(R.color.battleship_grey))
            ivCurrencyImgChecked.setImageDrawable(context.getDrawable(R.drawable.ic_checked_disabled))
        }
    }


    interface OnItemClickListener {
        fun onItemClick(pos: Int)
    }
}
