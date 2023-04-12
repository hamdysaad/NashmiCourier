package shgardi.finance.wallet.data.api_services.di

import com.shgardi.network.ApiServiceFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import shgardi.finance.wallet.data.api_services.ApiServiceConfig
import shgardi.finance.wallet.data.api_services.WalletServices
import shgardi.finance.wallet.data.data_source.WalletRemoteDataSource
import shgardi.finance.wallet.data.repository.WalletRepositoryImpl
import shgardi.finance.wallet.domain.repository.WalletRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WalletDiModule {

    @Provides
    fun provideMoneyTransferRepository(
        ds: WalletRemoteDataSource
    ): WalletRepository {
        return  WalletRepositoryImpl(ds)
    }
    @Provides
    @Singleton
    fun provideMoneyTransferServices(): WalletServices {
        return ApiServiceFactory.getService(ApiServiceConfig())
    }
}