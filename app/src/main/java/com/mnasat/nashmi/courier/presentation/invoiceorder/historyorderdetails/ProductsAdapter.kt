package com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.databinding.ListItemOrderProductBinding

class ProductsAdapter : ListAdapter<ProductUiState, ProductsAdapter.Holder>(diffUtil) {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        return Holder(
            ListItemOrderProductBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(position)
    }


    inner class Holder(private val binding: ListItemOrderProductBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            val item = getItem(position)
            binding.product = item
        }

    }

    companion object {
        val diffUtil = object : DiffUtil.ItemCallback<ProductUiState>() {
            override fun areItemsTheSame(
                oldItem: ProductUiState,
                newItem: ProductUiState
            ): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(
                oldItem: ProductUiState,
                newItem: ProductUiState
            ): Boolean {
                return oldItem == newItem
            }

        }
    }


}