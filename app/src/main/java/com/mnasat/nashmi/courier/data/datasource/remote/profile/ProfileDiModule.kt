package com.mnasat.nashmi.courier.data.datasource.remote.profile

import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.PermitService
import com.mnasat.nashmi.courier.data.remote.repositries.CourierProfileDataRepository
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepositoryImpl
import com.mnasat.nashmi.courier.domain.repositries.CourierProfileRepository
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.shgardi.basecore.data.IoDispatcher
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProfileDiModule {

    @Provides
    @Reusable
    fun provideCourierProfileRelatedDataSource(
        api: ApiServices,
        permitService: PermitService,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): CourierProfileRelatedDataSource {
        return CourierProfileRelatedDataSourceImpl(
            api,
            permitService,
            dispatcher
        )
    }

    @Provides
    @Reusable
    fun provideCourierProfileRelatedRepository(
        profileRelatedDataSource: CourierProfileRelatedDataSource,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): CourierProfileRelatedRepository {
        return CourierProfileRelatedRepositoryImpl(
            profileRelatedDataSource,
            dispatcher
        )
    }

    @Provides
    @Reusable
    fun provideCourierProfileDataRepository(
        apiServices: ApiServices
    ): CourierProfileRepository {
        return CourierProfileDataRepository(apiServices)
    }
}