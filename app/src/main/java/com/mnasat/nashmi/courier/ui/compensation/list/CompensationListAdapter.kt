package com.mnasat.nashmi.courier.ui.compensation.list

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.compensation.bean.CompensationItem
import com.mnasat.nashmi.courier.ui.compensation.bean.CompensationStatus
import com.mnasat.nashmi.courier.ui.compensation.bean.toText
import kotlinx.android.synthetic.main.item_compensation_request.view.*
import kotlinx.android.synthetic.main.layout_header_compensation.*
import java.util.*

class CompensationListAdapter(private var list: ArrayList<CompensationItem>,
                              private var mContext: Context,
                              private var mListener: OnItemClickListener)
    : androidx.recyclerview.widget.RecyclerView.Adapter<CompensationListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_compensation_request, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val compensationItem = list[position]
        holder.tvOrderNumber.text = mContext.getString(R.string.compensation_no)
                .plus(" ")
                .plus(compensationItem.compensationNumber)

        holder.tvDate.text = compensationItem.date
        holder.tvStatus.text = compensationItem.status.toText(mContext)

        if (Locale.getDefault().language == "ar")
            holder.ivArrow.rotationY = 180f

        when (compensationItem.status) {
            CompensationStatus.ACCEPTED -> holder.tvStatus.setBackgroundResource(R.drawable.curved_green_bg)
            CompensationStatus.REJECTED -> holder.tvStatus.setBackgroundResource(R.drawable.curved_gray_bg)
            CompensationStatus.PENDING -> holder.tvStatus.setBackgroundResource(R.drawable.curved_yellow_bg)
        }

        holder.itemView.setOnClickListener {
            mListener.onItemClick(position)
        }

    }


    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(itemView: View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        var tvStatus: TextView = itemView.tvCompensationItemStatus
        var tvOrderNumber: TextView = itemView.tvCompensationItemNumber
        var tvDate: TextView = itemView.tvCompensationItemDate
        var ivArrow: ImageView = itemView.ivArrowCompensationItem


    }

    interface OnItemClickListener {
        fun onItemClick(pos: Int)
    }
}
