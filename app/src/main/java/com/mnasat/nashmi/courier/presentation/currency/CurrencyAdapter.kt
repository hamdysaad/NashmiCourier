package com.mnasat.nashmi.courier.presentation.currency

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.databinding.ItemCurrencyBinding
import com.mnasat.nashmi.courier.domain.models.responses.CurrenciesResponse

class CurrencyAdapter(
    private var currencies: ArrayList<CurrenciesResponse>,
    private var mContext: Context,
    private var mListener: OnItemClickListener,
    private var selectedItemInAdapter: String
) : androidx.recyclerview.widget.RecyclerView.Adapter<CurrencyAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemCurrencyBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currency = currencies[position]
        if (selectedItemInAdapter.isNotEmpty()) {
            if (currency.id == selectedItemInAdapter) holder.showSelected()
            else holder.showNotSelected()
        }


        holder.tvCurrencyTitle.text = currency.name

        holder.itemView.setOnClickListener {
            mListener.onItemClick(position)
        }

    }


    override fun getItemCount(): Int {
        return currencies.size
    }

    inner class ViewHolder(itemView: ItemCurrencyBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView.root) {
        var tvCurrencyTitle: TextView = itemView.tvCurrencyName
        private var ivCurrencyImgChecked: ImageView = itemView.ivCurrencyChecked
//        var view: View = itemView.viewItemCompensationDialog

        fun showSelected() {
            tvCurrencyTitle.setTextColor(
                ContextCompat.getColor(
                    context, R.color.yellow_orange
                )
            )
            ivCurrencyImgChecked.setImageDrawable(
                AppCompatResources.getDrawable(
                    context, R.drawable.ic_checked_orange
                )
            )
        }

        fun showNotSelected() {
            tvCurrencyTitle.setTextColor(
                ContextCompat.getColor(
                    context, R.color.battleship_grey
                )
            )
            ivCurrencyImgChecked.setImageDrawable(
                AppCompatResources.getDrawable(
                    context, R.drawable.ic_checked_disabled
                )
            )
        }
    }


    interface OnItemClickListener {
        fun onItemClick(pos: Int)
    }
}
