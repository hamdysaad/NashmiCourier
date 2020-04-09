package com.mnasat.nashmi.courier.ui.multiple.runningOrders

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.ui.compensation.bean.Question
import kotlinx.android.synthetic.main.item_compensation_question.view.*
import java.util.ArrayList

class RunningOrdersAdapter(private var orders: MutableList<Response>,
                           private var mContext: Context,
                           private var mListener: OnOrderClickListener)
    : androidx.recyclerview.widget.RecyclerView.Adapter<RunningOrdersAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_running_oder, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        holder.itemView.setOnClickListener {
            mListener.onClick(position)
        }

    }


    override fun getItemCount(): Int {
        return orders.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {



    }

    interface OnOrderClickListener {
        fun onClick(pos: Int)
    }

}
