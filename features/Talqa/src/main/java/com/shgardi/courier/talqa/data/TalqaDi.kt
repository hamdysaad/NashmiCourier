package com.shgardi.courier.talqa.data

import com.shgardi.basecore.App
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.courier.talqa.data.datasource.TalqaProgramDataSource
import com.shgardi.courier.talqa.data.network.TalqaApiConfig
import com.shgardi.courier.talqa.data.network.TalqaApiService
import com.shgardi.courier.talqa.data.repository.TalqaProgramRepository
import com.shgardi.courier.talqa.data.repository.TalqaProgramRepositoryImpl
import com.shgardi.network.ApiServiceFactory
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
object TalqaDi {

    @Provides
    @Reusable
    fun provideIntroRepository(
        dataSource: TalqaProgramDataSource,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): TalqaProgramRepository {
        return TalqaProgramRepositoryImpl(
            dataSource, dispatcher
        )
    }

    @Provides
    @Reusable
    fun provideIntroService(
        app: App
    ): TalqaApiService {
        return ApiServiceFactory.getService(TalqaApiConfig(app))
    }


}