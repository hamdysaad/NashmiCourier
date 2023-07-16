package com.shgardi.courier.talqa.shifts_list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shgardi.courier.talqa.databinding.ShiftListItemBinding

class TalqaShiftsListAdapter :
    ListAdapter<TalqaShiftsListUiState, TalqaShiftsListAdapter.ViewHolder>(DIFF_UTILS) {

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
            binding.executePendingBindings()
        }
    }

    companion object {
        private val DIFF_UTILS = object : DiffUtil.ItemCallback<TalqaShiftsListUiState>() {
            override fun areItemsTheSame(
                oldItem: TalqaShiftsListUiState,
                newItem: TalqaShiftsListUiState
            ): Boolean =
                oldItem == newItem

            override fun areContentsTheSame(
                oldItem: TalqaShiftsListUiState,
                newItem: TalqaShiftsListUiState
            ): Boolean =
                oldItem == newItem
        }
    }

}