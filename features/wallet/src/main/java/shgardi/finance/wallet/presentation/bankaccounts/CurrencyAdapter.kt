package shgardi.finance.wallet.presentation.bankaccounts

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import base.coreresource.BaseColors
import shgardi.finance.wallet.R
import shgardi.finance.wallet.databinding.ItemCurrencyBinding
import shgardi.finance.wallet.domain.models.CurrenciesResponse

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
                    mContext, BaseColors.yellow_orange
                )
            )
            ivCurrencyImgChecked.setImageDrawable(
                AppCompatResources.getDrawable(
                    mContext, R.drawable.ic_checked_orange
                )
            )
        }

        fun showNotSelected() {
            tvCurrencyTitle.setTextColor(
                ContextCompat.getColor(
                    mContext, R.color.dark_gray
                )
            )
            ivCurrencyImgChecked.setImageDrawable(
                AppCompatResources.getDrawable(
                    mContext, R.drawable.ic_checked_disabled
                )
            )
        }
    }


    interface OnItemClickListener {
        fun onItemClick(pos: Int)
    }
}
