package com.mnasat.nashmi.courier.di.coin


import base.shgardi.basestructure.app_base.koin.io
import base.shgardi.basestructure.data.chat.respositories.ChatDataRepositry
import base.shgardi.basestructure.domain.repositories.ChatRepository
import base.shgardi.basestructure.socket.SocketService
import base.shgardi.basestructure.socket.SocketServiceImpl
import com.mnasat.nashmi.courier.clean.data.repositories.OrderProcessRepoImpl
import com.mnasat.nashmi.courier.data.finance.wallet.repository.WalletRepositoryImpl
import com.mnasat.nashmi.courier.data.remote.repositries.CourierProfileDataRepository
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepositoryImpl
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepositoryImpl
import com.mnasat.nashmi.courier.data.repositries.FinanceDataRepository
import com.mnasat.nashmi.courier.data.repositories.repositries.*
import com.mnasat.nashmi.courier.domain.finance.wallet.repository.WalletRepository
import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.update_profile.CourierUpdateProfileRepo
import com.mnasat.nashmi.courier.presentation.premiumProgram.repo.PremiumProgramRepo
import org.koin.dsl.module


val repoModule = module {

    factory<SocketService> { SocketServiceImpl(get(), get()) }
    factory { ChatDataRepositry(get(), get()) }
    factory<ChatRepository> { ChatDataRepositry(get(), get()) }
    single { ChatFragmentRepo(get(), get()) }
    single { MainFragmentRepo() }
    single { OrderProcessRepo() }
    single { FAQRepository() }
    single { CurrencyRepo() }
    single { PremiumProgramRepo(get()) }
    single { SupportChatSessionsRepo(get()) }
    single { SuggestAndComplainRepo(get()) }
    single { AuthRepository(get()) }
    single { BankAccountRepo(get()) }
    single { SplashScreenRepository() }
    single { OrderRepo(get(), get(), get()) }
    single { InvoiceOrderRepo(get(), get()) }
    single { CourierCompleteProfileRepo(get(), get(), get(), get(), get(), get()) }
    single { CourierLoginRepo(get(), get(), get(), get(), get()) }
    single { CourierUpdateProfileRepo(get(), get(), get(), get(), get(), get()) }
    single<com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo> {
        OrderProcessRepoImpl(
            get(),
            get(),
            get(),
            get()
        )
    }
    single { FinanceDataRepository(get(), get()) }
    single { CourierProfileDataRepository(get()) }
    factory<OrdersRepository> {
        return@factory OrdersRepositoryImpl(get())
    }

    //Finance
    factory<WalletRepository> {
        return@factory WalletRepositoryImpl(get())
    }

    single<CourierProfileRelatedRepository> { CourierProfileRelatedRepositoryImpl(get(),io()) }
}