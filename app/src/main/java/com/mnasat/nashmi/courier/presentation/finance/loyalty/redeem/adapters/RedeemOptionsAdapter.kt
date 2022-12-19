package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemRedeemPointOptionsBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemOptionsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemOptionsType
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.listeners.RedeemOptionsListeners

class RedeemOptionsAdapter(val redeemOptionsListeners: RedeemOptionsListeners) :
    RecyclerView.Adapter<RedeemOptionsAdapter.ViewHolder>() {
    lateinit var context: Context
    private val differCallback = object : DiffUtil.ItemCallback<RedeemOptionsModel>() {
        override fun areItemsTheSame(
            oldItem: RedeemOptionsModel,
            newItem: RedeemOptionsModel
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: RedeemOptionsModel,
            newItem: RedeemOptionsModel
        ): Boolean {
            return oldItem.toString() == newItem.toString()
        }
    }
    val differ = AsyncListDiffer(this, differCallback)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_redeem_point_options, parent, false)
        context = parent.context
        return ViewHolder(view)
    }

    @SuppressLint("RecyclerView")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = differ.currentList[position]
        holder.setModel(data)
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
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
        lateinit var itemLayoutBinding: ItemRedeemPointOptionsBinding

        init {
            bind()
        }

        fun bind() {
            itemLayoutBinding = DataBindingUtil.bind(itemView)!!
        }

        fun unBind() {
            itemLayoutBinding.unbind()
        }

        fun setModel(item: RedeemOptionsModel) {
            setupRedeemTypeIcon(item.redeemType)
            itemLayoutBinding.event = redeemOptionsListeners
            itemLayoutBinding.itemModel = item
        }

        private fun setupRedeemTypeIcon(redeemType: Int) {
            if (redeemType == RedeemOptionsType.CASH)
                itemLayoutBinding.icon = context.getDrawable(R.drawable.redeem_to_cash)
            else
                itemLayoutBinding.icon = context.getDrawable(R.drawable.redeem_to_cashback)
        }


    }

}