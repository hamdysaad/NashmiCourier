package com.mnasat.nashmi.courier.presentation.customerProfile

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.GetUserReviewsResponse

import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.databinding.UserItemReviewBinding


class UserReviewPagedAdapter : PagingDataAdapter<GetUserReviewsResponse.ReviewItemEntity, UserReviewPagedAdapter.UserReviewsViewHolder>(ITEM_COMPARATOR) {

    override fun getItemViewType(position: Int): Int {
        return super.getItemViewType(position)
    }

    companion object {
        val ITEM_COMPARATOR =
            object : DiffUtil.ItemCallback<GetUserReviewsResponse.ReviewItemEntity>() {
                @SuppressLint("DiffUtilEquals")
                override fun areContentsTheSame(
                    oldItem: GetUserReviewsResponse.ReviewItemEntity,
                    newItem: GetUserReviewsResponse.ReviewItemEntity
                ): Boolean =
                    oldItem.id == newItem.id

                override fun areItemsTheSame(
                    oldItem: GetUserReviewsResponse.ReviewItemEntity,
                    newItem: GetUserReviewsResponse.ReviewItemEntity
                ): Boolean =
                    oldItem.id == newItem.id
            }
    }


    inner class UserReviewsViewHolder(val binding: UserItemReviewBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(reviewItem: GetUserReviewsResponse.ReviewItemEntity) {
           binding.courierItems =  reviewItem
        }
    }

    override fun onBindViewHolder(holder: UserReviewsViewHolder, position: Int) {

        getItem(position)?.let { holder.bind(it) }


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserReviewsViewHolder {

        val binding: UserItemReviewBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context),
            R.layout.user_item_review, parent, false
        )

        return UserReviewsViewHolder(binding)
    }


}