package base.shgardi.basestructure.presentation.notifications.inbox

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.databinding.ListItemInboxBinding

class InboxListAdapter(private val onClick: (InboxUiState) -> Unit) :
    PagingDataAdapter<InboxUiState, InboxListAdapter.Holder>(InboxDiffUtil) {

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(position)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ListItemInboxBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }


    inner class Holder(val binding: ListItemInboxBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int) {
            getItem(position)?.let { item ->
                binding.item = item
                binding.root.setOnClickListener {
                    onClick(item)
                }
            }
        }
    }

    companion object {
        private val InboxDiffUtil = object : DiffUtil.ItemCallback<InboxUiState>() {
            override fun areItemsTheSame(
                oldItem: InboxUiState,
                newItem: InboxUiState
            ): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: InboxUiState,
                newItem: InboxUiState
            ): Boolean =
                oldItem == newItem
        }
    }

}