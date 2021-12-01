package com.mnasat.nashmi.courier.presentation.cancelorder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.ObservableField
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mnasat.nashmi.courier.databinding.ItemReasonCancelOrderBinding
import com.mnasat.nashmi.courier.databinding.ItemReasonCancelOrderOtherBinding
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import timber.log.Timber


const val ITEM_NORMAL = 0
const val ITEM_OTHER = 1

class NewCancelOrderAdapter(val callback: (OrderCancelReason) -> Unit) :
    ListAdapter<OrderCancelReason, NewCancelOrderAdapter.CancelOrderViewHolder>(REPO_COMPARATOR) {

    val textObs = ObservableField("")
    val selectedObs = ObservableField("")


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CancelOrderViewHolder =
        CancelOrderViewHolder(
            if (viewType == ITEM_OTHER) ItemReasonCancelOrderOtherBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            ) else ItemReasonCancelOrderBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

        )

    override fun onBindViewHolder(holder: CancelOrderViewHolder, position: Int) {
        val reason = getItem(position)
        val binding = holder.binding
        if (binding is ItemReasonCancelOrderBinding) {
            binding.apply {
                selectedObs = this@NewCancelOrderAdapter.selectedObs
                radioButtonReasonItems.let { rb ->
                    rb.text = reason.name
                    rb.tag = reason.id
                    rb.setOnCheckedChangeListener { buttonView, isChecked ->
                        if(isChecked) {
                            this@NewCancelOrderAdapter.textObs.set("")
                            this@NewCancelOrderAdapter.selectedObs.set(rb.tag?.toString())
                            Timber.e("TestingObs other ${this@NewCancelOrderAdapter.selectedObs.get()}")
                            callback(reason)
                        }
                    }
                }
            }
        } else {
            (binding as ItemReasonCancelOrderOtherBinding).apply {
                textObs = this@NewCancelOrderAdapter.textObs
                selectedObs = this@NewCancelOrderAdapter.selectedObs
                radioButtonReasonItems.let { rb ->
                    rb.tag = reason.id
                    rb.setOnCheckedChangeListener { buttonView, isChecked ->
                        if(isChecked) {
                            this@NewCancelOrderAdapter.selectedObs.set(rb.tag?.toString())
                            Timber.e("TestingObs other ${this@NewCancelOrderAdapter.selectedObs.get()}")
                            callback(reason)
                        }
                    }
                }
            }
        }
    }


    companion object {
        private val REPO_COMPARATOR = object : DiffUtil.ItemCallback<OrderCancelReason>() {
            override fun areItemsTheSame(
                oldItem: OrderCancelReason,
                newItem: OrderCancelReason
            ): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: OrderCancelReason,
                newItem: OrderCancelReason
            ): Boolean =
                oldItem.equals(newItem)
        }
    }

    override fun getItemViewType(position: Int) =
        if (getItem(position).id == 3) ITEM_OTHER else ITEM_NORMAL


    inner class CancelOrderViewHolder(val binding: ViewDataBinding) :
        RecyclerView.ViewHolder(binding.root) {

    }


}