package base.shgardi.basestructure.data.common

import android.content.Context
import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.common.datasources.CommonDataSource
import base.shgardi.basestructure.data.common.datasources.CommonDataSourceImpl
import base.shgardi.basestructure.data.common.repositories.CommonRepository
import base.shgardi.basestructure.data.common.repositories.CommonRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CommonDI {


    @Singleton
    @Provides
    fun provideCommonDataSource(
        api: BaseApiService,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): CommonDataSource {
        return CommonDataSourceImpl(api, dispatcher)
    }


    @Singleton
    @Provides
    fun provideCommonRepository(
        dataSource: CommonDataSource,
        @ApplicationContext context: Context,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): CommonRepository {
        return CommonRepositoryImpl(dataSource, context, dispatcher)
    }
}