package com.mnasat.nashmi.courier.data.repositories

import com.mnasat.nashmi.courier.data.datasource.localprefrences.FinanceLocalPreferencesDataSource
import com.mnasat.nashmi.courier.data.datasource.remote.FinanceRemoteDataSource
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.finance.loyalty.data_source.LoyaltyRemoteDataSource
import com.mnasat.nashmi.courier.data.finance.loyalty.repository.LoyaltyRepositoryImpl
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object CourierFinanceDiModule {

    @Provides
    @Reusable
    fun provideFinanceRepository(
        dataSource: FinanceRemoteDataSource,
        preferenceData: FinanceLocalPreferencesDataSource
    ): FinanceRepository {
        return FinanceDataRepository(
            dataSource,
            preferenceData
        )
    }


    @Provides
    @Reusable
    fun provideFinanceDataSource(
        apiServices: FinanceApiServices,
    ): FinanceRemoteDataSource {
        return FinanceRemoteDataSource(apiServices)
    }

    @Provides
    @Reusable
    fun provideLoyaltyRepository(
        remoteDataSource: LoyaltyRemoteDataSource
    ): LoyaltyRepository =
        LoyaltyRepositoryImpl(remoteDataSource)

}