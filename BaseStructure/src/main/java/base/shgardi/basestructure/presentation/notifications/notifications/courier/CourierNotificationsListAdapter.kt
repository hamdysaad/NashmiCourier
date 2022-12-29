package base.shgardi.basestructure.presentation.notifications.notifications.courier

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.databinding.ListItemCourierNotificationBinding

class CourierNotificationsListAdapter :
    PagingDataAdapter<CourierNotificationUiState, CourierNotificationsListAdapter.Holder>(
        CourierNotificationDiffUtil
    ) {


    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(position)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ListItemCourierNotificationBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }


    inner class Holder(private val binding: ListItemCourierNotificationBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int) {
            binding.item = getItem(position)
            binding.dateView.isVisible = getDateViewVisibility(position)
        }

        private fun getDateViewVisibility(position: Int): Boolean {
            return position < 1 ||
                    getItem(position)?.date != getItem(position - 1)?.date
        }
    }

    companion object {
        private val CourierNotificationDiffUtil =
            object : DiffUtil.ItemCallback<CourierNotificationUiState>() {
                override fun areItemsTheSame(
                    oldItem: CourierNotificationUiState,
                    newItem: CourierNotificationUiState
                ): Boolean =
                    oldItem.id == newItem.id

                override fun areContentsTheSame(
                    oldItem: CourierNotificationUiState,
                    newItem: CourierNotificationUiState
                ): Boolean =
                    oldItem == newItem
            }
    }


}