package com.mnasat.nashmi.courier.revamp.base_integration.coin



import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import org.koin.dsl.module


val repoModule = module {

    single { OrderRepo(get() , get()  , get()) }

}