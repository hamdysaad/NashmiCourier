package shgardi.finance.withdraw.data.api_service.di

import com.shgardi.network.ApiServiceFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import shgardi.finance.withdraw.data.api_service.ApiServiceConfig
import shgardi.finance.withdraw.data.api_service.WithDrawServices
import shgardi.finance.withdraw.data.data_source.WithDrawRemoteDataSource
import shgardi.finance.withdraw.data.repository.WithDrawRepositoryImpl
import shgardi.finance.withdraw.domain.repository.WithDrawRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WithDrawDiModule {

    @Provides
    fun provideMoneyTransferRepository(
        ds: WithDrawRemoteDataSource
    ): WithDrawRepository {
        return  WithDrawRepositoryImpl(ds)
    }

    @Provides
    @Singleton
    fun provideMoneyTransferServices(): WithDrawServices {
        return ApiServiceFactory.getService(ApiServiceConfig())
    }
}