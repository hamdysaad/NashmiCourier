package com.mnasat.nashmi.courier.presentation.reward

import android.animation.ObjectAnimator
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItem
import kotlinx.android.synthetic.main.reward_item.view.*

class CourierRewardAdapter(val context:Context) : RecyclerView.Adapter<CourierRewardAdapter.ViewHolder>() {

    var rewardList : List<CourierRewardItem> ?=null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.reward_item,parent,false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {


        val rewardItem = rewardList?.get(position)
        holder.itemView.reward_card.setCardBackgroundColor(rewardItem?.backGroundColor?: R.color.reward_blue)
        holder.itemView.reward_price.text = rewardItem?.amount.toString().plus(" ").plus(context.getString(R.string.sar))
        holder.itemView.reward_time.text = rewardItem?.rewardsTime
        holder.itemView.reward_time.text = rewardItem?.rewardsDate
        holder.itemView.reward_time.text = rewardItem?.rewardsDate

        setRewardProgress(holder,rewardItem)
    }

    private fun setRewardProgress(holder: ViewHolder, rewardItem: CourierRewardItem?) {
        val anime = ObjectAnimator.ofInt(holder.itemView.orders_progress, "progress", rewardItem?.rewardProgressValue?:0)
        anime.duration = 800
        anime.interpolator =  DecelerateInterpolator()
        anime.start()
    }

    override fun getItemCount(): Int {
        return 3
    }

    fun updateData(data : List<CourierRewardItem> ){
        rewardList = data
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

}