package com.mnasat.nashmi.courier.presentation.reward

import android.animation.ObjectAnimator
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.reward_item.view.*

class CourierRewardAdapter(val context:Context) : RecyclerView.Adapter<CourierRewardAdapter.ViewHolder>() {

    val rewardList : List<Any> ?=null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.reward_item,parent,false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val animy = ObjectAnimator.ofInt(holder.itemView.orders_progress, "progress", 60)
        animy.duration = 800
        animy.interpolator =  DecelerateInterpolator()
        animy.start()
    }

    override fun getItemCount(): Int {
        return 3
    }


    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

}