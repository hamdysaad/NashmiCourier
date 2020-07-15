package com.mnasat.nashmi.courier.revamp.base_integration.coin


import com.mnasat.nashmi.courier.revamp.order.home.MapOrderDetailsViewModel
import com.mnasat.nashmi.courier.revamp.order.order_process.OrderProcessViewModel
import com.mnasat.nashmi.courier.ui.fragment.home.HomeViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


val viewModelModule = module {

    viewModel { HomeViewModel() }
    viewModel { MapOrderDetailsViewModel(get() , get() , get()) }
    viewModel { OrderProcessViewModel(get()) }
}