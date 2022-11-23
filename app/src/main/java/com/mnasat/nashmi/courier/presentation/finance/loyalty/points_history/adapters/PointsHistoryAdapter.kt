package com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.ui_state.PointsHistoryListMainUiState

class PointsHistoryAdapter() :
    PagingDataAdapter<PointsHistoryListMainUiState, PointsHistoryAdapter.PointsViewHolder>(
        ITEM_COMPARATOR
    ) {
    lateinit var context: Context

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PointsViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        context = parent.context
        return PointsViewHolder(view)

    }

    override fun getItemViewType(position: Int): Int {
        return getItem(position)?.getLayoutRes() ?: R.layout.item_empty_points
    }

    override fun onBindViewHolder(holder: PointsViewHolder, position: Int) {
        holder.bindItem(getItem(position), position)
    }


    companion object {
        private val ITEM_COMPARATOR =
            object : DiffUtil.ItemCallback<PointsHistoryListMainUiState>() {
                override fun areItemsTheSame(
                    oldItem: PointsHistoryListMainUiState,
                    newItem: PointsHistoryListMainUiState
                ): Boolean =
                    oldItem.getId() == newItem.getId()

                override fun areContentsTheSame(
                    oldItem: PointsHistoryListMainUiState,
                    newItem: PointsHistoryListMainUiState
                ): Boolean =
                    oldItem.toString() == newItem.toString()
            }
    }

    inner class PointsViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        fun bindItem(item: PointsHistoryListMainUiState?, position: Int) {
            item?.bind(itemView, position, context)
        }
    }

}