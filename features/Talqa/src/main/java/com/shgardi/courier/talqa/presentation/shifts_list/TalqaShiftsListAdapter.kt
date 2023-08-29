package com.shgardi.courier.talqa.presentation.shifts_list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shgardi.basecore.presentation.utils.setSafeClickListener
import com.shgardi.courier.talqa.databinding.ShiftListItemBinding

class TalqaShiftsListAdapter(private val listener: ShiftsListListener) :
    ListAdapter<ShiftItemUiState, TalqaShiftsListAdapter.ViewHolder>(DIFF_UTILS) {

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
            val item = getItem(position)
            binding.uiState = item
            binding.shiftItem.setSafeClickListener {
                if (!item.hasStatistics) return@setSafeClickListener
                listener.onShiftClicked(item.shiftId)
            }
            binding.executePendingBindings()
        }
    }

    companion object {
        private val DIFF_UTILS = object : DiffUtil.ItemCallback<ShiftItemUiState>() {
            override fun areItemsTheSame(
                oldItem: ShiftItemUiState,
                newItem: ShiftItemUiState
            ): Boolean =
                oldItem.shiftId == newItem.shiftId

            override fun areContentsTheSame(
                oldItem: ShiftItemUiState,
                newItem: ShiftItemUiState
            ): Boolean =
                oldItem == newItem
        }
    }

}