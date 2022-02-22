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
import com.mnasat.nashmi.courier.domain.models.segment_reward.SegmentReward
import com.mnasat.nashmi.courier.presentation.home.viewModels.ItemSegmentRewardViewModel

class SegmentRewardAdapter : RecyclerView.Adapter<SegmentRewardAdapter.ViewHolder>() {
    private val differCallback = object : DiffUtil.ItemCallback<SegmentReward>() {
        override fun areItemsTheSame(oldItem: SegmentReward, newItem: SegmentReward): Boolean {
            return oldItem.order_count == newItem.order_count
        }

        override fun areContentsTheSame(oldItem: SegmentReward, newItem: SegmentReward): Boolean {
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
        Log.e("onBindViewHolder", "onBindViewHolder: " + data.order_count)
        val itemViewModel = ItemSegmentRewardViewModel(data)
        holder.setViewModel(itemViewModel)

    }

    override fun getItemCount(): Int {
        Log.e("getItemCount", "getItemCount: "+differ.currentList.size)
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

        fun setViewModel(itemViewModel: ItemSegmentRewardViewModel) {
            itemLayoutBinding.itemViewModel = itemViewModel
        }
    }

}