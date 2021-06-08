package com.mnasat.nashmi.courier.revamp.base_integration.coin


import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.CourierCompleteProfileRepo
import com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin.CourierLoginRepo
import com.mnasat.nashmi.courier.data.source.repositries.InvoiceOrderRepo
import com.mnasat.nashmi.courier.data.source.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.ui.fragment.chat.ChatFragmentRepo
import com.mnasat.nashmi.courier.ui.fragment.personalprofile.NewPersonalProfileRepo
import org.koin.dsl.module


val repoModule = module {

    single { ChatFragmentRepo(get(), get()) }
    single { MainFragmentRepo() }
    single { OrderRepo(get(), get(), get()) }
    single { InvoiceOrderRepo(get(), get()) }
    single { NewPersonalProfileRepo() }
    single { CourierCompleteProfileRepo(get(), get(), get(), get(), get() , get()) }
    single { CourierLoginRepo(get(), get(), get(), get(), get()) }

}