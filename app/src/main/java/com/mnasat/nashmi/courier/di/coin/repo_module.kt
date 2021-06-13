package com.mnasat.nashmi.courier.di.coin


import com.mnasat.nashmi.courier.data.source.repositries.*
import org.koin.dsl.module


val repoModule = module {

    single { ChatFragmentRepo(get(), get()) }
    single { MainFragmentRepo() }
    single { OrderProcessRepo() }
    single { OrderRepo(get(), get(), get()) }
    single { InvoiceOrderRepo(get(), get()) }
    single { NewPersonalProfileRepo() }
    single { CourierCompleteProfileRepo(get(), get(), get(), get(), get(), get()) }
    single { CourierLoginRepo(get(), get(), get(), get(), get()) }

}