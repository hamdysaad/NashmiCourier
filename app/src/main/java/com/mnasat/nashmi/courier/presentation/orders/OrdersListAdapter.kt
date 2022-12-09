package com.mnasat.nashmi.courier.presentation.orders

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

abstract class OrdersListAdapter<LISTENER : Any> : ListAdapter<OrderItemUiState<LISTENER>, OrdersListAdapter<LISTENER>.ViewHolder>(OrdersListDiffCallBack()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(DataBindingUtil.inflate(LayoutInflater.from(parent.context) , viewType , parent,false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        bindItem(holder.binding , getItem(position) , position)
    }

    abstract fun bindItem(binding: ViewDataBinding, item: OrderItemUiState<LISTENER>?, position: Int)

    //ViewHolder
    inner class ViewHolder(val binding: ViewDataBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int): Int {
        return getItem(position).getLayoutRes()
    }

}

