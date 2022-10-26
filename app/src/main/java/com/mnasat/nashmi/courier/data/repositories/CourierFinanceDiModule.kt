package com.mnasat.nashmi.courier.data.repositories

import com.mnasat.nashmi.courier.data.datasource.localprefrences.FinanceLocalPreferencesDataSource
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.finance.bank_accounts.data_source.BankAccountRemoteDataSource
import com.mnasat.nashmi.courier.data.finance.bank_accounts.repository.BankAccountRepositoryImpl
import com.mnasat.nashmi.courier.data.finance.loyalty.data_source.LoyaltyRemoteDataSource
import com.mnasat.nashmi.courier.data.finance.loyalty.repository.LoyaltyRepositoryImpl
import com.mnasat.nashmi.courier.data.finance.wallet.data_source.WalletRemoteDataSource
import com.mnasat.nashmi.courier.data.finance.wallet.repository.WalletRepositoryImpl
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.repository.BankAccountRepository
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository
import com.mnasat.nashmi.courier.domain.finance.wallet.repository.WalletRepository
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CourierFinanceDiModule {

    @Provides
    @Reusable
    fun provideFinanceRepository(
        remoteApi: FinanceApiServices,
        preferenceData: FinanceLocalPreferencesDataSource
    ): FinanceRepository {
        return FinanceDataRepository(
            remoteApi,
            preferenceData
        )
    }


    @Provides
    @Reusable
    fun provideWalletRepo(
        walletRemoteDataSource: WalletRemoteDataSource
    ): WalletRepository {
        return  WalletRepositoryImpl(walletRemoteDataSource)
    }

    @Provides
    @Reusable
    fun provideBankAccountRepository(
        bankAccountRemoteDataSource: BankAccountRemoteDataSource
    ): BankAccountRepository {
        return  BankAccountRepositoryImpl(bankAccountRemoteDataSource)
    }

    @Provides
    @Reusable
    fun provideLoyaltyRepository(
        remoteDataSource: LoyaltyRemoteDataSource
    ): LoyaltyRepository =
        LoyaltyRepositoryImpl(remoteDataSource)

}