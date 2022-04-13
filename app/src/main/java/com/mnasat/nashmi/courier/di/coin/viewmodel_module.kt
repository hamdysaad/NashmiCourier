package com.mnasat.nashmi.courier.di.coin


import com.mnasat.nashmi.courier.clean.presentation.order_process.NewOrderProcessViewModel
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.update_profile.UpdateProfileViewModel
import com.mnasat.nashmi.courier.presentation.HomeViewModel
import com.mnasat.nashmi.courier.presentation.MainActivityViewModel
import com.mnasat.nashmi.courier.presentation.addbankaccount.BankAccountViewModel
import com.mnasat.nashmi.courier.presentation.authentications.AuthViewModel
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginViewModel
import com.mnasat.nashmi.courier.presentation.completeprofile.CourierCompleteProfileViewModel
import com.mnasat.nashmi.courier.presentation.courierprofile.CourierProfileViewModel
import com.mnasat.nashmi.courier.presentation.courierprofile.ProfileViewModel
import com.mnasat.nashmi.courier.presentation.currency.CurrencyViewModel
import com.mnasat.nashmi.courier.presentation.customerProfile.RateViewModel
import com.mnasat.nashmi.courier.presentation.faq.FaqViewModel
import com.mnasat.nashmi.courier.presentation.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.presentation.home.map.MapOrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelViewModel
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.invoiceorder.InvoiceOrderViewModel
import com.mnasat.nashmi.courier.presentation.invoiceorder.historyorderdetails.HistoryOrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.issueinvoice.IssueInvoiceViewModel
import com.mnasat.nashmi.courier.presentation.models.SharedViewModel
import com.mnasat.nashmi.courier.presentation.orderdetails.OrderDetailsViewModel
import com.mnasat.nashmi.courier.presentation.orders.orders_history.OrdersHistoryViewModel
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.reward.RewardViewModel
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.shagardicourierpending.PendingActivityViewModel
import com.mnasat.nashmi.courier.presentation.splash.SplashActivityViewModel
import com.mnasat.nashmi.courier.presentation.suggestcomplain.SuggestAndComplainViewModel
import com.mnasat.nashmi.courier.presentation.supportchat.SupportSocketViewModel
import com.mnasat.nashmi.courier.presentation.supportchatlist.SupportChatSessionsViewModel
import com.mnasat.nashmi.courier.presentation.wallet.WalletViewModel
import com.mnasat.nashmi.courier.sms_login.final_change_phone.FinalChangePhoneViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


val viewModelModule = module {

    viewModel { SupportSocketViewModel(get()) }
    viewModel { WalletViewModel(get(), get()) }
    viewModel { RunningOrderViewModel(get(), get(), get()) }
    viewModel { SharedViewModel(get()) }
    viewModel { IssueInvoiceViewModel(get(), get()) }
    viewModel { OrderPanelViewModel(get(), get(), get()) }
    viewModel { MainFragmentViewModel(get(), get()) }
    viewModel { MainActivityViewModel(get(), get()) }
    viewModel { OrderDetailsViewModel(get(), get(), get(), get(), get()) }
    viewModel { HomeViewModel(get()) }
    viewModel { FaqViewModel(get()) }
    viewModel { SupportChatSessionsViewModel(get()) }
    viewModel { CurrencyViewModel(get()) }
    viewModel { PremiumProgramVM(get()) }
    viewModel { SuggestAndComplainViewModel(get()) }
    viewModel { AuthViewModel(get()) }
    viewModel { BankAccountViewModel(get()) }
    viewModel { MapOrderDetailsViewModel(get(), get(), get(), get()) }
    viewModel { InvoiceOrderViewModel(get()) }
    viewModel { ProfileViewModel(get(), get(), get(), get()) }
    viewModel { ProfileViewModel(get(), get()) }
    viewModel { CourierProfileViewModel(get()) }
    viewModel { CourierCompleteProfileViewModel(get()) }
    viewModel { CourierLoginViewModel(get(), get()) }
    viewModel { SettingViewModel(get()) }
    viewModel { PendingActivityViewModel(get()) }
    viewModel { SplashActivityViewModel(get(), get(), get(), get()) }
    viewModel { UpdateProfileViewModel(get()) }
    viewModel { FinalChangePhoneViewModel(get(), get()) }
    viewModel { NewOrderProcessViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { RateViewModel(get()) }
    viewModel { RewardViewModel(get(), get(), get()) }
    viewModel { OrdersHistoryViewModel(get()) }
    viewModel { HistoryOrderDetailsViewModel(get(), get()) }
}