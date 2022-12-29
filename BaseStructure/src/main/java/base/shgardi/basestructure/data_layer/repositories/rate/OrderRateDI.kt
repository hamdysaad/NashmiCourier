package base.shgardi.basestructure.data_layer.repositories.rate

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.datasource.rate.OrderRateDataSource
import base.shgardi.basestructure.data_layer.datasource.rate.RemoteOrderRateDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object OrderRateDI {


    @Provides
    @Singleton
    fun provideOrderRateRepo(
        dataSource: OrderRateDataSource,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): OrderRateRepository{
        return OrderRateRepositoryImpl(
            dataSource,
            dispatcher
        )
    }

    @Provides
    @Singleton
    fun provideOrderRateDataSource(
        api: BaseApiService,
        @IoDispatcher dispatcher: CoroutineDispatcher
    ): OrderRateDataSource{
        return RemoteOrderRateDataSource(
            api,
            dispatcher
        )
    }

}