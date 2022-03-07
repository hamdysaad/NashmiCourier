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
            holder.itemView.reward_card.cardElevation = 10F
        else
            holder.itemView.reward_card.cardElevation = 0F

        holder.itemLayoutBinding.icTitle.setImageResource(rewardItem.rewardTitleDrawable)
//        holder.itemView.reward_price.text = rewardItem?.amount.toString().plus(" ").plus(context.getString(R.string.sar))
//        holder.itemView.tv_title.text = context.getString(rewardItem?.rewardTitleText?: R.string.welcome_reward)
        //  holder.itemView.order_progress_percentage.text = rewardItem?.rewardProgressValue.toString().plus("%")
//        holder.itemView.reward_completed_orders.text = String.format(
//            context.getString(R.string.completed_order),
//            rewardItem?.achievedOrderCount,
//            rewardItem?.orderCountPerDay
//        )
//        if (rewardItem?.status != RewardStatues.IN_PROGRESS.value) {
//            holder.itemView.reward_time.text = rewardItem?.rewardFormattedDate
//            holder.itemView.reward_valid_till.visibility = View.GONE
//            holder.itemView.reward_valid_till_date.text =
//                context.getString(rewardItem?.statuesText!!)
//            holder.itemView.reward_valid_till_date.setTextColor(
//                ContextCompat.getColor(
//                    context,
//                    rewardItem.statuesTextColor ?: R.color.white
//                )
//            )
//        } else {
//            holder.itemView.reward_time.text = DateUtils.getReminderTime(
//                rewardItem.rewardsDate,
//                context,
//                rewardItem.policyTypeId
//            )
//            holder.itemView.reward_valid_till_date.text = rewardItem.rewardFormattedDate
//        }
//        setRewardProgress(holder, rewardItem)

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

    private fun setRewardProgress(holder: ViewHolder, rewardItem: CourierRewardItemUiState?) {
//        val anime = ObjectAnimator.ofInt(holder.itemView.orders_progress, "progress", rewardItem?.rewardProgressValue?:0)
//        anime.duration = 800
//        anime.interpolator =  DecelerateInterpolator()
//        anime.start()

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