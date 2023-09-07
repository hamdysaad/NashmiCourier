package com.mnasat.nashmi.courier.data.updatelocation

import com.mnasat.nashmi.courier.data.updatelocation.datasoures.UpdateLocationDataSource
import com.mnasat.nashmi.courier.data.updatelocation.repository.UpdateLocationRepoImpl
import com.mnasat.nashmi.courier.data.updatelocation.repository.UpdateLocationRepository
import com.shgardi.basecore.data.IoDispatcher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
object UpdateLocationDiModule {

    @Provides
    fun provideUpdateLocationRepo(
        dataSource: UpdateLocationDataSource,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): UpdateLocationRepository {
        return UpdateLocationRepoImpl(dataSource,dispatcher)
    }

}