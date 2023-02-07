package com.mnasat.nashmi.courier.data.reassign

import com.mnasat.nashmi.courier.data.reassign.datasources.ReassignDataSource
import com.mnasat.nashmi.courier.data.reassign.datasources.ReassignDataSourceImpl
import com.mnasat.nashmi.courier.data.reassign.repository.ReassignRepository
import com.mnasat.nashmi.courier.data.reassign.repository.ReassignRepositoryImpl
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.shgardi.basecore.data.IoDispatcher
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
object ReassignReasonsDI {


    @Provides
    @Reusable
    fun provideReassignDS(
        apiServices: ApiServices, @IoDispatcher dispatcher: CoroutineDispatcher
    ): ReassignDataSource {
        return ReassignDataSourceImpl(apiServices, dispatcher)
    }


    @Provides
    @Reusable
    fun provideReassignRepo(
        ds: ReassignDataSource, @IoDispatcher dispatcher: CoroutineDispatcher
    ): ReassignRepository {
        return ReassignRepositoryImpl(ds, dispatcher)
    }
}