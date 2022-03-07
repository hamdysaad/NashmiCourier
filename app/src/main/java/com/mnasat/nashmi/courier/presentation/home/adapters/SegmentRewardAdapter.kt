package com.mnasat.nashmi.courier.presentation.home.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemRewardSegmentBinding
import com.mnasat.nashmi.courier.presentation.models.rewards.RewardSegmentUiState

class SegmentRewardAdapter : RecyclerView.Adapter<SegmentRewardAdapter.ViewHolder>() {
    val segmentList = ArrayList<RewardSegmentUiState>()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_reward_segment, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//        setupProgress(position)
        val data = segmentList[position]
        holder.setUiModel(data)

    }

    private fun setupProgress(position: Int) {
        var progress = 0.0
        if (position == 0) {
            progress =
                (segmentList[position].achievedOrderCount.toDouble() / segmentList[position].orderCount.toDouble()) * 100
        } else {
            if (segmentList[position - 1].orderCount == segmentList[position - 1].achievedOrderCount)
                progress =
                    (segmentList[position].achievedOrderCount.toDouble() / segmentList[position].orderCount.toDouble()) * 100
        }
        segmentList[position].segmentProgress = progress.toInt()
        segmentList[position].segmentProgress = segmentList[position].segmentProgress
    }

    override fun getItemCount(): Int {
        return segmentList.size
    }

    override fun onViewAttachedToWindow(holder: ViewHolder) {
        super.onViewAttachedToWindow(holder)
        holder.bind()
    }

    override fun onViewDetachedFromWindow(holder: ViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.unBind()
    }

    fun updateData(data: List<RewardSegmentUiState>) {
        segmentList.clear()
        segmentList.addAll(data)
        notifyDataSetChanged()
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
            Log.e("setUiModel", "setUiModel: " + rewardSegmentUiState.toString())
            itemLayoutBinding.itemUiModel = rewardSegmentUiState
        }
    }

}