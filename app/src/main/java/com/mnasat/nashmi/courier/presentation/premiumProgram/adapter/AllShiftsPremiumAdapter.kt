package com.mnasat.nashmi.courier.presentation.premiumProgram.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemPremiumShiftBinding
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DriverShiftStatus
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.PremiumShiftUIState

class AllShiftsPremiumAdapter(
    private val context: Context?,
    private val items: List<PremiumShiftUIState>? = emptyList(),
) : RecyclerView.Adapter<AllShiftsPremiumAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        return ViewHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_premium_shift,
                parent,
                false
            )
        )
    }


    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {

        viewHolder.binding.apply {
            item = items?.get(position)
            when (item?.driverStatus) {
                DriverShiftStatus.Approved.type -> {
                    llStatusContainer.setBackgroundResource(
                        DriverShiftStatus.Approved.bg_top_status
                    )
                    tvStatus.setBackgroundResource(
                        DriverShiftStatus.Approved.bg_border_status
                    )
                }
           DriverShiftStatus.Pending.type -> {
                    llStatusContainer.setBackgroundResource(
                        DriverShiftStatus.Pending.bg_top_status
                    )
                    tvStatus.setBackgroundResource(
                        DriverShiftStatus.Pending.bg_border_status
                    )
                }
           DriverShiftStatus.Reject.type -> {
                    llStatusContainer.setBackgroundResource(
                        DriverShiftStatus.Reject.bg_top_status
                    )
                    tvStatus.setBackgroundResource(
                        DriverShiftStatus.Reject.bg_border_status
                    )
                }
           DriverShiftStatus.Blocked.type -> {
                    llStatusContainer.setBackgroundResource(
                        DriverShiftStatus.Blocked.bg_top_status
                    )
                    tvStatus.setBackgroundResource(
                        DriverShiftStatus.Blocked.bg_border_status
                    )
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items?.size ?: 0
    }


    class ViewHolder(val binding: ItemPremiumShiftBinding) :
        RecyclerView.ViewHolder(binding.root)


}