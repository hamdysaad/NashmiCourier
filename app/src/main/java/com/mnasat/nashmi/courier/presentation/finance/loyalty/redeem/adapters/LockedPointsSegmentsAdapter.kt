package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemPointAvailableToUnlockBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentModel

class LockedPointsSegmentsAdapter() :
    RecyclerView.Adapter<LockedPointsSegmentsAdapter.ViewHolder>() {
    private lateinit var context: Context
    private val differCallback = object : DiffUtil.ItemCallback<LoyaltySegmentModel>() {
        override fun areItemsTheSame(
            oldItem: LoyaltySegmentModel,
            newItem: LoyaltySegmentModel
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: LoyaltySegmentModel,
            newItem: LoyaltySegmentModel
        ): Boolean {
            return oldItem.toString() == newItem.toString()
        }
    }
    val differ = AsyncListDiffer(this, differCallback)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_point_available_to_unlock, parent, false)
        context = parent.context
        return ViewHolder(view)
    }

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
        lateinit var itemLayoutBinding: ItemPointAvailableToUnlockBinding

        init {
            bind()
        }

        fun bind() {
            itemLayoutBinding = DataBindingUtil.bind(itemView)!!
        }

        fun unBind() {
            itemLayoutBinding.unbind()
        }

        fun setModel(item: LoyaltySegmentModel) {
            segmentValue(item.value.toString())
            itemLayoutBinding.uiState = item
        }

        private fun segmentValue(value: String) {
            itemLayoutBinding.tvOrderValue.text = value.plus(
                "\n ${
                    context.getString(
                        R.string.sar
                    )
                }"
            )
        }
    }

}