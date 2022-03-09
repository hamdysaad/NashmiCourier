package com.mnasat.nashmi.courier.presentation.home.adapters

import android.content.Context
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemRewardSegmentBinding
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.models.rewards.RewardSegmentUiState
import com.mnasat.nashmi.courier.presentation.utiles.convertDpToPixel
import kotlin.math.ceil

class SegmentRewardAdapter : RecyclerView.Adapter<SegmentRewardAdapter.ViewHolder>() {
    val segmentList = ArrayList<RewardSegmentUiState>()
    lateinit var context: Context
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_reward_segment, parent, false)
        val itemWidth =
            parent.measuredWidth / if (segmentList.size >= 4) 4 else segmentList.size
        view.layoutParams = ViewGroup.LayoutParams((itemWidth), ViewGroup.LayoutParams.WRAP_CONTENT)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = segmentList[position]

        holder.setUiModel(data)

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
            itemLayoutBinding.itemUiModel = rewardSegmentUiState
        }
    }

}