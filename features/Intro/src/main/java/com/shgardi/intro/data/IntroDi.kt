package com.shgardi.intro.data

import com.shgardi.basecore.App
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.intro.data.datasource.IntroDataSource
import com.shgardi.intro.data.datasource.IntroDataSourceImpl
import com.shgardi.intro.data.network.IntroApiConfig
import com.shgardi.intro.data.network.IntroApiService
import com.shgardi.intro.data.repo.IntroRepository
import com.shgardi.intro.data.repo.IntroRepositoryImpl
import com.shgardi.network.ApiServiceFactory
import dagger.Module
import dagger.Provides
import dagger.Reusable
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(ViewModelComponent::class)
class IntroDi {
    @Provides
    @Reusable
    fun provideIntroDataSource(
        api: IntroApiService, @IoDispatcher dispatcher: CoroutineDispatcher
    ): IntroDataSource {
        return IntroDataSourceImpl(api, dispatcher)
    }

    @Provides
    @Reusable
    fun provideIntroRepository(
        dataSource: IntroDataSource, @IoDispatcher dispatcher: CoroutineDispatcher
    ): IntroRepository {
        return IntroRepositoryImpl(
            dataSource, dispatcher
        )
    }


    @Provides
    @Reusable
    fun provideIntroService(
        app: App
    ): IntroApiService {
        return ApiServiceFactory.getService(IntroApiConfig(app))
    }
}