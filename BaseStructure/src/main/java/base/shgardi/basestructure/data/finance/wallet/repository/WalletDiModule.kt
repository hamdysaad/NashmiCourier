package base.shgardi.basestructure.data.finance.wallet.repository

import base.shgardi.basestructure.data.finance.wallet.data_source.WalletRemoteDataSource
import base.shgardi.basestructure.domain.finance.wallet.repository.WalletRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WalletDiModule {


    @Provides
    @Singleton
    fun provideWalletRepo(
        dataSource: WalletRemoteDataSource
    ): WalletRepository{
        return WalletRepositoryImpl(
            dataSource
        )
    }

}