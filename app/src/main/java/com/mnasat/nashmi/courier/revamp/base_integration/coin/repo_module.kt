package com.mnasat.nashmi.courier.revamp.base_integration.coin



import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentRepo
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import org.koin.dsl.module


val repoModule = module {

    single { MainFragmentRepo() }
    single { OrderRepo(get() , get()  , get() , get()) }

}