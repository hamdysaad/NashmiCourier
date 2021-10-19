package com.mnasat.nashmi.courier.di.coin

import com.mnasat.nashmi.courier.clean.domain.useCases.CancelOrderUseCase
import com.mnasat.nashmi.courier.clean.domain.useCases.GetOrderDetailsUseCase
import com.mnasat.nashmi.courier.clean.domain.useCases.ShowPartnerConfirmedModeUseCase
import com.mnasat.nashmi.courier.clean.domain.useCases.UpdateOrderStatusUseCase
import com.mnasat.nashmi.courier.presentation.utiles.LogoutUtils
import org.koin.dsl.module

val useCaseModule = module {
    single { GetOrderDetailsUseCase(get()) }
    single { CancelOrderUseCase(get()) }
    single { ShowPartnerConfirmedModeUseCase(get()) }
    single { UpdateOrderStatusUseCase(get()) }
}