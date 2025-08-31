package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import base.coreresource.BaseColors
import base.shgardi.basestructure.applyTextColor
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemPointAvailableToExchangeBinding
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentModel
import com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.listeners.RedeemPointsListeners

class ActivePointsSegmentsAdapter(val redeemPointsListeners: RedeemPointsListeners) :
    RecyclerView.Adapter<ActivePointsSegmentsAdapter.ViewHolder>() {
    var selectedPosition: Int = -1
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
            .inflate(R.layout.item_point_available_to_exchange, parent, false)
        context = parent.context
        return ViewHolder(view)
    }

    @SuppressLint("RecyclerView")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = differ.currentList[position]
        holder.itemLayoutBinding.pointSegmentContainer.setOnClickListener {
            notifyItemChanged(selectedPosition)
            selectedPosition = position
            notifyItemChanged(position)
            redeemPointsListeners.onSelectSegment(data.id)
        }
        if (selectedPosition == position)
            holder.setSelectedSegment()
        else
            holder.resetLayout()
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
        lateinit var itemLayoutBinding: ItemPointAvailableToExchangeBinding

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

        fun setSelectedSegment() {
            itemLayoutBinding.tvAvailablePoints.applyTextColor(BaseColors.white_only)
            itemLayoutBinding.tvOrderValue.applyTextColor(BaseColors.white_only)
            itemLayoutBinding.tvPts.applyTextColor(BaseColors.white_only)
            itemLayoutBinding.icRedeem.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(
                    context,
                    BaseColors.white_only
                )
            )
            itemLayoutBinding.pointSegmentContainer.setBackgroundResource(R.drawable.light_sallmon_points_selected_dashed_cornered_bg_10dp)
        }

        fun resetLayout() {
            itemLayoutBinding.tvAvailablePoints.applyTextColor(R.color.taupe)
            itemLayoutBinding.tvOrderValue.applyTextColor(R.color.taupe)
            itemLayoutBinding.tvPts.applyTextColor(R.color.taupe)
            itemLayoutBinding.icRedeem.imageTintList =
                ColorStateList.valueOf(
                    ContextCompat.getColor(
                        context,
                        R.color.medium_aquamarine
                    )
                )
            itemLayoutBinding.pointSegmentContainer.setBackgroundResource(R.drawable.taupe_points_dashed_cornered_bg_10dp)
        }
    }

}