package com.shgardi.courier.talqa.shifts_list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shgardi.courier.talqa.databinding.ShiftListItemBinding

class TalqaShiftsListAdapter(private val listener: ShiftsListListener) :
    ListAdapter<ShiftItem, TalqaShiftsListAdapter.ViewHolder>(DIFF_UTILS) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ShiftListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(position)
    }

    inner class ViewHolder(private val binding: ShiftListItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int) {
            binding.uiState = getItem(position)
            binding.shiftItem.setOnClickListener {
                listener.onShiftClicked(getItem(position).shiftId)
            }
            binding.executePendingBindings()
        }
    }

    companion object {
        private val DIFF_UTILS = object : DiffUtil.ItemCallback<ShiftItem>() {
            override fun areItemsTheSame(
                oldItem: ShiftItem,
                newItem: ShiftItem
            ): Boolean =
                oldItem == newItem

            override fun areContentsTheSame(
                oldItem: ShiftItem,
                newItem: ShiftItem
            ): Boolean =
                oldItem == newItem
        }
    }

}