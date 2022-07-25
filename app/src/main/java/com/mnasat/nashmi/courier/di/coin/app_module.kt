package com.mnasat.nashmi.courier.di.coin

import base.shgardi.basestructure.app_base.auth.Auth
import base.shgardi.basestructure.data_layer.ApiServiceFactory
import com.mnasat.nashmi.courier.base.socket.SupportCourierSignalRService
import com.mnasat.nashmi.courier.clean.data.mapper.OrderModelMapper
import com.mnasat.nashmi.courier.data.location.LastLocationPref
import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants.NEW_RUNNING_ORDERS
import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants.ORDER_QUEUE
import com.mnasat.nashmi.courier.data.remote.LimitApiInterceptor
import com.mnasat.nashmi.courier.data.remote.LimitModel
import com.mnasat.nashmi.courier.data.remote.configrations.CourierAppAPIConfig
import com.mnasat.nashmi.courier.data.remote.configrations.FinanceAPIConfig
import com.mnasat.nashmi.courier.data.remote.configrations.PermitConfig
import com.mnasat.nashmi.courier.domain.CourierLogoutManger
import com.mnasat.nashmi.courier.domain.usecases.orderprocess.OrderProcess
import com.mnasat.nashmi.courier.domain.usecases.orders.ForceAssignedUseCase
import com.mnasat.nashmi.courier.presentation.base.AppBase
import com.mnasat.nashmi.courier.presentation.base.EventLiveDataSingle
import com.mnasat.nashmi.courier.presentation.generalsocketlistener.CourierSuspendEventSingle
import com.mnasat.nashmi.courier.presentation.utiles.MyCustomNotificationHandler
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.socket.CourierSocket
import org.koin.core.module.Module
import org.koin.dsl.module

fun getCourierAppModule(appBase: AppBase): Module {

    return module {

        single { LastLocationPref(get()) }
        single { Auth(get(), get()) }

        single { CourierSocket() }

        single { ApiServiceFactory.getService(CourierAppAPIConfig(get(), get())) }

        single { ApiServiceFactory.getService(PermitConfig(get(), get())) }

        single { ApiServiceFactory.getService(FinanceAPIConfig(get(), get())) }

        single { SupportCourierSignalRService.getInstance(get()) }

        single {
            LimitApiInterceptor(
                arrayOf(
                    LimitModel(NEW_RUNNING_ORDERS, 10, 20 * 1000L),
                    LimitModel("ordering/api/1/Orders/Driver/State", 30, 60 * 1000L),
                    LimitModel(ORDER_QUEUE, 5, 10 * 1000L)
                )
            )
        }


        single { CourierSuspendEventSingle(get(), get()) }
        single { MyCustomNotificationHandler() }

        //EventLiveDataSingle
        single { EventLiveDataSingle.getInstance() }

        single {
            UpdateDriverLocationSingle(
                get(),
                get(),
                get(),
                get()
            )
        } // UpdateDriverLocationSingle


        //OrderProcess
        single { OrderProcess(get(), get()) }

        single { OrderModelMapper() }
        single { ForceAssignedUseCase(get()) }

        single { CourierLogoutManger(get()) }
    }
}
