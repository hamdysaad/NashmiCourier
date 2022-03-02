package com.mnasat.nashmi.courier.presentation.reward

import android.animation.ObjectAnimator
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItem
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import kotlinx.android.synthetic.main.reward_item.view.*

class CourierRewardAdapter(val context:Context) : RecyclerView.Adapter<CourierRewardAdapter.ViewHolder>() {

    var rewardList : List<CourierRewardItemUiState> ?=null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.reward_item,parent,false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val rewardItem = rewardList?.get(position)
        holder.itemView.reward_card.setCardBackgroundColor(ContextCompat.getColor(context,rewardItem?.backGroundColor?:R.color.deimed_orange))
        holder.itemView.reward_price.text = rewardItem?.amount.toString().plus(" ").plus(context.getString(R.string.sar))
        holder.itemView.tv_title.text = context.getString(rewardItem?.rewardTitleText?: R.string.welcome_reward)
        holder.itemView.order_progress_percentage.text = rewardItem?.rewardProgressValue.toString().plus("%")
        holder.itemView.reward_completed_orders.text = String.format(context.getString(R.string.completed_order),rewardItem?.achievedOrderCount,rewardItem?.orderCountPerDay)
        if (rewardItem?.status != RewardStatues.IN_PROGRESS.value)
        {   holder.itemView.reward_time.text = rewardItem?.rewardFormattedDate
            holder.itemView.reward_valid_till.visibility = View.GONE
             holder.itemView.reward_valid_till_date.text = context.getString(rewardItem?.statuesText!!)
            holder.itemView.reward_valid_till_date.setTextColor(ContextCompat.getColor(context,rewardItem.statuesTextColor?:R.color.white))
        }
        else {
            holder.itemView.reward_time.text = DateUtils.getReminderTime(
                rewardItem.rewardsDate,
                context,
                rewardItem.policyTypeId
            )
            holder.itemView.reward_valid_till_date.text = rewardItem.rewardFormattedDate
        }
        setRewardProgress(holder,rewardItem)
    }

    private fun setRewardProgress(holder: ViewHolder, rewardItem: CourierRewardItemUiState?) {
        val anime = ObjectAnimator.ofInt(holder.itemView.orders_progress, "progress", rewardItem?.rewardProgressValue?:0)
        anime.duration = 800
        anime.interpolator =  DecelerateInterpolator()
        anime.start()

    }

    override fun getItemCount(): Int {
        return rewardList?.size ?: 0
    }

    fun updateData(data : List<CourierRewardItemUiState> ){
        rewardList = data
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

}