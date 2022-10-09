package com.mnasat.nashmi.courier.presentation.finance.loyalty.badges.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemLoyaltyBadgeBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges.BadgeItemModel

class BadgesAdapter :
    RecyclerView.Adapter<BadgesAdapter.ViewHolder>() {
    lateinit var context: Context
    private val differCallback = object : DiffUtil.ItemCallback<BadgeItemModel>() {
        override fun areItemsTheSame(
            oldItem: BadgeItemModel,
            newItem: BadgeItemModel
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: BadgeItemModel,
            newItem: BadgeItemModel
        ): Boolean {
            return oldItem.toString() == newItem.toString()
        }
    }
    val differ = AsyncListDiffer(this, differCallback)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_loyalty_badge, parent, false)
        context = parent.context
        return ViewHolder(view)
    }

    @SuppressLint("RecyclerView")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = differ.currentList[position]
        if (data.selected)
            holder.setSelectBadge()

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
        lateinit var itemLayoutBinding: ItemLoyaltyBadgeBinding

        init {
            bind()
        }

        fun bind() {
            itemLayoutBinding = DataBindingUtil.bind(itemView)!!
        }

        fun unBind() {
            itemLayoutBinding.unbind()
        }

        fun setModel(item: BadgeItemModel) {
            itemLayoutBinding.uiState = item
        }


        fun setSelectBadge() {
            itemLayoutBinding.currentLevel.visibility = View.VISIBLE
            itemLayoutBinding.badgeContainer.strokeColor = context.getColor(R.color.light_yellow)
            itemLayoutBinding.badgeContainer.strokeWidth = 2
        }

    }

}