package com.mnasat.nashmi.courier.presentation.compensation.compensationlist

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemCompensationRequestBinding
import com.mnasat.nashmi.courier.presentation.models.CompensationItem
import com.mnasat.nashmi.courier.presentation.models.CompensationStatus
import com.mnasat.nashmi.courier.presentation.models.toText
import java.util.*

class CompensationListAdapter(
    private var list: ArrayList<CompensationItem>,
    private var mContext: Context,
    private var mListener: OnItemClickListener
) : androidx.recyclerview.widget.RecyclerView.Adapter<CompensationListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemCompensationRequestBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val compensationItem = list[position]
        holder.tvOrderNumber.text = mContext.getString(R.string.compensation_no).plus(" ")
            .plus(compensationItem.compensationNumber)

        holder.tvDate.text = compensationItem.date
        holder.tvStatus.text = compensationItem.status.toText(mContext)

        if (Locale.getDefault().language == "ar") holder.ivArrow.rotationY = 180f

        when (compensationItem.status) {
            CompensationStatus.ACCEPTED -> holder.tvStatus.setBackgroundResource(R.drawable.curved_green_bg)
            CompensationStatus.REJECTED -> holder.tvStatus.setBackgroundResource(R.drawable.curved_red_bg)
            CompensationStatus.PENDING -> holder.tvStatus.setBackgroundResource(R.drawable.curved_yellow_bg)
        }

        holder.itemView.setOnClickListener {
            mListener.onItemClick(position)
        }

    }


    override fun getItemCount(): Int {
        return list.size
    }

    inner class ViewHolder(itemView: ItemCompensationRequestBinding) :
        androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView.root) {
        var tvStatus: TextView = itemView.tvCompensationItemStatus
        var tvOrderNumber: TextView = itemView.tvCompensationItemNumber
        var tvDate: TextView = itemView.tvCompensationItemDate
        var ivArrow: ImageView = itemView.ivArrowCompensationItem


    }

    interface OnItemClickListener {
        fun onItemClick(pos: Int)
    }
}
