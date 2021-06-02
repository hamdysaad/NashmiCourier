package com.mnasat.nashmi.courier.revamp.base_integration.coin


import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.CourierCompleteProfileViewModel
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.update_profile.UpdateProfileViewModel
import com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin.CourierLoginViewModel
import com.mnasat.nashmi.courier.enhance_auth.splash.SplashActivityViewModel
import com.mnasat.nashmi.courier.newInvoice.NewInvoiceViewModel
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.revamp.home.map.MapOrderDetailsViewModel
import com.mnasat.nashmi.courier.revamp.home.order_panel.OrderPanelViewModel
import com.mnasat.nashmi.courier.revamp.order.order_details.OrderDetailsViewModel
import com.mnasat.nashmi.courier.revamp.order.order_process.OrderProcessViewModel
import com.mnasat.nashmi.courier.revamp.order.put_price.IssueInvoiceViewModel
import com.mnasat.nashmi.courier.ui.activity.auth.AuthViewModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.main.SharedViewModel
import com.mnasat.nashmi.courier.ui.fragment.chat.ChatViewModel
import com.mnasat.nashmi.courier.ui.fragment.home.HomeViewModel
import com.mnasat.nashmi.courier.ui.fragment.myorders.MyOrdersViewModel
import com.mnasat.nashmi.courier.ui.fragment.personalprofile.NewPersonalProfileViewModel
import com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory.WalletViewModel
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.RunningOrderVM
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


val viewModelModule = module {

    viewModel { WalletViewModel() }
    viewModel { RunningOrderVM(get(), get()) }
    viewModel { ChatViewModel(get()) }
    viewModel { com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessViewModel() }
    viewModel { AuthViewModel() }
    viewModel { SharedViewModel(get()) }
    viewModel { IssueInvoiceViewModel(get()) }
    viewModel { OrderPanelViewModel(get(), get(), get()) }
    viewModel { MainFragmentViewModel(get(), get(), get()) }
    viewModel { MainActivityViewModel(get()) }
    viewModel { OrderDetailsViewModel(get()) }
    viewModel { HomeViewModel() }
    viewModel { MapOrderDetailsViewModel(get(), get(), get(),get()) }
    viewModel { OrderProcessViewModel(get(), get()) }
    viewModel { NewInvoiceViewModel(get()) }
    viewModel { NewPersonalProfileViewModel(get()) }
    viewModel { CourierCompleteProfileViewModel(get()) }
    viewModel { CourierLoginViewModel(get()) }
    viewModel { SplashActivityViewModel(get(), get()) }
    viewModel { UpdateProfileViewModel(get()) }
}