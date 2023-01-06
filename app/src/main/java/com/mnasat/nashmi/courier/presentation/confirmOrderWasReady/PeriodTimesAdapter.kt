package com.mnasat.nashmi.courier.presentation.confirmOrderWasReady

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.databinding.ItemPeriodTimeBinding

class PeriodTimesAdapter (
    private val similarLocationList: List<UiState?>?,
    private val listener: PeriodTimesListener
) :
    RecyclerView.Adapter<PeriodTimesAdapter.VH>() {

    private var selectedPosition = -1

    class VH(val bindingView: ItemPeriodTimeBinding) :
        RecyclerView.ViewHolder(bindingView.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemPeriodTimeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false
        )
    )

    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: VH, position: Int) {
        val similarLocation = similarLocationList?.get(position)
        holder.bindingView.apply {
            uiState = similarLocation
            radioBtn.isChecked = selectedPosition == position

            holder.itemView.setOnClickListener {
                selectedPosition = holder.bindingAdapterPosition
                notifyDataSetChanged()
                listener.onItemClickListener(similarLocation)
            }
            // auto select and notify the bottom sheet
            if (selectedPosition == 0 && position == similarLocationList?.size?.minus(1))
                listener.onItemClickListener(similarLocationList[0])
        }
    }

    override fun getItemCount() = similarLocationList?.size ?: 0
}