package com.mnasat.nashmi.courier.presentation.home.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemRewardSegmentBinding
import com.mnasat.nashmi.courier.presentation.models.rewards.RewardSegmentUiState

class SegmentRewardAdapter : RecyclerView.Adapter<SegmentRewardAdapter.ViewHolder>() {
    private val differCallback = object : DiffUtil.ItemCallback<RewardSegmentUiState>() {
        override fun areItemsTheSame(
            oldItem: RewardSegmentUiState,
            newItem: RewardSegmentUiState
        ): Boolean {
            return oldItem.amount == newItem.amount
        }

        override fun areContentsTheSame(
            oldItem: RewardSegmentUiState,
            newItem: RewardSegmentUiState
        ): Boolean {
            return oldItem == newItem
        }
    }
    val differ = AsyncListDiffer(this, differCallback)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_reward_segment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = differ.currentList[position]
        Log.e("onBindViewHolder", "onBindViewHolder: " + data.orderCount)
        holder.setUiModel(data)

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
        private lateinit var itemLayoutBinding: ItemRewardSegmentBinding

        init {
            bind()
        }

        fun bind() {
            itemLayoutBinding = DataBindingUtil.bind(itemView)!!
        }

        fun unBind() {
            itemLayoutBinding.unbind()
        }

        fun setUiModel(rewardSegmentUiState: RewardSegmentUiState) {
            itemLayoutBinding.itemUiModel = rewardSegmentUiState
        }
    }

}