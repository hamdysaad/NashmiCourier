package com.mnasat.nashmi.courier.presentation.reward

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R

class CourierRewardAdapter(val context:Context) : RecyclerView.Adapter<CourierRewardAdapter.ViewHolder>() {

    val rewardList : List<Any> ?=null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.reward_item,parent,false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        fun bind(){

        }

    }

    override fun getItemCount(): Int {
        return 3
    }


    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){


    }

}