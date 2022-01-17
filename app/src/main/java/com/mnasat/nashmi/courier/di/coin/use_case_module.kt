package com.mnasat.nashmi.courier.di.coin

import com.mnasat.nashmi.courier.clean.domain.useCases.*
import com.mnasat.nashmi.courier.clean.domain.useCases.reating.GetUserReviewsUseCase
import org.koin.dsl.module

val useCaseModule = module {
    single { GetOrderDetailsUseCase(get()) }
    single { CancelOrderUseCase(get()) }
    single { ShowPartnerConfirmedModeUseCase(get()) }
    single { UpdateOrderStatusUseCase(get()) }
    single { ShowUserConfirmedModeUseCase(get()) }
    single { GetUserReviewsUseCase(get()) }
}