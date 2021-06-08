package com.mnasat.nashmi.courier.revamp.base_integration.coin


import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.CourierCompleteProfileViewModel
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginViewModel
import com.mnasat.nashmi.courier.presentation.splash.SplashActivityViewModel
import com.mnasat.nashmi.courier.presentation.invoiceorder.InvoiceOrderViewModel
import com.mnasat.nashmi.courier.presentation.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.presentation.home.map.MapOrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelViewModel
import com.mnasat.nashmi.courier.revamp.order.order_details.OrderDetailsViewModel
import com.mnasat.nashmi.courier.revamp.order.order_process.OrderProcessViewModel
import com.mnasat.nashmi.courier.revamp.order.put_price.IssueInvoiceViewModel
import com.mnasat.nashmi.courier.presentation.authentications.AuthViewModel
import com.mnasat.nashmi.courier.presentation.shagardicourierpending.PendingActivityViewModel
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.models.SharedViewModel
import com.mnasat.nashmi.courier.ui.fragment.chat.ChatViewModel
import com.mnasat.nashmi.courier.ui.fragment.home.HomeViewModel
import com.mnasat.nashmi.courier.ui.fragment.personalprofile.NewPersonalProfileViewModel
import com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory.WalletViewModel
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


val viewModelModule = module {

    viewModel { WalletViewModel() }
    viewModel { RunningOrderViewModel(get(), get()) }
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
    viewModel { InvoiceOrderViewModel(get()) }
    viewModel { NewPersonalProfileViewModel(get()) }
    viewModel { CourierCompleteProfileViewModel(get()) }
    viewModel { CourierLoginViewModel(get()) }
    viewModel { PendingActivityViewModel() }
    viewModel { SplashActivityViewModel(get(), get()) }
}