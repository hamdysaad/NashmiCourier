package com.shgardi.courier.talqa.data

import com.shgardi.basecore.App
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.courier.talqa.data.datasource.TalqaProgramDataSource
import com.shgardi.courier.talqa.data.network.TalqaApiConfig
import com.shgardi.courier.talqa.data.network.TalqaApiService
import com.shgardi.courier.talqa.data.repository.TalqaProgramRepository
import com.shgardi.network.ApiServiceFactory
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(ViewModelComponent::class)
class TalqaDi {

    @Provides
    @Reusable
    fun provideTalqaDataSource(
        api: TalqaApiService, @IoDispatcher dispatcher: CoroutineDispatcher
    ): TalqaProgramDataSource {
        return TalqaProgramDataSource(api, dispatcher)
    }

    @Provides
    @Reusable
    fun provideIntroRepository(
        dataSource: TalqaProgramDataSource, @IoDispatcher dispatcher: CoroutineDispatcher
    ): TalqaProgramRepository {
        return TalqaProgramRepository(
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