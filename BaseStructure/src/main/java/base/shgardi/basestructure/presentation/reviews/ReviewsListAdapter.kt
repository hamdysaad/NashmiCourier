package base.shgardi.basestructure.presentation.reviews

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.databinding.ListItemCourerReviewBinding
import base.shgardi.basestructure.databinding.ListItemUserReviewBinding

class ReviewsListAdapter(private val userType: Int) :
    PagingDataAdapter<UserReviewsUiState.ReviewUiState, ReviewsListAdapter.Holder>(
        UserNotificationDiffUtil
    ) {


    companion object {
        private val UserNotificationDiffUtil =
            object : DiffUtil.ItemCallback<UserReviewsUiState.ReviewUiState>() {
                override fun areItemsTheSame(
                    oldItem: UserReviewsUiState.ReviewUiState,
                    newItem: UserReviewsUiState.ReviewUiState
                ): Boolean =
                    oldItem.dateTime == newItem.dateTime

                override fun areContentsTheSame(
                    oldItem: UserReviewsUiState.ReviewUiState,
                    newItem: UserReviewsUiState.ReviewUiState
                ): Boolean =
                    oldItem == newItem
            }
    }


    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(position)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return if (userType == UserType.USER.typeId)
            UserHolder(
                ListItemUserReviewBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        else CourierHolder(
            ListItemCourerReviewBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    abstract inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        abstract fun bind(position: Int)
    }


    inner class CourierHolder(
        private val binding: ListItemCourerReviewBinding
    ) : Holder(binding.root) {
        override fun bind(position: Int) {
            getItem(position)?.let { item ->
                binding.review = item
            }
        }
    }

    inner class UserHolder(
        private val binding: ListItemUserReviewBinding
    ) : Holder(binding.root) {
        override fun bind(position: Int) {
            getItem(position)?.let { item ->
                binding.review = item
            }
        }
    }
}