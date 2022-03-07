package com.mnasat.nashmi.courier.di.coin


import com.mnasat.nashmi.courier.clean.domain.useCases.*
import com.mnasat.nashmi.courier.clean.domain.useCases.reating.GetUserReviewsUseCase
import com.mnasat.nashmi.courier.data.remote.repositries.CourierProfileDataRepository
import com.mnasat.nashmi.courier.data.remote.repositries.OrdersDataRepository
import com.mnasat.nashmi.courier.data.repositries.FinanceDataRepository
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.UpdateProfileDocuments
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderDetails
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderHistoryUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.historyOrder.GetHistoryOrderDetailsUseCase
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardProgress
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardsUseCase
import com.mnasat.nashmi.courier.domain.usecases.wallet.GetChargeWalletConfiguration
import kotlinx.coroutines.Dispatchers
import org.koin.dsl.module


val useCasesModule = module {

    factory { GetOrderDetails(get<OrdersDataRepository>()) }
    factory { UpdateProfileDocuments(get<CourierProfileDataRepository>()) }
    factory { GetCourierRewardsUseCase(get<FinanceDataRepository>()) }
    factory { GetCourierRewardProgress(get<FinanceDataRepository>()) }
    single { GetOrderDetailsUseCase(get()) }
    single { CancelOrderUseCase(get()) }
    single { ShowPartnerConfirmedModeUseCase(get()) }
    single { UpdateOrderStatusUseCase(get()) }
    single { ShowUserConfirmedModeUseCase(get()) }
    single { GetUserReviewsUseCase(get()) }
    single { GetChargeWalletConfiguration(get()) }
    factory { GetOrderHistoryUseCase(get()) }
    factory { GetHistoryOrderDetailsUseCase(get(),get(),Dispatchers.IO) }
}