package com.mnasat.nashmi.courier.presentation.orders

import androidx.databinding.ViewDataBinding

interface OrderItemUiState<LISTENER : Any>{
    fun areItemsTheSame(newItem: OrderItemUiState<LISTENER>): Boolean
    fun isContentEquals(newItem: OrderItemUiState<LISTENER>): Boolean
    fun getLayoutRes(): Int
     fun bind(viewDataBinding: ViewDataBinding, position: Int, listener : LISTENER?= null)
 }