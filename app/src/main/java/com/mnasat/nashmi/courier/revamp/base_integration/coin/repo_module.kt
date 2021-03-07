package com.mnasat.nashmi.courier.revamp.base_integration.coin


import com.mnasat.nashmi.courier.newInvoice.NewInvoiceRepo
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentRepo
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.ui.fragment.chat.ChatFragmentRepo
import com.mnasat.nashmi.courier.ui.fragment.personalprofile.NewPersonalProfileRepo
import org.koin.dsl.module


val repoModule = module {

    single { ChatFragmentRepo(get(), get()) }
    single { MainFragmentRepo() }
    single { OrderRepo(get(), get(), get()) }
    single { NewInvoiceRepo(get(), get()) }
    single { NewPersonalProfileRepo() }

}