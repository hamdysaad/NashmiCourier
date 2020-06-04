package com.mnasat.nashmi.courier.adapters.currency

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.currency.CurrenciesResponse
import kotlinx.android.synthetic.main.item_currency.view.*
import java.util.*

class CurrencyAdapter(private var currencies: ArrayList<CurrenciesResponse>,
                      private var mContext: Context,
                      private var mListener: OnItemClickListener)
    : androidx.recyclerview.widget.RecyclerView.Adapter<CurrencyAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_currency, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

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

    }

    interface OnItemClickListener {
        fun onItemClick(pos: Int)
    }
}
