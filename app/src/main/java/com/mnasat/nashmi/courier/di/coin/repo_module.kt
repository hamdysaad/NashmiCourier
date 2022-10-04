package com.mnasat.nashmi.courier.di.coin

import com.mnasat.nashmi.courier.clean.data.repositories.OrderProcessRepoImpl
import com.mnasat.nashmi.courier.data.finance.bank_accounts.repository.BankAccountRepositoryImpl
import com.mnasat.nashmi.courier.data.finance.loyalty.repository.LoyaltyRepositoryImpl
import com.mnasat.nashmi.courier.data.finance.wallet.repository.WalletRepositoryImpl
import com.mnasat.nashmi.courier.data.remote.repositries.CourierProfileDataRepository
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepositoryImpl
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepositoryImpl
import com.mnasat.nashmi.courier.data.repositories.repositries.*
import com.mnasat.nashmi.courier.data.repositries.FinanceDataRepository
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.repository.BankAccountRepository
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository
import com.mnasat.nashmi.courier.domain.finance.wallet.repository.WalletRepository
import com.mnasat.nashmi.courier.presentation.premiumProgram.repo.PremiumProgramRepo
import kotlinx.coroutines.Dispatchers
import org.koin.dsl.module


val repoModule = module {

    single { MainFragmentRepo() }
    single { OrderProcessRepo() }
    single { FAQRepository() }
    single { CurrencyRepo() }
    single { PremiumProgramRepo(get()) }
    single { SupportChatSessionsRepo(get()) }
    single { SuggestAndComplainRepo(get()) }
    single { AuthRepository(get()) }
    single { BankAccountRepo(get()) }
    single { OrderRepo(get(), get(), get()) }
    single { InvoiceOrderRepo(get()) }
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

    single<CourierProfileRelatedRepository> { CourierProfileRelatedRepositoryImpl(get(), Dispatchers.IO) }
    //Finance
    factory<BankAccountRepository> {
        return@factory BankAccountRepositoryImpl(get())
    }
    //Loyalty
    factory<LoyaltyRepository> {
        return@factory LoyaltyRepositoryImpl(get())
    }
}