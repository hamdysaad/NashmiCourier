package base.shgardi.basestructure.presentation.notifications.notifications.user

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.databinding.ListItemNotificationBinding

class UserNotificationsListAdapter :
    androidx.paging.PagingDataAdapter<UserNotificationUiState, UserNotificationsListAdapter.NotificationViewHolder>(
        UserNotificationDiffUtil
    ) {

    companion object {
        private val UserNotificationDiffUtil = object : DiffUtil.ItemCallback<UserNotificationUiState>() {
            override fun areItemsTheSame(
                oldItem: UserNotificationUiState,
                newItem: UserNotificationUiState
            ): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: UserNotificationUiState,
                newItem: UserNotificationUiState
            ): Boolean =
                oldItem == newItem
        }
    }

    inner class NotificationViewHolder(val binding: ListItemNotificationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val item = getItem(position)
            item?.let {
                binding.item = it
            }
        }

    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        return NotificationViewHolder(
            ListItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }


}