package com.mnasat.nashmi.courier.presentation.orders

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
import com.mnasat.nashmi.courier.revamp.order.ItemModel
import kotlinx.android.synthetic.main.item_additions_removal.view.*

class AdditionsRemovalsAdapter(var items: MutableList<ItemModel>?,
                               var mContext: Context,
                               var isAccepted: Boolean = true) : RecyclerView.Adapter<AdditionsRemovalsAdapter.ViewHolder>() {

    companion object {
        val TAG = OrderDetailsAdapter::class.simpleName
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_additions_removal, parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items?.get(position)

        holder.apply {
            tvName.text = item?.localizedName?.getName()
            tvPrice.text = "${item?.price} ${mContext.getString(R.string.sar)}"
            tvPrice.isVisible = isAccepted
        }

    }

    override fun getItemCount(): Int {
        return items?.size ?: 0
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.tvName
        val tvPrice: TextView = itemView.tvPrice

    }

}