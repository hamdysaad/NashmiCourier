package com.mnasat.nashmi.courier.di.coin



import com.mnasat.nashmi.courier.data.remote.repositries.CourierProfileDataRepository
import com.mnasat.nashmi.courier.data.remote.repositries.OrdersDataRepository
import com.mnasat.nashmi.courier.domain.repositries.CourierProfileRepository
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.UpdateProfileDocuments
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderDetails
import org.koin.dsl.module


val useCasesModule = module {

    factory { GetOrderDetails(get<OrdersDataRepository>()) }
    factory { UpdateProfileDocuments(get<CourierProfileDataRepository>()) }

}