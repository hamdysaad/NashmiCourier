package com.mnasat.nashmi.courier.di.coin


import com.mnasat.nashmi.courier.data.source.repositries.CourierCompleteProfileRepo
import com.mnasat.nashmi.courier.data.source.repositries.CourierLoginRepo
import com.mnasat.nashmi.courier.data.source.repositries.InvoiceOrderRepo
import com.mnasat.nashmi.courier.data.source.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.data.source.repositries.OrderRepo
import com.mnasat.nashmi.courier.data.source.repositries.ChatFragmentRepo
import com.mnasat.nashmi.courier.data.source.repositries.NewPersonalProfileRepo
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