package com.mnasat.nashmi.courier.presentation.reward

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.RewardItemBinding
import com.mnasat.nashmi.courier.databinding.RewardItemOldBinding
import com.mnasat.nashmi.courier.presentation.home.adapters.SegmentRewardAdapter
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.models.rewards.RewardSegmentUiState
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class CourierRewardAdapter(val context: Context) :
    RecyclerView.Adapter<CourierRewardAdapter.ViewHolder>() {
    private val differCallback = object : DiffUtil.ItemCallback<CourierRewardItemUiState>() {
        override fun areItemsTheSame(
            oldItem: CourierRewardItemUiState, newItem: CourierRewardItemUiState
        ): Boolean {
            return oldItem.amount == newItem.amount
        }

        override fun areContentsTheSame(
            oldItem: CourierRewardItemUiState, newItem: CourierRewardItemUiState
        ): Boolean {
            return oldItem == newItem
        }
    }
    val differ = AsyncListDiffer(this, differCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            RewardItemOldBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val rewardItem = differ.currentList[position]
        holder.binding.rewardCard.setCardBackgroundColor(
            ContextCompat.getColor(
                context, rewardItem?.backGroundColor ?: R.color.ruddy_pink
            )
        )
        if (rewardItem.status == RewardStatues.EXPIRED.value) holder.binding.rewardCard.cardElevation =
            15F
        else holder.binding.rewardCard.cardElevation = 0F

        holder.itemLayoutBinding.icTitle.setImageResource(rewardItem.rewardTitleDrawable)
        rewardItem.rewardReminderTime = DateUtils.getReminderTime(
            rewardItem.rewardsDate, context, rewardItem.policyTypeId
        )
        updateRewardSegments(rewardItem.driverRewardSegments, holder.itemLayoutBinding)
        holder.setUiModel(rewardItem)

    }

    private fun updateRewardSegments(
        driverRewardSegments: List<RewardSegmentUiState>?, itemLayoutBinding: RewardItemOldBinding
    ) {
        val segmentRewardAdapter = SegmentRewardAdapter()
        val layoutManager = LinearLayoutManager(
            context, LinearLayoutManager.HORIZONTAL, false
        )
        itemLayoutBinding.rcRewardSegment.layoutManager = layoutManager
        itemLayoutBinding.rcRewardSegment.adapter = segmentRewardAdapter
        driverRewardSegments?.let { segmentRewardAdapter.updateData(it) }
    }


    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    override fun onViewAttachedToWindow(holder: CourierRewardAdapter.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        holder.bind()
    }

    override fun onViewDetachedFromWindow(holder: CourierRewardAdapter.ViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.unBind()
    }

    inner class ViewHolder(val binding: RewardItemOldBinding) : RecyclerView.ViewHolder(binding.root) {
        lateinit var itemLayoutBinding: RewardItemOldBinding

        init {
            bind()
        }

        fun bind() {
            itemLayoutBinding = DataBindingUtil.bind(itemView)!!
        }

        fun unBind() {
            itemLayoutBinding.unbind()
        }

        fun setUiModel(courierRewardItemUiState: CourierRewardItemUiState) {
            itemLayoutBinding.rewardUiState = courierRewardItemUiState
        }
    }


}