package com.mnasat.nashmi.courier.presentation.reward

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.RewardItemBinding
import com.mnasat.nashmi.courier.presentation.home.adapters.SegmentRewardAdapter
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.models.rewards.RewardSegmentUiState
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import kotlinx.android.synthetic.main.main_reward_item.view.*
import kotlinx.android.synthetic.main.reward_item.view.*

class CourierRewardAdapter(val context: Context) :
    RecyclerView.Adapter<CourierRewardAdapter.ViewHolder>() {
    private val differCallback = object : DiffUtil.ItemCallback<CourierRewardItemUiState>() {
        override fun areItemsTheSame(
            oldItem: CourierRewardItemUiState,
            newItem: CourierRewardItemUiState
        ): Boolean {
            return oldItem.amount == newItem.amount
        }

        override fun areContentsTheSame(
            oldItem: CourierRewardItemUiState,
            newItem: CourierRewardItemUiState
        ): Boolean {
            return oldItem == newItem
        }
    }
    val differ = AsyncListDiffer(this, differCallback)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.reward_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val rewardItem = differ.currentList[position]
        holder.itemView.reward_card.setCardBackgroundColor(
            ContextCompat.getColor(
                context,
                rewardItem?.backGroundColor ?: R.color.ruddy_pink
            )
        )
        if (rewardItem.status == RewardStatues.EXPIRED.value)
            holder.itemView.reward_card.cardElevation = 30F
        else
            holder.itemView.reward_card.cardElevation = 0F

        holder.itemLayoutBinding.icTitle.setImageResource(rewardItem.rewardTitleDrawable)

        rewardItem.rewardReminderTime = DateUtils.getReminderTime(
            rewardItem.rewardsDate,
            context,
            rewardItem.policyTypeId
        )
        updateRewardSegments(rewardItem.driverRewardSegments, holder.itemLayoutBinding)
        holder.setUiModel(rewardItem)

    }

    private fun updateRewardSegments(
        driverRewardSegments: List<RewardSegmentUiState>?,
        itemLayoutBinding: RewardItemBinding
    ) {
        val segmentRewardAdapter = SegmentRewardAdapter()
        val layoutManager = GridLayoutManager(
            context,
            driverRewardSegments!!.size
        )
        Log.e("updateRewardSegments", "updateRewardSegments: " + layoutManager.spanCount)
        itemLayoutBinding.rcRewardSegment.layoutManager = layoutManager
        itemLayoutBinding.rcRewardSegment.adapter = segmentRewardAdapter
        segmentRewardAdapter.updateData(driverRewardSegments)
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

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        lateinit var itemLayoutBinding: RewardItemBinding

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